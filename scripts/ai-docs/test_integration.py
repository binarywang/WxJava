"""Offline checks for the onboarding flow, version selection and JDK inspection."""
from io import BytesIO
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

from bundle import ROOT
from guide import guide
from handoff import handoff
from launch import select_root
from local_sdk import LocalSdk, types
from preflight import adapt_notification, preflight
from plan import plan
from reuse import targets
from routes import routes
from templates import SINGLE_ACCOUNT_TEMPLATES, TEMPLATES, compose, export_template, junit_test


def fixture_classpath(folder):
  version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
  artifacts = ["weixin-java-miniapp", "spring-boot-starters/wx-java-miniapp-spring-boot-starter"]
  jars = [ROOT / module / "target" / f"{Path(module).name}-{version}.jar" for module in artifacts]
  path = folder / "classpath.txt"
  path.write_text("\n".join(map(str, jars)), encoding="utf-8")
  return path


class IntegrationTests(unittest.TestCase):
  def test_acceptance_gate(self):
    from acceptance import acceptance
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "pom.xml").write_text("<project/>")
      command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"),
                 "plan", "小程序登录", "--project", str(root), "--review", "--fail-on-gaps"]
      run = subprocess.run(command, capture_output=True)
      self.assertEqual(run.returncode, 1, run.stderr)
      result = json.loads(run.stdout)
      issues = result["acceptance"]["issues"]
      self.assertTrue(all(issue["action"] for issue in issues))
      checks = {key for issue in issues for key in issue["checks"]}
      self.assertTrue({"reportWindow", "missingTests", "preflight"} <= checks)
      result["reportsAfterMs"] = 1700000000000
      with patch("acceptance.metrics", return_value={"gaps": {}, "evidence": {"compiled": 1}}):
        self.assertEqual(acceptance(result)["status"], "passed")
        result["project"]["findings"].append({"code": "duplicate_wx_property"})
        self.assertEqual(acceptance(result)["status"], "review")

  def test_project_patch(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      module = root / "service"
      java = module / "src/main/java/com/shop"
      java.mkdir(parents=True)
      (module / "pom.xml").write_text("<project/>")
      (java / "App.java").write_text("package com.shop; @org.springframework.boot.autoconfigure.SpringBootApplication class App {}")
      tests = module / "src/test/java"
      tests.mkdir(parents=True)
      (tests / "AppTest.java").write_text("import org.junit.jupiter.api.Test;")
      command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"),
                 "plan", "小程序登录", "--project", str(root), "--patch"]
      gateway = java / "Existing.java"
      gateway.write_text("import cn.binarywang.wx.miniapp.api.WxMaService;\n"
                         "class Existing { WxMaService client; void login() { client.getUserService().getSessionInfo(null); } }")
      conflict = subprocess.run(command, capture_output=True)
      self.assertEqual(conflict.returncode, 2)
      message = conflict.stderr.decode()
      self.assertIn("reuseEvidence", message)
      self.assertIn("miniapp-login", message)
      self.assertIn("Existing.java:2", message)
      self.assertIn("getSessionInfo", message)
      self.assertNotIn(str(root), message)
      self.assertNotIn("client.", message)
      self.assertFalse(conflict.stdout)
      (module / "benchmark").mkdir()
      gateway.rename(module / "benchmark/Fixture.java")
      patch = subprocess.check_output(command)
      self.assertIn(b"org.junit.jupiter.api.Test", patch)
      self.assertNotIn(b"application-wxjava.yaml", patch)
      subprocess.run(["git", "apply", "--check"], cwd=root, input=patch, check=True)
      self.assertFalse((java / "wechat").exists())
      subprocess.run(["git", "apply"], cwd=root, input=patch, check=True)
      self.assertTrue((java / "wechat/MiniappLoginService.java").is_file())
      refused = subprocess.run(command, capture_output=True)
      self.assertEqual(refused.returncode, 2)
      self.assertFalse(refused.stdout)
      message = refused.stderr.decode()
      self.assertIn("mergeChecks", message)
      self.assertIn("wechat/MiniappLoginService.java", message)
      self.assertIn("routeChecks", message)
      self.assertIn("MiniappLoginController.java:", message)
      self.assertIn("reuseEvidence", message)

  def test_missing_only_patch(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      java = root / "src/main/java/shop"
      java.mkdir(parents=True)
      (root / "pom.xml").write_text("<project/>")
      (java / "App.java").write_text("package shop; @org.springframework.boot.autoconfigure.SpringBootApplication class App {}")
      tests = root / "src/test/java"
      tests.mkdir(parents=True)
      (tests / "AppTest.java").write_text("import org.junit.jupiter.api.Test;")
      command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "plan"]

      def run(topic="小程序登录后绑定手机号", *flags):
        return subprocess.run(command + [topic, "--project", str(root), "--missing-only", *flags], capture_output=True)

      self.assertEqual(run().returncode, 2)
      full = run("小程序登录后绑定手机号", "--patch")
      self.assertEqual(full.returncode, 0, full.stderr)
      self.assertIn(b"MiniappLoginPhoneTest.java", full.stdout)
      invalid = run("小程序登录", "--patch", "--patch-profile", 'wechat")\n@Service')
      self.assertEqual(invalid.returncode, 2)
      self.assertFalse(invalid.stdout)
      existing = java / "Login.java"
      existing.write_text("import cn.binarywang.wx.miniapp.api.WxMaService;\n"
                          "class Login { WxMaService wx; void login() { wx.getUserService().getSessionInfo(null); } }")
      original = existing.read_bytes()
      multi = run("多个小程序登录并绑定手机号", "--patch")
      self.assertEqual(multi.returncode, 0, multi.stderr)
      self.assertIn(b"MultiTenantPhoneService.java", multi.stdout)
      self.assertNotIn(b"MultiTenantLogin", multi.stdout)
      conflict = java / "MiniappPhoneController.java"
      conflict.write_text("class MiniappPhoneController {}")
      blocked = run("小程序登录后绑定手机号", "--patch")
      self.assertEqual(blocked.returncode, 2)
      self.assertIn(b"mergeChecks", blocked.stderr)
      self.assertFalse(blocked.stdout)
      conflict.unlink()
      result = run("小程序登录后绑定手机号", "--patch", "--patch-profile", "wechat & !offline")
      self.assertEqual(result.stdout.count(b'@org.springframework.context.annotation.Profile("wechat & !offline")'),
                       2, result.stderr)
      self.assertEqual(result.returncode, 0, result.stderr)
      self.assertIn(b"miniapp-login", result.stderr)
      self.assertIn(b"Login.java:2", result.stderr)
      self.assertIn(b"Phones", result.stderr)
      self.assertIn(b"MiniappPhoneService.java", result.stdout)
      self.assertIn(b"MiniappPhoneTest.java", result.stdout)
      self.assertNotIn(b"MiniappLogin", result.stdout)
      self.assertFalse((java / "wechat").exists())
      subprocess.run(["git", "apply", "--check"], cwd=root, input=result.stdout, check=True)
      subprocess.run(["git", "apply"], cwd=root, input=result.stdout, check=True)
      repeated = run("小程序登录后绑定手机号", "--patch")
      self.assertEqual(repeated.returncode, 0, repeated.stderr)
      self.assertFalse(repeated.stdout)
      self.assertIn(b"miniapp-phone", repeated.stderr)
      self.assertEqual(existing.read_bytes(), original)
      existing.unlink()
      (tests / "MiniappLoginPhoneTest.java").write_text("class MiniappLoginPhoneTest {}")
      reverse = run("小程序登录后绑定手机号", "--patch")
      self.assertEqual(reverse.returncode, 0, reverse.stderr)
      self.assertIn(b"MiniappLoginService.java", reverse.stdout)
      self.assertNotIn(b"MiniappLoginPhoneTest.java", reverse.stdout)
      self.assertNotIn(b"MiniappPhoneService.java", reverse.stdout)

  def test_project_stack(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      for module in ("app", "other"):
        folder = root / module / "src/test/java"
        folder.mkdir(parents=True)
        (root / module / "build.gradle.kts").write_text('dependencies { implementation("org.springframework.boot:spring-boot:3.4.0") }')
        (folder / "Example.java").write_text("import org.testng.annotations.Test;")
      test = root / "app/src/test/java/Example.java"
      test.write_text("// import org.testng.annotations.Test;\nimport org.junit.jupiter.api.Test;")
      def inspect():
        return plan(ROOT, root, None, "小程序登录", {}, build="app/build.gradle.kts")
      result = inspect()
      self.assertEqual(result["stack"]["buildTool"], "gradle")
      self.assertEqual(result["steps"][0]["template"]["testFramework"], "junit5")
      self.assertIn("junit5", str(handoff(result)))
      test.with_name("Other.java").write_text("import org.testng.annotations.Test;")
      self.assertIn("testReview", inspect()["stack"])
      test.unlink()
      self.assertEqual(inspect()["stack"]["testFramework"], "testng")

  def test_stack_classpath_conflict(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      tests = root / "app/src/test/java"
      tests.mkdir(parents=True)
      (root / "app/build.gradle.kts").write_text("")
      (tests / "LoginTest.java").write_text("import org.junit.jupiter.api.Test;")
      local = LocalSdk(fixture_classpath(root))
      local.test_frameworks = {"testng"}
      conflict = plan(ROOT, root, local, "小程序登录", {}, build="app/build.gradle.kts")
      self.assertIn("testReview", conflict["stack"])

  def test_decisions(self):
    docs = ROOT / "docs/ai"
    scenarios = {p.stem for p in (docs / "scenarios").glob("*.md")}
    topics = sorted((docs / "decisions").glob("*.json"))
    self.assertEqual(len(topics), 6)
    for path in topics:
      pending = [{}]
      visited = set()
      while pending:
        answers = pending.pop()
        result = guide(ROOT, path.stem, answers)
        self.assertTrue(set(result["scenarios"]) <= scenarios)
        if result["status"] == "question":
          key = result["id"]
          self.assertNotIn(key, answers)
          visited.add(key)
          pending.extend({**answers, key: choice} for choice in result["choices"])
        else:
          self.assertTrue(result["scenarios"] or result["notes"])
      self.assertEqual(visited, set(json.loads(path.read_text(encoding="utf-8"))["steps"]))

  def test_checkout_with_refund_notifications(self):
    for prefix, login in (("小程序登录", "miniapp-login"), ("公众号网页授权", "mp-oauth")):
      phrase = prefix + "后下单支付，需要退款和退款通知，不分账"
      self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")
      result = plan(ROOT, None, None, phrase + "，境内普通商户 V3", {})
      expected = [login, "pay-jsapi", "pay-notify", "pay-refund", "pay-refund-notify"]
      self.assertEqual([step["scenario"] for step in result["steps"]], expected)
      self.assertTrue(all(step["template"]["scenarios"] == expected for step in result["steps"]))
      paths = [row["path"] for row in compose(ROOT, expected)["files"]]
      self.assertEqual(len(set(paths)), len(paths))
      with self.assertRaises(ValueError):
        plan(ROOT, None, None, phrase, {"refund": "no"})

  def test_payment(self):
    answers = dict(merchant="direct", channel="miniapp", refund="yes", sharing="no")
    self.assertEqual(guide(ROOT, "payment", answers)["scenarios"],
                     ["miniapp-login", "pay-jsapi", "pay-notify", "pay-refund"])
    self.assertEqual(guide(ROOT, "payment", {"merchant": "partner"})["status"], "review")
    with self.assertRaises(ValueError):
      guide(ROOT, "payment", {"merchant": "other"})
    self.assertEqual(guide(ROOT, "payment", dict(answers, refund="full"))["scenarios"][-3:],
                     ["pay-refund", "pay-refund-query", "pay-refund-notify"])

  def test_login_checkout_preserves_channel_until_merchant_is_confirmed(self):
    from wxjava import search
    for phrase, channel, identity in (
        ("小程序登录后下单支付", "miniapp", "miniapp-login"),
        ("小程序登录成功后，发起微信支付", "miniapp", "miniapp-login"),
        ("小程序登录后 JSAPI 支付", "miniapp", "miniapp-login"),
        ("公众号网页授权后下单支付", "wechat", "mp-oauth"),
        ("公众号网页授权后支付并接收支付回调", "wechat", "mp-oauth")):
      with self.subTest(phrase=phrase):
        self.assertEqual(search(phrase)["channelHint"], channel)
        first = plan(ROOT, None, None, phrase, {})
        self.assertEqual(first["id"], "merchant")
        self.assertNotIn("direct-callbacks", first["choices"])
        self.assertFalse(plan(ROOT, None, None, phrase, {"merchant": "partner"})["scenarios"])
        second = plan(ROOT, None, None, phrase, {"merchant": "direct"})
        self.assertEqual(second["id"], "refund")
        self.assertEqual(second["answers"], {"merchant": "direct", "channel": channel})
        third = plan(ROOT, None, None, phrase, dict(second["answers"], refund="no"))
        self.assertEqual(third["id"], "sharing")
        answers = dict(third["answers"], sharing="no")
        result = plan(ROOT, None, None, phrase, answers)
        self.assertEqual(result, plan(ROOT, None, None, "payment", answers))
        expected = [identity, "pay-jsapi", "pay-notify"]
        self.assertEqual([s["scenario"] for s in result["steps"]], expected)
        self.assertTrue(all(s["template"]["scenarios"] == expected for s in result["steps"]))
        with self.assertRaisesRegex(ValueError, "冲突"):
          plan(ROOT, None, None, phrase, dict(answers, channel="native"))
    for phrase in ("小程序登录后不需要支付", "小程序登录后查单", "小程序登录后支付回调", "公众号网页授权后查询支付状态",
                   "小程序登录后仅接收支付通知", "小程序登录后下单", "小程序登录后支付成功发送订阅消息"):
      self.assertNotIn("channelHint", search(phrase))

  def test_profit_sharing_query_only_uses_existing_records(self):
    from wxjava import search
    for phrase in ("微信支付查询分账结果", "小程序支付分账单查询", "已有订单只查分账状态", "分账结果怎么查",
                   "查询单笔分账", "不用重新下单，只查分账结果", "profitSharingQueryV3"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        step, = result["steps"]
        self.assertEqual(step["scenario"], "pay-profit-sharing-query")
        self.assertIn(".profitSharingQueryV3(", step["examples"][0])
        self.assertNotIn("notify-url", handoff(result)["markdown"])
    with self.assertRaisesRegex(ValueError, "profitSharingQueryV3"):
      compose(ROOT, ["pay-profit-sharing-query"], maven_sdk="4.1.0")
    self.assertIn("maven", compose(ROOT, ["pay-profit-sharing-query"], maven_sdk="4.8.0"))
    for phrase in ("微信支付服务商分账查询", "V2 分账查询", "子商户查询分账结果", "查询分账回退结果",
                   "分账回退查询", "查询分账剩余待分金额", "查询分账账单", "不需要查询分账结果"):
      with self.assertRaisesRegex(ValueError, "分账"):
        search(phrase)
    with tempfile.TemporaryDirectory() as tmp:
      catalog = Path(tmp) / "docs/ai/capabilities.json"
      catalog.parent.mkdir(parents=True)
      catalog.write_text('{"capabilities": []}')
      with self.assertRaisesRegex(ValueError, "缺少分账查询"):
        search("微信支付查询分账结果", Path(tmp))

  def test_profit_sharing_checkout_uses_server_order_template(self):
    for channel, scenario in (("miniapp", "pay-jsapi"), ("wechat", "pay-jsapi"), ("native", "pay-native"),
                              ("h5", "pay-h5"), ("app", "pay-app")):
      with self.subTest(channel=channel):
        answers = dict(merchant="direct", channel=channel, refund="no", sharing="yes")
        result = plan(ROOT, None, None, "payment", answers)
        step = next(s for s in result["steps"] if s["scenario"] == scenario)
        self.assertEqual(step["examples"], [])
        self.assertTrue(step["template"]["profitSharing"])
        self.assertIn("Order(..., true)", step["template"]["integration"])
        self.assertIn("settle_info.profit_sharing", handoff(result)["markdown"])
        ordinary = plan(ROOT, None, None, "payment", dict(answers, sharing="no"))
        self.assertTrue(next(s for s in ordinary["steps"] if s["scenario"] == scenario)["examples"])
    existing = plan(ROOT, None, None, "payment", dict(answers, channel="existing"))
    self.assertEqual([s["scenario"] for s in existing["steps"]], ["pay-order-query", "pay-notify"])
    self.assertIn("勿为补充分账标记重新下单", handoff(existing)["markdown"])
    with patch("plan.template", return_value={"files": [{"content": ""}]}):
      with self.assertRaisesRegex(ValueError, "分账下单模板"):
        plan(ROOT, None, None, "payment", answers)
    with tempfile.TemporaryDirectory() as tmp, patch("plan.preflight", return_value={"status": "failed"}) as check:
      sdk = LocalSdk(fixture_classpath(Path(tmp)))
      plan(ROOT, None, sdk, "小程序登录后支付，普通商户 V3，不退款，需要分账", {}, verify=True)
      self.assertEqual([c.args[2] for c in check.call_args_list if c.kwargs["template"] == "main"], ["pay-jsapi"])

  def test_existing_openid_checkout_reuses_binding_without_login_or_query(self):
    from wxjava import search
    expected = ["pay-jsapi", "pay-notify"]
    phrase = "已有公众号 OpenID，只接 JSAPI 下单和支付通知"
    for request in (phrase, "微信内 H5 已有 OpenID，直接支付", "小程序已有openid，接入小程序支付",
                    "已有小程序 OpenID，只接下单和回调", "微信内 H5 已有 OpenID，接入公众号支付",
                    "已有 OpenID，JSAPI 支付并处理支付回调", "已有小程序登录，接入支付和回调",
                    "已有公众号网页授权，只接微信支付", "小程序已登录，已有 OpenID，需要支付",
                    "已有小程序 OpenID，只需要 JSAPI 下单和支付成功通知"):
      with self.subTest(request=request):
        intent = search(request)
        self.assertEqual(intent.get("channelHint"), "jsapi-bound")
        self.assertEqual(intent["candidates"], expected)
        self.assertEqual(plan(ROOT, None, None, request, {})["id"], "merchant")
        refund = plan(ROOT, None, None, request, {"merchant": "direct"})
        self.assertEqual(refund["answers"]["channel"], "jsapi-bound")
        result = plan(ROOT, None, None, request + "，普通商户 V3，只收款", {})
        self.assertEqual(result, plan(ROOT, None, None, "payment",
                                     dict(merchant="direct", channel="jsapi-bound", refund="no", sharing="no")))
        self.assertEqual([s["scenario"] for s in result["steps"]], expected)
        self.assertTrue(all(s["template"]["scenarios"] == expected for s in result["steps"]))
        self.assertIn("OpenID", str(result["notes"]))
    with self.assertRaisesRegex(ValueError, "冲突"):
      plan(ROOT, None, None, phrase, {"merchant": "direct", "channel": "wechat"})
    self.assertFalse(plan(ROOT, None, None, phrase, {"merchant": "partner"})["scenarios"])
    full = plan(ROOT, None, None, phrase + "，普通商户 V3，申请退款、查询退款和退款通知，需要分账", {})
    self.assertEqual(full["steps"][0]["template"]["scenarios"],
                     expected + ["pay-refund", "pay-refund-query", "pay-refund-notify"])
    self.assertTrue(full["steps"][0]["template"]["profitSharing"])
    for request in ("已有 OpenID，直接支付", "已有微信 OpenID，直接支付", "已有小程序 OpenID，接入公众号支付",
                    "微信内 H5 已有 OpenID，接入小程序支付"):
      self.assertEqual(plan(ROOT, None, None, request, {})["id"], "topic")
    for request in ("微信外 H5 已有 OpenID，直接支付",
                    "小程序已有 OpenID，只查支付状态", "已有公众号 OpenID，只接支付回调",
                    "小程序已有 OpenID，不需要支付", "已有公众号 OpenID，只查退款"):
      self.assertNotIn("channelHint", search(request))

  def test_bound_checkout_export_keeps_only_payment_and_existing_binding(self):
    request = "微信内 H5 已有 OpenID，直接支付，普通商户 V3，只收款"
    result = plan(ROOT, None, None, request, {})
    selected = result["steps"][0]["template"]["scenarios"]
    files = compose(ROOT, selected, maven_sdk="4.8.7.B")
    self.assertEqual(len(files["starters"]), 1)
    self.assertEqual(sum(row["role"] == "controller" for row in files["files"]), 2)
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp) / "shop"
      export_template(files, root)
      review = plan(ROOT, root, None, request, {}, review=True, with_snapshot=True)
      self.assertEqual([step["scenario"] for step in review["steps"]], ["pay-jsapi", "pay-notify"])
      self.assertIn("复用服务端已有身份绑定", handoff(review)["markdown"])
      self.assertNotIn("wx.mp.app-id", str(review))
      self.assertNotIn("wx.miniapp.appid", str(review))

  def test_openid_then_checkout_retains_the_app_and_merchant_choices(self):
    from wxjava import search
    for channel, identity, phrases in (
        ("wechat", "mp-oauth", ("微信内 H5 网页获取 OpenID 后发起支付", "公众号网页授权获取用户 OpenID 后 JSAPI 下单",
                                "在微信内打开的 H5 页面静默获取 OpenID 后调起微信支付",
                                "微信浏览器内 H5 登录后支付", "微信公众号获取 OpenID 后发起微信支付",
                                "微信内 H5，先网页授权获取 OpenID，再发起 JSAPI 支付",
                                "公众号通过网页授权拿到 OpenID 后发起支付并接收支付成功通知",
                                "微信内 H5 页面获取用户 openid 然后支付并处理支付回调")),
        ("miniapp", "miniapp-login", ("小程序登录获取 OpenID 后支付", "微信小程序用 code 换取 openid 后发起支付",
                                      "小程序静默登录拿到用户 OpenID 后微信支付"))):
      expected = [identity, "pay-jsapi", "pay-notify"]
      for phrase in phrases:
        with self.subTest(phrase=phrase):
          intent = search(phrase)
          self.assertEqual(intent.get("channelHint"), channel)
          self.assertEqual(intent["candidates"], expected)
          self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")
          continued = plan(ROOT, None, None, phrase, {"merchant": "direct"})
          self.assertEqual(continued["id"], "refund")
          self.assertEqual(continued["answers"]["channel"], channel)
          complete = plan(ROOT, None, None, phrase + "，境内普通商户 V3，只收款", {})
          self.assertEqual(complete, plan(ROOT, None, None, phrase, dict(merchant="direct", refund="no", sharing="no")))
          self.assertEqual([step["scenario"] for step in complete["steps"]], expected)
          self.assertEqual(complete["steps"][0]["template"]["scenarios"], expected)
          with self.assertRaisesRegex(ValueError, "冲突"):
            plan(ROOT, None, None, phrase, dict(merchant="direct", channel="h5"))
    for phrase in ("微信外 H5 获取 OpenID 后发起支付", "企业微信内 H5 获取 OpenID 后支付",
                   "微信内 H5 获取 OpenID 后支付，服务商 V3", "公众号获取 OpenID 后支付，普通商户 V2",
                   "微信内 H5 获取 OpenID 后支付，普通商户 V3，只查退款"):
      with self.subTest(phrase=phrase):
        self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))
    for phrase in ("微信内 H5 获取 OpenID", "公众号网页授权后只接支付回调", "小程序已有 OpenID，只查支付状态"):
      self.assertNotIn("channelHint", search(phrase))

  def test_checkout_keeps_declared_options_and_asks_only_for_missing_choices(self):
    from wxjava import search
    for phrase, channel, refund, sharing in (
        ("小程序登录后下单支付，境内普通商户 V3，需要退款，不分账", "miniapp", "yes", "no"),
        ("公众号网页授权后支付，普通商户 V3，不退款，不分账", "wechat", "no", "no"),
        ("公众号网页授权后支付，境内普通商户 V3，只收款", "wechat", "no", "no"),
        ("小程序登录成功后，发起微信支付，不需要退款和分账，直连商户 APIv3", "miniapp", "no", "no"),
        ("小程序登录后支付，普通商户 V3，申请退款、查询退款和退款通知，需要分账", "miniapp", "full", "yes")):
      with self.subTest(phrase=phrase):
        intent = search(phrase)
        answers = dict(merchant="direct", channel=channel, refund=refund, sharing=sharing)
        self.assertEqual(intent["answers"], answers)
        self.assertNotIn("question", intent)
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual(result, plan(ROOT, None, None, "payment", answers))
        self.assertEqual([row["id"] for row in intent["matches"]], [s["scenario"] for s in result["steps"]])
        with self.assertRaisesRegex(ValueError, "冲突"):
          plan(ROOT, None, None, phrase, {"merchant": "partner"})
    for phrase in ("给现有商城接入小程序支付，普通直连商户，需要退款，不分账。", "小程序登录后支付，需要退款，不分账"):
      question = plan(ROOT, None, None, phrase, {})
      self.assertEqual(question["id"], "merchant")
      self.assertEqual(question["answers"], {"refund": "yes", "sharing": "no"})
      direct = plan(ROOT, None, None, phrase, dict(question["answers"], merchant="direct"))
      self.assertEqual([s["scenario"] for s in direct["steps"]],
                       ["miniapp-login", "pay-jsapi", "pay-notify", "pay-refund"])
      partner = plan(ROOT, None, None, phrase, dict(question["answers"], merchant="partner"))
      self.assertFalse(partner["scenarios"])
    phrase = "小程序登录后支付，不需要退款，不需要分账"
    self.assertEqual(plan(ROOT, None, None, phrase, {})["answers"], {"refund": "no", "sharing": "no"})
    with self.assertRaisesRegex(ValueError, "冲突"):
      plan(ROOT, None, None, phrase, {"merchant": "direct", "refund": "yes"})
    with self.assertRaisesRegex(ValueError, "冲突"):
      plan(ROOT, None, None, phrase + "，需要退款", {})
    self.assertEqual(plan(ROOT, None, None, "公众号网页授权后支付，普通商户 V3，不分账", {})["id"], "refund")
    self.assertEqual(plan(ROOT, None, None, "小程序登录后支付，普通商户 V3，不退款", {})["id"], "sharing")

  def test_checkout_does_not_infer_refund_submission_or_merchant_from_other_clauses(self):
    for phrase in ("小程序登录后支付，普通商户 V3，退款查询，不分账",
                   "公众号网页授权后支付，普通商户 V3，只接退款通知，不分账",
                   "小程序登录后支付，普通商户 V3，是否需要退款，不分账",
                   "小程序登录后支付，服务商 V3，不退款，不分账",
                   "小程序登录后支付，境外普通商户 V3，只收款",
                   "公众号网页授权后支付，普通商户 V2，只收款"):
      with self.subTest(phrase=phrase):
        self.assertEqual(plan(ROOT, None, None, phrase, {})["status"], "question")

  def test_login_checkout_respects_refunds_account_mode_and_catalog(self):
    phrase = "小程序登录后微信支付"
    answers = dict(merchant="direct", refund="full", sharing="no")
    full = plan(ROOT, None, None, phrase, answers)
    expected = ["miniapp-login", "pay-jsapi", "pay-notify", "pay-refund", "pay-refund-query", "pay-refund-notify"]
    self.assertTrue(all(step["template"]["scenarios"] == expected for step in full["steps"]))
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      export_template(compose(ROOT, ["multi-tenant"], maven_sdk="4.8.7.B"), root / "shop")
      result = plan(ROOT, root / "shop", None, phrase, answers)
      self.assertEqual(result["steps"][0]["scenario"], "multi-tenant")
      self.assertTrue(all("scenarios" not in step.get("template", {}) for step in result["steps"]))
      docs = root / "docs/ai"
      docs.mkdir(parents=True)
      data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      data["capabilities"] = [row for row in data["capabilities"] if row["id"] != "pay-notify"]
      (docs / "capabilities.json").write_text(json.dumps(data))
      with self.assertRaisesRegex(ValueError, "所选版本缺少"):
        plan(root, None, None, phrase, answers)

  def test_payment_status_is_not_a_new_order(self):
    for phrase in ("小程序支付订单查询", "查询微信支付订单", "微信支付 V3 查单", "微信支付查询订单状态",
                   "只查 JSAPI 支付状态", "查询微信支付结果", "APP 支付结果查询", "公众号支付订单状态",
                   "微信扫码支付状态查询", "查询订单支付状态", "查一下这笔订单是否已支付",
                   "按商户订单号查单", "按 out_trade_no 查询是否已支付", "queryOrderV3", "JSAPI 查单",
                   "按微信支付订单号查单", "查看订单是否已经支付", "小程序支付按商户订单号查询",
                   "小程序支付已经下单，只查支付状态", "已下单，不要再下单，只查微信支付结果"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase + " private-text", {})
        self.assertNotIn("private-text", json.dumps(result))
        self.assertEqual(result["topic"], "pay-order-query")
        step, = result["steps"]
        self.assertEqual(step["template"]["path"], "templates/pay-order-query")
        self.assertIn("pay.queryOrderV3(null, orderNo)", step["examples"][0])
        self.assertNotIn("createOrderV3", step["examples"][0])
        self.assertNotIn("notify-url", result["dependencies"][0].get("configurationExample", ""))
    for phrase in ("查单", "订单查询", "查询订单", "查询订单状态"):
      result = plan(ROOT, None, None, phrase, {})
      self.assertEqual(set(result["choices"]), {"pay-order-query", "pay-refund-query", "store-order"})
      self.assertNotIn("steps", result)
    for phrase in ("服务商微信支付查单", "子商户支付订单查询", "微信支付 V2 查单", "跨境支付订单查询"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")
    for phrase, scenario in (("微信小店订单查询", "store-order"), ("小店查单", "store-order"),
                             ("微信支付退款查询", "pay-refund-query"), ("退款单号查单", "pay-refund-query"),
                             ("支付结果通知", "pay-notify"), ("小程序支付", "pay-jsapi")):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], scenario)
    for phrase in ("JSAPI 下单和支付查单", "支付查单和退款查询", "支付成功回调和查询支付状态"):
      result = plan(ROOT, None, None, phrase, {})
      self.assertEqual(result["id"], "topic")
      self.assertIn("pay-order-query", result["choices"])

  def test_existing_payment_is_context_for_lookup(self):
    for phrase in ("小程序支付查询", "小程序支付查询交易状态", "只想查一下微信支付交易状态",
                   "JSAPI 交易查询", "微信支付交易查询", "小程序支付只需查单，不用下单",
                   "小程序支付已下单，查一下订单状态", "小程序支付订单已创建，想知道是否支付成功",
                   "小程序支付下单超时，只查支付结果", "小程序支付下单后怎么查询支付结果",
                   "不要重新发起小程序支付，只查交易状态", "不要 JSAPI 下单，查询支付状态",
                   "JSAPI 下单已接好，只要查单"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual(result["topic"], "pay-order-query")
        self.assertEqual([step["scenario"] for step in result["steps"]], ["pay-order-query"])
    for phrase in ("JSAPI 下单和查询支付状态", "小程序支付下单并查询支付结果"):
      self.assertEqual(set(plan(ROOT, None, None, phrase, {})["choices"]), {"pay-jsapi", "pay-order-query"})
    for phrase, scenario in (("JSAPI 下单", "pay-jsapi"), ("小程序支付查询退款", "pay-refund-query"),
                             ("微信支付交易结果通知", "pay-notify")):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], scenario)

  def test_status_checkout_retains_declared_refund_and_sharing_choices(self):
    from wxjava import search
    for prefix, channel in (("Native 下单、查单和支付回调", "native-query"),
                            ("微信 APP 支付，下单、查单和通知", "app-query"),
                            ("微信外 H5 下单、查单和回调", "h5-query"),
                            ("微信内 H5 支付，下单、查单和通知", "jsapi-query"),
                            ("已有扫码支付，只接查单和通知", "existing")):
      with self.subTest(channel=channel):
        self.assertEqual(plan(ROOT, None, None, prefix + "，不退款，不分账", {}),
                         plan(ROOT, None, None, prefix, {}))
        request = prefix + "，申请退款、查询退款和退款通知"
        question = plan(ROOT, None, None, request, {})
        self.assertEqual(question["id"], "merchant")
        self.assertEqual(question["channelHint"], channel)
        self.assertEqual(question["answers"], {"refund": "full"})
        pending = plan(ROOT, None, None, request, {"merchant": "direct"})
        self.assertEqual(pending["id"], "sharing")
        answers = dict(merchant="direct", channel=channel, refund="full", sharing="no")
        self.assertEqual(pending["answers"], {k: v for k, v in answers.items() if k != "sharing"})
        complete = request + "，普通商户 V3，不分账"
        expected = plan(ROOT, None, None, "payment", answers)
        self.assertEqual(plan(ROOT, None, None, complete, {}), expected)
        self.assertEqual([row["id"] for row in search(complete)["matches"]],
                         [step["scenario"] for step in expected["steps"]])
        self.assertEqual(plan(ROOT, None, None, request, answers), expected)
        with self.assertRaisesRegex(ValueError, "冲突"):
          plan(ROOT, None, None, request + "，不退款", {})
        with self.assertRaisesRegex(ValueError, "冲突"):
          plan(ROOT, None, None, request, {"channel": "miniapp"})
    for request in ("Native 下单、查单或通知", "服务商 Native 下单、查单和回调",
                    "扫码支付出码、查单和通知用户", "Native 下单、查单和回调，退款查询"):
      self.assertNotIn("channelHint", search(request + "，需要退款，不分账"))

  def test_payment_export_keeps_selected_refunds_across_channels(self):
    channels = {
      "native": ["pay-native"], "h5": ["pay-h5"], "app": ["pay-app"],
      "native-query": ["pay-native", "pay-order-query"], "app-query": ["pay-app", "pay-order-query"],
      "h5-query": ["pay-h5", "pay-order-query"], "jsapi-query": ["pay-jsapi", "pay-order-query"],
      "existing": ["pay-order-query"],
    }
    for channel, checkout in channels.items():
      for refund, tail in (("no", []), ("yes", ["pay-refund"]),
                           ("full", ["pay-refund", "pay-refund-query", "pay-refund-notify"])):
        with self.subTest(channel=channel, refund=refund):
          answers = dict(merchant="direct", channel=channel, refund=refund, sharing="no")
          result = plan(ROOT, None, None, "payment", answers)
          expected = checkout + ["pay-notify"] + tail
          self.assertEqual([step["scenario"] for step in result["steps"]], expected)
          self.assertTrue(all(step["template"]["scenarios"] == expected for step in result["steps"]))
          self.assertIn("`" + " ".join(expected) + "`", handoff(result)["markdown"])
          exported = compose(ROOT, expected, maven_sdk="4.8.7.B")
          self.assertEqual(exported["starters"], ["wx-java-pay-spring-boot-starter"])
          config, = [row["content"] for row in exported["files"] if row["role"] == "config"]
          self.assertEqual(config.count("WX_PAY_REFUND_NOTIFY_URL"), int(bool(tail)))
          self.assertEqual(config.count("WX_PAY_NOTIFY_URL"), int(channel != "existing"))

  def test_payment_export_never_silently_drops_an_incompatible_refund_step(self):
    answers = dict(merchant="direct", channel="native-query", refund="full", sharing="no")
    with patch("plan.available", side_effect=lambda root, name, *args: name != "pay-refund-query"):
      partial = plan(ROOT, None, None, "payment", answers)
    self.assertIn("未提供完整", " ".join(partial["notes"]))
    self.assertNotIn("## 组合导出", handoff(partial)["markdown"])
    self.assertTrue(all("scenarios" not in step.get("template", {}) for step in partial["steps"]))

    def strategy(local, version, item, name, test, examples):
      return {"strategy": "adapt" if name == "pay-refund-notify" else "sameVersion"}

    with patch("plan.compatibility", side_effect=strategy):
      incompatible = plan(ROOT, None, None, "payment", answers)
    self.assertTrue(all("scenarios" not in step["template"] for step in incompatible["steps"]))
    self.assertIn("实际 SDK", " ".join(incompatible["notes"]))
    self.assertNotIn("includedProjects", incompatible)
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      path = root / "docs/ai/capabilities.json"
      path.parent.mkdir(parents=True)
      data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      data["capabilities"] = [row for row in data["capabilities"] if row["id"] != "pay-refund-notify"]
      path.write_text(json.dumps(data))
      with self.assertRaisesRegex(ValueError, "所选版本缺少支付"):
        plan(root, None, None, "payment", answers)

  def test_native_checkout_with_explicit_query_and_notification(self):
    scenarios = ["pay-native", "pay-order-query", "pay-notify"]
    answers = dict(merchant="direct", channel="native-query", refund="no", sharing="no")
    for phrase in ("PC 网站扫码支付，出码、查单和通知", "Native 下单、查单和支付回调",
                   "扫码支付下单并接收支付成功通知和查询支付状态", "微信支付 Native 扫码下单+查单+回调"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual([s["scenario"] for s in result.get("steps", [])], scenarios)
        self.assertEqual(result, plan(ROOT, None, None, "payment", answers))
        for step in result["steps"]:
          self.assertEqual(step["template"]["scenarios"], scenarios)
    for phrase in ("不要重新 Native 下单，查单和支付回调", "扫码支付不要重新下单，只接查单和通知",
                   "已有扫码支付，不再出码，只查单和通知", "无需再发起 Native 下单，查单和通知",
                   "不要新增 Native 下单，查单和回调", "不用重新做扫码支付出码，查单和通知"):
      with self.subTest(phrase=phrase):
        steps = plan(ROOT, None, None, phrase, {})["steps"]
        self.assertEqual([s["scenario"] for s in steps], scenarios[1:])
    for phrase in ("服务商 Native 下单、查单和回调", "跨境扫码支付，出码、查单和通知",
                   "Native 下单、查单或回调", "扫码支付出码、查单和通知用户",
                   "扫码支付出码、查单和通知，不要重新下单", "已有扫码支付，查单和通知还要重新下单"):
      self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      docs = root / "docs/ai"
      docs.mkdir(parents=True)
      data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      data["capabilities"] = [row for row in data["capabilities"] if row["id"] != "pay-native"]
      (docs / "capabilities.json").write_text(json.dumps(data))
      for topic, selected in (("Native 下单、查单和支付回调", {}), ("payment", answers)):
        with self.assertRaisesRegex(ValueError, "所选版本缺少"):
          plan(root, None, None, topic, selected)

  def test_checkout_query_and_notice_use_the_actual_channel(self):
    for scenario, phrases in (
        ("pay-app", ("微信 APP 支付，下单、查单和通知", "APP 下单、查单和支付回调",
                     "移动应用支付下单、查单和通知", "原生应用支付下单、查单和通知", "微信支付 V3 APP 下单、查单和通知")),
        ("pay-h5", ("微信外 H5 支付，下单、查单和通知", "微信外手机浏览器支付下单、查单和通知",
                    "微信外 H5 下单、查单和回调", "外部浏览器支付下单并处理支付回调和查单", "微信支付 V3 H5 下单、查单和通知")),
        ("pay-jsapi", ("微信内 H5 支付，下单、查单和通知", "微信内 H5 下单、查单和回调",
                       "微信支付 V3 JSAPI 下单、查单和通知", "JSAPI 下单、查单和通知",
                       "公众号网页支付，下单、查单和通知", "小程序支付下单、查单和通知"))):
      expected = [scenario, "pay-order-query", "pay-notify"]
      answers = dict(merchant="direct", channel=scenario[4:] + "-query", refund="no", sharing="no")
      for phrase in phrases:
        with self.subTest(phrase=phrase):
          result = plan(ROOT, None, None, phrase, {})
          self.assertEqual([s["scenario"] for s in result.get("steps", [])], expected)
          self.assertEqual(result, plan(ROOT, None, None, "payment", answers))
          for step in result["steps"]:
            self.assertEqual(step["template"]["scenarios"], expected)
      with tempfile.TemporaryDirectory() as tmp:
        root = Path(tmp)
        docs = root / "docs/ai"
        docs.mkdir(parents=True)
        data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
        data["capabilities"] = [row for row in data["capabilities"] if row["id"] != scenario]
        (docs / "capabilities.json").write_text(json.dumps(data))
        for topic, selected in ((phrases[0], {}), ("payment", answers)):
          with self.assertRaisesRegex(ValueError, "所选版本缺少"):
            plan(root, None, None, topic, selected)
    for phrase in ("已有 APP 下单，只接查单和通知", "已完成微信内 H5 下单，查单和通知", "已有微信外 H5 支付下单，只查单和回调",
                   "微信外 H5 支付不要重新下单，查单和回调", "无需再发起 JSAPI 下单，查单和通知"):
      with self.subTest(phrase=phrase):
        steps = plan(ROOT, None, None, phrase, {})["steps"]
        self.assertEqual([s["scenario"] for s in steps], ["pay-order-query", "pay-notify"])
    for phrase in ("服务商 APP 下单、查单和回调", "APP 支付 V2 下单、查单和通知",
                   "微信内外 H5 支付下单、查单和通知", "微信外 JSAPI 下单、查单和通知",
                   "微信外 H5 下单、查单和通知，别重新下单", "微信内 H5 下单、查单或通知",
                   "服务商 H5 下单、查单和回调", "微信内 H5 支付下单、查单和通知用户"):
      with self.subTest(phrase=phrase):
        self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))

  def test_existing_checkout_combines_query_and_callback_without_creation(self):
    answers = dict(merchant="direct", channel="existing", refund="no", sharing="no")
    scenarios = ["pay-order-query", "pay-notify"]
    for phrase in ("已有扫码支付，只接查单和通知", "扫码支付已下单，只做查单+回调",
                   "已完成 Native 下单，查单和通知", "已有 JSAPI 下单，只接查单和通知",
                   "已有小程序支付下单，只接查单和回调", "小程序支付不要重新下单，只接查单和通知",
                   "Native 扫码支付已接入，只接收支付通知和查询订单状态",
                   "已有小程序支付，只需查单并接收支付成功通知", "微信外 H5 支付只查单和支付回调"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual([s["scenario"] for s in result.get("steps", [])], scenarios)
        self.assertEqual(result, plan(ROOT, None, None, "payment", answers))
        self.assertNotIn("createOrderV3", str(result["steps"]))
        self.assertEqual(len(result["dependencies"]), 1)
        for step in result["steps"]:
          self.assertEqual(step["template"]["scenarios"], scenarios)
        self.assertIn("境内普通商户", handoff(result)["markdown"])
    with self.assertRaisesRegex(ValueError, "冲突"):
      plan(ROOT, None, None, "已有扫码支付，只接查单和通知", dict(answers, channel="native"))
    with patch("plan.available", side_effect=lambda root, name, *args: name == "pay-order-query"):
      partial = plan(ROOT, None, None, "已有扫码支付，只接查单和通知", {})
      self.assertNotIn("scenarios", partial["steps"][0]["template"])
      self.assertNotIn("template", partial["steps"][1])
      self.assertIn("未提供完整", " ".join(partial["notes"]))
    for phrase in ("已有扫码支付，只查单和通知用户", "小程序支付只查单和通知买家", "已有扫码支付，查单或回调",
                   "已有扫码支付，处理回调还是查单", "已有扫码支付，只查单和退款通知",
                   "服务商扫码支付已下单，只查单和通知",
                   "已有扫码支付，只查单和通知以及小程序订阅消息"):
      with self.subTest(phrase=phrase):
        self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      docs = root / "docs/ai"
      docs.mkdir(parents=True)
      for missing in scenarios:
        data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
        data["capabilities"] = [row for row in data["capabilities"] if row["id"] != missing]
        (docs / "capabilities.json").write_text(json.dumps(data))
        for topic, selected in (("已有扫码支付，只接查单和通知", {}), ("payment", answers)):
          with self.assertRaisesRegex(ValueError, "所选版本缺少支付"):
            plan(root, None, None, topic, selected)

  def test_jsapi_query_and_payment_reports_track_their_own_services(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "shop"
      scenarios = ["pay-jsapi", "pay-order-query", "pay-notify"]
      export_template(compose(ROOT, scenarios, maven_sdk="4.8.7.B"), project)
      xml = project / "target/surefire-reports/TEST-Payment.xml"
      xml.parent.mkdir(parents=True)
      cases = []
      for name in ("BoundCheckoutTest", "PaymentStatusTest"):
        test = project / f"src/test/java/example/wxjava/{name}.java"
        methods = re.findall(r"@Test\s+public void (\w+)\(\)", test.read_text())
        self.assertEqual(len(methods), 4)
        cases.extend(f'<testcase classname="example.wxjava.{name}" name="{method}"/>' for method in methods)
      xml.write_text("<testsuite>" + "".join(cases) + "</testsuite>")

      def review():
        answers = dict(merchant="direct", channel="jsapi-query", refund="no", sharing="no")
        result = plan(ROOT, project, None, "payment", answers, review=True, with_snapshot=True)
        self.assertIn("只读查单与通知入账", handoff(result)["markdown"])
        gaps = result["snapshot"]["scenarios"]
        return gaps["pay-jsapi"]["gaps"]["checkoutTest"], gaps["pay-order-query"]["gaps"]["flowTest"]

      self.assertEqual(review(), (0, 0))
      for stem, expected in (("PayJsapi", (1, 0)), ("PayOrderQuery", (0, 1)), ("PayNotify", (1, 1))):
        service = project / f"src/main/java/example/wxjava/{stem}Service.java"
        before = service.stat().st_mtime_ns
        later = xml.stat().st_mtime_ns + 1000000000
        os.utime(service, ns=(later, later))
        self.assertEqual(review(), expected, stem)
        os.utime(service, ns=(before, before))

  def test_existing_scan_checkout_followups_do_not_create_a_new_order(self):
    for operation, phrases in {
        "pay-order-query": ("已有 Native 扫码支付，只查订单状态", "扫码支付已经下单，只需要查单",
                            "已有 Native 下单，只查单", "不要重新 Native 下单，只查单",
                            "已有扫码支付，不要出码，只查单",
                            "PC 网站扫码支付，只需要查询支付状态", "支付二维码已生成，只查询订单状态",
                            "Native 扫码支付下单超时，仅需查单", "JSAPI 下单已接好，只需要查单",
                            "微信扫码收款，只查订单状态", "Native 下单已接好，只查单"),
        "pay-notify": ("Native 扫码支付回调", "PC 网站扫码支付已经下单，只需要回调通知",
                       "已有 Native 下单，只接支付回调", "已有 JSAPI 下单，只接支付回调",
                       "已有扫码支付，不需要下单，只接支付通知", "已有扫码支付，只接支付回调，不要重新下单",
                       "已接入扫码支付，只接收回调", "扫码支付只需要接入支付结果通知",
                       "微信外 H5 支付已下单，仅处理支付通知", "扫码支付已下单，需要接收异步通知"),
        "pay-refund-notify": ("Native 扫码支付退款通知", "扫码支付已下单，只接收退款通知"),
        "pay-refund-query": ("Native 扫码支付退款查询", "扫码支付，只需要查询退款状态"),
    }.items():
      for phrase in phrases:
        with self.subTest(phrase=phrase):
          result = plan(ROOT, None, None, phrase, {})
          self.assertEqual([s["scenario"] for s in result.get("steps", [])], [operation])
          self.assertNotIn("createOrderV3", str(result["steps"][0]["examples"]))
          self.assertEqual(result["steps"][0]["template"]["path"], "templates/" + operation)
    for phrase in ("Native 扫码支付", "PC 网站生成微信支付二维码", "微信支付 Native 扫码下单", "Native 下单"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], "pay-native")
    for phrase in ("服务商 Native 扫码支付回调", "跨境扫码支付已下单，只需要查单", "微信支付 V2 扫码支付回调"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")
    for phrase in ("扫码支付下单和支付通知", "Native 扫码支付下单并查询支付状态",
                   "扫码支付后通知用户", "Native 扫码支付前端回调", "已有扫码支付，只通知用户"):
      self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))
    self.assertEqual(plan(ROOT, None, None, "Native 扫码支付成功后发小程序订阅消息", {})["topic"],
                     "miniapp-subscribe")

  def test_legacy_guide_cannot_turn_payment_lookup_into_order_creation(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      docs = root / "docs/ai"
      docs.mkdir(parents=True)
      data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      data["capabilities"] = [row for row in data["capabilities"] if row["id"] != "pay-order-query"]
      (docs / "capabilities.json").write_text(json.dumps(data))
      for phrase in ("小程序支付订单查询", "查询微信支付结果", "queryOrderV3", "pay-order-query",
                     "小程序支付已下单，查一下订单状态", "已有 Native 扫码支付，只查订单状态"):
        with self.assertRaisesRegex(ValueError, "所选版本缺少支付查单"):
          plan(root, None, None, phrase, {})
      data["capabilities"] = [row for row in data["capabilities"] if row["id"] != "pay-notify"]
      (docs / "capabilities.json").write_text(json.dumps(data))
      with self.assertRaisesRegex(ValueError, "所选版本缺少支付通知"):
        plan(root, None, None, "扫码支付已经下单，只需要回调通知", {})

  def test_checkout_channel_depends_on_the_browser(self):
    cases = {
      "pay-jsapi": ("微信内 H5 支付", "在微信内打开的 H5 页面发起微信支付", "公众号 H5 支付", "微信公众号网页支付",
                    "微信内网页支付", "微信浏览器内 H5 支付", "微信内置浏览器支付", "小程序内 JSAPI 支付",
                    "公众号里的 H5 支付", "微信内的 H5 支付", "微信内打开的手机 H5 网页支付"),
      "pay-h5": ("微信外 H5 支付", "微信外浏览器支付", "微信外手机浏览器支付", "外部浏览器微信支付",
                 "手机 H5 网页支付", "H5 支付"),
    }
    for scenario, phrases in cases.items():
      for phrase in phrases:
        with self.subTest(phrase=phrase):
          step, = plan(ROOT, None, None, phrase, {})["steps"]
          self.assertEqual(step["scenario"], scenario)
          self.assertIn("TradeTypeEnum." + scenario[4:].upper(), step["examples"][0])
    for phrase in ("微信内和微信外 H5 支付", "微信内 H5 支付和外部浏览器支付", "微信外 JSAPI 支付",
                   "服务商微信内 H5 支付", "企业微信内 H5 支付", "小程序内 H5 支付", "微信内 H5 支付 V2",
                   "微信内 H5 登录后支付", "外部手机浏览器 JSAPI 支付", "小程序内打开的 H5 支付"):
      with self.subTest(phrase=phrase):
        self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")

  def test_browser_context_does_not_turn_followups_into_checkout(self):
    for phrase, scenario in (("微信内 H5 支付回调", "pay-notify"), ("公众号 H5 支付结果通知", "pay-notify"),
                             ("微信内 H5 支付查询", "pay-order-query"), ("微信外浏览器支付查单", "pay-order-query"),
                             ("微信内 H5 支付只查支付状态", "pay-order-query"),
                             ("微信内 H5 支付退款通知", "pay-refund-notify"),
                             ("微信内 H5 支付成功发公众号模板消息", "mp-template"),
                             ("微信内 H5 支付成功后发公众号模板消息", "mp-template")):
      with self.subTest(phrase=phrase):
        step, = plan(ROOT, None, None, phrase, {})["steps"]
        self.assertEqual(step["scenario"], scenario)
        self.assertNotIn("createOrderV3", step["examples"][0])

  def test_payment_callbacks_do_not_expand_into_order_creation(self):
    for phrase in ("支付成功回调", "请接入小程序支付回调", "小程序微信支付的结果通知", "公众号支付成功通知",
                   "接收微信支付 API v3 的异步通知", "微信支付 V3 回调", "微信支付 JSAPI 回调",
                   "JSAPI 支付结果回调", "Native 支付异步通知", "APP支付回调", "H5 支付通知",
                   "微信扫码支付完成回调", "微信支付 V3，处理支付成功通知", "微信支付 V3，只接收支付成功通知",
                   "已有下单接口，只处理小程序支付回调", "parseOrderNotifyV3Result"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase + " private-text", {})
        self.assertNotIn("private-text", json.dumps(result))
        self.assertEqual(result["topic"], "pay-notify")
        step, = result["steps"]
        self.assertEqual(step["template"]["path"], "templates/pay-notify")
        self.assertIn(".parseOrderNotifyV3Result(", step["examples"][0])
        self.assertNotIn(".createOrderV3(", step["examples"][0])

    for phrase in ("服务商小程序支付回调", "子商户支付成功通知", "微信支付 V2 回调", "跨境 APP 支付通知"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")
    for phrase in ("小程序支付和支付成功回调", "微信支付 JSAPI 下单并接收支付异步通知",
                   "下单并处理支付回调", "小程序支付回调和统一下单"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")
    pair = ["pay-notify", "pay-refund-notify"]
    for phrase in ("小程序支付回调和退款回调", "支付和退款回调", "同时接入微信支付和退款通知",
                   "已有下单和退款，只接支付和退款回调", "退款回调和支付回调", "微信支付 V3 支付通知和退款通知",
                   "支付回调和退款回调，不要发送消息", "支付和退款回调后不发公众号模板消息"):
      with self.subTest(phrase=phrase):
        steps = plan(ROOT, None, None, phrase, {})["steps"]
        self.assertEqual([step["scenario"] for step in steps], pair)
        for step in steps:
          self.assertEqual(step["template"]["scenarios"], pair)
    for phrase in ("支付回调或退款回调", "前端支付回调和退款回调", "微信支付 V2 支付和退款通知", "服务商支付和退款回调"):
      self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))
    self.assertEqual(plan(ROOT, None, None, "微信支付和退款查询", {})["topic"], "pay-refund-query")
    for phrase in ("微信支付 V3 退款结果通知", "小程序支付退款通知", "公众号支付的部分退款回调"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], "pay-refund-notify")
    for phrase in ("小程序支付成功通知用户", "支付成功后通知用户", "给买家发送支付结果通知", "前端支付成功回调"):
      question = plan(ROOT, None, None, phrase, {})
      self.assertEqual(question["id"], "topic")
      self.assertNotIn("steps", question)

  def test_message_recipient_distinguishes_welcome_push_and_member_delivery(self):
    for phrase in ("公众号关注后回复消息", "公众号关注后自动回复欢迎语", "公众号被动回复"):
      step, = plan(ROOT, None, None, phrase, {})["steps"]
      self.assertEqual(step["scenario"], "mp-message")
      self.assertIn("welcomeOnce", step["template"]["integration"])
    for phrase in ("给公众号粉丝发送消息", "公众号向用户主动推送通知", "公众号主动发送消息"):
      question = plan(ROOT, None, None, phrase, {})
      self.assertEqual(question["id"], "direction")
      self.assertEqual(set(question["choices"]), {"push", "subscribe"})
      for answer, expected in (("push", "mp-template"), ("subscribe", "mp-subscribe")):
        step, = plan(ROOT, None, None, phrase, {"direction": answer})["steps"]
        self.assertEqual(step["scenario"], expected)
      with self.assertRaisesRegex(ValueError, "冲突"):
        plan(ROOT, None, None, phrase, {"direction": "reply"})
    for phrase in ("企业微信给员工推送消息", "企微给成员发消息"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], "cp-message")

  def test_user_messages_after_payment_do_not_trigger_merchant_operations(self):
    for scenario, method, phrases in (
        ("miniapp-subscribe", "sendSubscribeMsg",
         ("小程序发订阅通知", "小程序支付成功后给用户发订阅消息", "微信支付完成后，向客户推送小程序订阅消息",
          "退款完成后给用户发小程序订阅通知", "小程序支付退款成功后发送订阅消息",
          "支付成功通知用户，使用小程序订阅消息", "微信退款成功后给买家发小程序订阅消息")),
        ("mp-subscribe", "send", ("支付成功后给用户发公众号订阅消息", "公众号支付完成后推送订阅通知")),
        ("mp-template", "sendTemplateMsg",
         ("公众号支付完成后给用户发送模板消息", "退款成功后推送公众号模板消息"))):
      for phrase in phrases:
        with self.subTest(phrase=phrase):
          result = plan(ROOT, None, None, phrase, {})
          self.assertEqual(result.get("topic"), scenario, result.get("choices"))
          step, = result["steps"]
          self.assertIn("." + method + "(", step["examples"][0])
    for phrase, callback in (("退款成功通知用户", "pay-refund-notify"), ("给买家发送退款结果通知", "pay-refund-notify"),
                             ("微信支付退款完成后通知客户", "pay-refund-notify"), ("小程序支付后给用户发通知", "pay-notify"),
                             ("微信支付异步通知给用户", "pay-notify")):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual(set(result["choices"]), {callback, "miniapp-subscribe", "mp-subscribe", "mp-template"})
        self.assertNotIn("steps", result)
    for phrase, other in (("小程序支付和订阅消息", "pay-jsapi"), ("处理支付回调或发送小程序订阅消息", "pay-notify"),
                          ("申请退款后给用户发小程序订阅消息", "pay-refund"), ("退款回调和小程序订阅消息", "pay-refund-notify")):
      with self.subTest(phrase=phrase):
        self.assertEqual(set(plan(ROOT, None, None, phrase, {})["choices"]), {other, "miniapp-subscribe"})

  def test_callback_and_delivery_respect_requested_scope(self):
    for callback, event in (("pay-notify", "支付回调"), ("pay-refund-notify", "退款成功通知")):
      for delivery, label in (("miniapp-subscribe", "小程序订阅消息"), ("mp-subscribe", "公众号订阅通知"),
                              ("mp-template", "公众号模板消息"), ("cp-message", "企业微信应用消息")):
        for phrase, selected in ((f"已有{event}，只需要发送{label}", delivery),
                                 (f"{event}已经接好，仅推送{label}", delivery),
                                 (f"处理{event}后暂不发{label}", callback),
                                 (f"只接收{event}，不要发送{label}", callback)):
          with self.subTest(phrase=phrase):
            result = plan(ROOT, None, None, phrase, {})
            direct = plan(ROOT, None, None, selected, {})
            if selected == callback:
              self.assertEqual(result, direct)
              continue
            self.assertEqual(result["steps"], direct["steps"])
            self.assertEqual(result["dependencies"], direct["dependencies"])
            source = "paid" if callback == "pay-notify" else "refunded"
            answers = dict(recipient="existing-event", source=source, delivery=delivery)
            self.assertEqual(result, plan(ROOT, None, None, "messaging", answers))
            checklist = handoff(result)["markdown"]
            for hint in ("复用已有", "事务提交后", "重复回调", "发送超时", "不能跨应用复用",
                         "首次入账" if source == "paid" else "ABNORMAL"):
              self.assertIn(hint, checklist)
            if delivery == "cp-message":
              self.assertIn("UserID", checklist)
            self.assertNotIn("商户私钥", checklist)
    for phrase, selected in (("已接入微信支付 V3 退款回调，只给财务发企微应用消息", "cp-message"),
                             ("小程序支付回调已实现，只给公众号用户发订阅消息", "mp-subscribe"),
                             ("收到支付回调后，无需给用户推送小程序订阅通知", "pay-notify")):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["steps"], plan(ROOT, None, None, selected, {})["steps"], phrase)
    for phrase, choices in (("已有支付回调，只发企业微信通知", {"cp-message", "cp-robot"}),
                            ("退款回调已接好，只发公众号消息", {"mp-subscribe", "mp-template"}),
                            ("已有支付回调，只发订阅消息", {"miniapp-subscribe", "mp-subscribe"})):
      self.assertEqual(set(plan(ROOT, None, None, phrase, {})["choices"]), choices)
    for phrase in ("已有前端支付回调，只发公众号模板消息", "已有服务商支付回调，只发公众号模板消息",
                   "已有微信支付 V2 回调，只发送企业微信应用消息", "支付回调后不发送小程序订阅消息，改发公众号模板消息",
                   "支付回调后发公众号模板消息还是小程序订阅消息", "已有支付回调，只给用户发通知",
                   "支付回调或退款回调后发送小程序订阅消息"):
      with self.subTest(phrase=phrase):
        self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))

  def test_dual_callbacks_keep_verification_and_idempotency_requests(self):
    pair = plan(ROOT, None, None, "payment", {"merchant": "direct-callbacks"})
    for phrase in ("支付和退款回调，验签后处理", "微信支付和退款的异步回调都要接",
                   "微信支付 V3 支付成功和退款成功通知，需要验签、解密和幂等处理",
                   "接入微信支付及退款通知并验签", "支付通知和退款通知验签、解密、幂等",
                   "退款和支付的异步通知都接入", "退款结果通知与支付成功通知都需要验签解密",
                   "需要支付和退款通知，验签解密", "支付和退款回调，需验签、解密、幂等处理",
                   "同时接收支付回调和退款回调，做幂等处理。"):
      with self.subTest(phrase=phrase):
        self.assertEqual(plan(ROOT, None, None, phrase, {}), pair)
    for phrase in ("前端支付和退款回调，验签后处理", "客户端支付和退款回调都要接",
                   "服务商支付和退款通知都要验签", "微信支付 V2 支付和退款回调都接入",
                   "支付和退款回调，不验签", "支付和退款回调，跳过验签", "支付和退款回调或只接退款回调"):
      with self.subTest(phrase=phrase):
        self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))
    for phrase in ("微信支付退款回调验签解密", "微信支付的退款通知，需要验签"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], "pay-refund-notify")

  def test_dual_callback_plan_keeps_both_operations(self):
    for label, delivery in (("小程序订阅消息", "miniapp-subscribe"), ("公众号模板消息", "mp-template"),
                            ("公众号订阅通知", "mp-subscribe"), ("企业微信应用消息", "cp-message"),
                            ("企业微信群机器人消息", "cp-robot")):
      answers = dict(recipient="payment-event", event="both", delivery=delivery)
      expected = plan(ROOT, None, None, "messaging", answers)
      selection = ["pay-notify", "pay-refund-notify", delivery]
      self.assertEqual([step["scenario"] for step in expected["steps"]], selection)
      self.assertEqual(len(expected["dependencies"]), 2)
      for step in expected["steps"]:
        self.assertEqual(step["template"]["scenarios"], selection)
      for prefix in ("支付和退款回调后", "处理支付回调和退款回调后", "支付和退款回调，验签解密后",
                     "接收微信支付 V3 支付成功通知及退款成功通知后，"):
        self.assertEqual(plan(ROOT, None, None, prefix + "发送" + label, {}), expected)
      existing = plan(ROOT, None, None, "已有支付和退款回调，只发" + label, {})
      self.assertEqual([step["scenario"] for step in existing["steps"]], [delivery])
      for result in (expected, existing):
        self.assertIn("退款单号", handoff(result)["markdown"])
        self.assertIn("首次入账", handoff(result)["markdown"])
    phrase = "支付和退款回调后发送订阅消息"
    self.assertEqual(plan(ROOT, None, None, phrase, {})["answers"], dict(recipient="payment-event", event="both"))
    with self.assertRaisesRegex(ValueError, "冲突"):
      plan(ROOT, None, None, phrase, dict(event="paid", delivery="mp-subscribe"))
    for prefix in ("前端支付和退款回调后", "服务商支付和退款回调后", "微信支付 V2 支付和退款回调后"):
      self.assertNotIn("steps", plan(ROOT, None, None, prefix + "发公众号模板消息", {}))

  def test_dual_callback_reports_belong_to_their_respective_steps(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "shop"
      selection = ["pay-notify", "pay-refund-notify", "mp-subscribe"]
      export_template(compose(ROOT, selection, maven_sdk="4.8.7.B", java_package="com.shop.notice",
                              test_framework="junit5"), project)
      folder = project / "src/test/java/com/shop/notice"
      reports = project / "target/surefire-reports"
      reports.mkdir(parents=True)

      def check(paid, refunded):
        result = plan(ROOT, project, None, "支付和退款回调后发订阅通知", {"delivery": "mp-subscribe"},
                      review=True, with_snapshot=True)
        for step, stem, status in zip(result["steps"], ("Paid", "Refund"), (paid, refunded)):
          flow = step["review"]["flowTest"]
          self.assertTrue(flow["file"].endswith(stem + "MpSubscribeTest.java"))
          self.assertEqual(flow["execution"]["status"], status)
          gaps = result["snapshot"]["scenarios"][step["scenario"]]["gaps"]
          self.assertEqual(gaps["flowTest"], int(status != "passed"))
          match, = [item for item in step["template"]["mergeChecks"] if item["role"] == "flowTest"]
          self.assertEqual(match["matches"][0]["file"], flow["file"])
        self.assertNotIn("flowTest", result["steps"][2]["review"])

      for stem in ("Paid", "Refund"):
        name = stem + "MpSubscribeTest"
        methods = re.findall(r"@Test\s+public void (\w+)\(\)", (folder / (name + ".java")).read_text())
        self.assertEqual(len(methods), 4)
        xml = "".join(f'<testcase classname="com.shop.notice.{name}" name="{method}"/>' for method in methods)
        (reports / f"TEST-{name}.xml").write_text("<testsuite>" + xml + "</testsuite>")
        check("passed", "unknown" if stem == "Paid" else "passed")
      source = project / "src/main/java/com/shop/notice/PayRefundNotifyService.java"
      later = source.stat().st_mtime + 60
      os.utime(source, (later, later))
      check("passed", "stale")
      shared = source.with_name("MpSubscribeService.java")
      os.utime(shared, (later, later))
      check("stale", "stale")

  def test_dual_callback_isolation_has_independent_evidence(self):
    selection = ["pay-notify", "pay-refund-notify", "miniapp-subscribe"]
    filename = "PaymentEventIsolationTest.java"
    for names in (selection, selection[:2], selection[::-1]):
      for framework in ("junit5", "testng"):
        files = compose(ROOT, names, "test", test_framework=framework)["files"]
        self.assertEqual(sum(row["path"].endswith(filename) for row in files), 1)
    for names in (selection[1:], selection[::2]):
      self.assertFalse(any(row["path"].endswith(filename) for row in compose(ROOT, names, "test")["files"]))
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "shop"
      export_template(compose(ROOT, selection, maven_sdk="4.8.7.B", java_package="com.shop.notice",
                              test_framework="junit5"), project)
      source = project / "src/test/java/com/shop/notice" / filename
      methods = re.findall(r"@Test\s+public void (\w+)\(\)", source.read_text())
      self.assertEqual(len(methods), 4)
      report = project / "target/surefire-reports/TEST-Isolation.xml"
      report.parent.mkdir(parents=True)

      def check(status):
        result = plan(ROOT, project, None, "支付和退款回调后发送小程序订阅消息", {}, review=True, with_snapshot=True)
        paid, refunded, delivery = result["steps"]
        for step in (paid, refunded):
          self.assertEqual(step["review"]["flowTest"]["execution"]["status"], "unknown")
        self.assertNotIn("eventIsolationTest", delivery["review"])
        self.assertEqual(paid["review"]["eventIsolationTest"]["execution"]["status"], status)
        self.assertIn("eventIsolationTest", [item["role"] for item in paid["template"]["mergeChecks"]])
        self.assertIn("支付与退款事件隔离", handoff(result)["markdown"])
        metrics = result["snapshot"]["scenarios"]["pay-notify"]
        self.assertEqual(metrics["gaps"]["eventIsolationTest"], int(status != "passed"))
        self.assertEqual(metrics["evidence"]["eventIsolationMethodsPassed"], 4 if status == "passed" else 0)

      check("unknown")
      rows = "".join(f'<testcase classname="com.shop.notice.PaymentEventIsolationTest" name="{name}"/>' for name in methods)
      report.write_text("<testsuite>" + rows + "</testsuite>")
      check("passed")
      later = report.stat().st_mtime + 60
      os.utime(project / "src/main/java/com/shop/notice/MiniappSubscribeService.java", (later, later))
      check("passed")
      os.utime(project / "src/main/java/com/shop/notice/PayRefundNotifyService.java", (later, later))
      check("stale")
      source.write_text(source.read_text() + "// changed")
      check("unknown")

  def test_resume_new_callback_delivery(self):
    for prefix, event, callback in (("处理支付回调后", "paid", "pay-notify"),
                                    ("接收微信支付 V3 退款成功通知后，", "refunded", "pay-refund-notify")):
      for request, choices in (("发送订阅消息", {"miniapp-subscribe", "mp-subscribe"}),
                               ("推送公众号消息", {"mp-template", "mp-subscribe"}),
                               ("给买家发通知", {"miniapp-subscribe", "mp-subscribe", "mp-template"}),
                               ("发企微通知", {"cp-message", "cp-robot"}),
                               ("发送消息", {"miniapp-subscribe", "mp-subscribe", "mp-template", "cp-message", "cp-robot"})):
        phrase = prefix + request
        with self.subTest(phrase=phrase):
          question = plan(ROOT, None, None, phrase, {})
          self.assertEqual(question["id"], "delivery")
          self.assertEqual(question["answers"], dict(recipient="payment-event", event=event))
          self.assertEqual(set(question["choices"]), choices)
          self.assertNotIn("steps", question)
          for choice in choices:
            result = plan(ROOT, None, None, phrase, {"delivery": choice})
            answers = dict(question["answers"], delivery=choice)
            self.assertEqual(result, plan(ROOT, None, None, "messaging", answers))
            self.assertEqual([step["scenario"] for step in result["steps"]], [callback, choice])
            self.assertEqual(result["steps"][0]["template"]["scenarios"], [callback, choice])
            self.assertIn("ABNORMAL" if event == "refunded" else "首次入账", handoff(result)["markdown"])
    for wrong in (dict(delivery="mp-template"), dict(delivery="cp-robot"), dict(recipient="existing-event"),
                  dict(event="paid", delivery="mp-subscribe")):
      with self.assertRaisesRegex(ValueError, "冲突"):
        plan(ROOT, None, None, "退款回调后发送订阅消息", wrong)
    for prefix in ("服务商支付回调后", "前端支付回调后", "微信支付 V2 回调后"):
      question = plan(ROOT, None, None, prefix + "发送订阅消息", {})
      self.assertNotEqual(question.get("id"), "delivery")
      self.assertNotIn("steps", question)

  def test_resume_existing_event_delivery(self):
    for event, source in (("支付", "paid"), ("退款", "refunded")):
      initial = dict(recipient="existing-event", source=source)
      for request, choices in (("订阅消息", {"miniapp-subscribe", "mp-subscribe"}),
                               ("公众号消息", {"mp-template", "mp-subscribe"}),
                               ("企业微信通知", {"cp-message", "cp-robot"})):
        phrase = f"已有{event}回调，只发{request}"
        with self.subTest(phrase=phrase):
          question = plan(ROOT, None, None, phrase, {})
          self.assertEqual((question["status"], question["id"]), ("question", "delivery"))
          self.assertEqual(question["answers"], initial)
          self.assertEqual(set(question["choices"]), choices)
          for choice in choices:
            result = plan(ROOT, None, None, phrase, {"delivery": choice})
            answers = dict(initial, delivery=choice)
            self.assertEqual(result, plan(ROOT, None, None, phrase, answers))
            self.assertEqual(result, plan(ROOT, None, None, question["topic"], answers))
            self.assertEqual([step["scenario"] for step in result["steps"]], [choice])
            checklist = handoff(result)["markdown"]
            self.assertIn("首次入账" if source == "paid" else "ABNORMAL", checklist)
            if choice == "cp-robot":
              self.assertIn("Webhook", checklist)
              self.assertIn("脱敏", checklist)
    for request in ("发企业微信群机器人消息", "向企微群机器人发通知"):
      result = plan(ROOT, None, None, "已有退款回调，只" + request, {})
      self.assertEqual(result, plan(ROOT, None, None, "已有退款回调，只发企业微信通知", {"delivery": "cp-robot"}))
    customer = plan(ROOT, None, None, "已有支付回调，只给买家发通知", {})
    self.assertEqual(set(customer["choices"]), {"miniapp-subscribe", "mp-subscribe", "mp-template"})
    phrase = "已有退款回调，只发订阅消息"
    for wrong in (dict(delivery="cp-message"), dict(delivery="mp-template"), dict(source="paid"),
                  dict(recipient="payment-event"), dict(event="paid")):
      with self.assertRaisesRegex(ValueError, "冲突"):
        plan(ROOT, None, None, phrase, wrong)

  def test_callback_to_authorized_group(self):
    for prefix, callback, event in (("支付", "pay-notify", "paid"), ("退款", "pay-refund-notify", "refunded")):
      phrase = prefix + "回调后发企业微信通知"
      question = plan(ROOT, None, None, phrase, {})
      self.assertEqual(question["answers"], dict(recipient="payment-event", event=event))
      result = plan(ROOT, None, None, phrase, {"delivery": "cp-robot"})
      for request in ("发送企业微信群机器人消息", "向企微群机器人发通知"):
        self.assertEqual(result, plan(ROOT, None, None, "处理" + prefix + "回调后" + request, {}))
      self.assertEqual([step["scenario"] for step in result["steps"]], [callback, "cp-robot"])
      checklist = handoff(result)["markdown"]
      self.assertIn("脱敏", checklist)
      self.assertIn("Webhook", checklist)
      self.assertNotIn("单个成员 UserID", checklist)
      for request in ("给买家发通知", "给付款人发企业微信通知"):
        with self.assertRaisesRegex(ValueError, "冲突"):
          plan(ROOT, None, None, prefix + "回调后" + request, {"delivery": "cp-robot"})

  def test_existing_event_guide_keeps_the_source_separate_from_new_callbacks(self):
    answers = dict(recipient="existing-event")
    self.assertEqual(guide(ROOT, "messaging", answers)["id"], "source")
    answers["source"] = "refunded"
    self.assertEqual(guide(ROOT, "messaging", answers)["id"], "delivery")
    answers["delivery"] = "mp-template"
    self.assertEqual(guide(ROOT, "messaging", answers)["scenarios"], ["mp-template"])
    with self.assertRaisesRegex(ValueError, "不属于"):
      guide(ROOT, "messaging", dict(answers, event="paid"))
    with self.assertRaisesRegex(ValueError, "冲突"):
      plan(ROOT, None, None, "已有支付回调，只发公众号模板消息", answers)
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      docs = root / "docs/ai"
      docs.mkdir(parents=True)
      (docs / "capabilities.json").write_text(json.dumps({"capabilities": []}))
      with self.assertRaisesRegex(ValueError, "所选版本缺少"):
        plan(root, None, None, "messaging", answers)

  def test_explicit_callback_then_customer_message(self):
    for event, callback, prefix in (("paid", "pay-notify", "处理支付回调后"),
                                    ("refunded", "pay-refund-notify", "接收微信支付 V3 退款成功通知后，给用户")):
      for delivery, label in (("miniapp-subscribe", "小程序订阅消息"), ("mp-subscribe", "公众号订阅通知"),
                              ("mp-template", "公众号模板消息")):
        with self.subTest(event=event, delivery=delivery):
          expected = [callback, delivery]
          phrase = prefix + "发送" + label
          answers = dict(recipient="payment-event", event=event, delivery=delivery)
          result = plan(ROOT, None, None, phrase, {})
          self.assertEqual(result, plan(ROOT, None, None, "messaging", answers))
          self.assertEqual([s["scenario"] for s in result["steps"]], expected)
          self.assertEqual([d["module"] for d in result["dependencies"]], ["pay", delivery.split("-")[0]])
          for step in result["steps"]:
            self.assertEqual(step["template"]["scenarios"], expected)
          checklist = handoff(result)["markdown"]
          self.assertIn("不在回调内同步推送", checklist)
          self.assertIn("不能跨应用复用", checklist)
          self.assertIn("ABNORMAL" if event == "refunded" else "首次入账", checklist)
          files = compose(ROOT, expected, maven_sdk="4.8.7.B")
          self.assertEqual(len(files["starters"]), 2)
          self.assertEqual(sum(row["role"] == "controller" for row in files["files"]), 2)
    with self.assertRaisesRegex(ValueError, "冲突"):
      plan(ROOT, None, None, "处理支付回调后发送小程序订阅消息", answers)
    for phrase in ("服务商支付回调后发送小程序订阅消息", "微信支付 V2 回调后发送公众号模板消息",
                   "前端支付回调后发送公众号模板消息", "退款回调后发送订阅通知"):
      self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}), phrase)

  def test_callback_to_enterprise_member(self):
    for phrase, callback, event in (("处理支付回调后发送企业微信应用消息", "pay-notify", "paid"),
                                    ("支付回调后给员工发通知", "pay-notify", "paid"),
                                    ("接收微信支付 V3 退款成功通知后，给财务发送企微应用消息", "pay-refund-notify", "refunded")):
      answers = dict(recipient="payment-event", event=event, delivery="cp-message")
      result = plan(ROOT, None, None, phrase, {})
      self.assertEqual(result, plan(ROOT, None, None, "messaging", answers))
      pair = [callback, "cp-message"]
      self.assertEqual([step["scenario"] for step in result["steps"]], pair)
      self.assertEqual(result["steps"][0]["template"]["scenarios"], pair)
      self.assertIn("单个成员 UserID", handoff(result)["markdown"])
    for phrase in ("支付成功后发送企业微信应用消息", "退款成功后推送企微应用消息"):
      step, = plan(ROOT, None, None, phrase, {})["steps"]
      self.assertEqual(step["scenario"], "cp-message")
    for phrase in ("支付成功后发送企业微信通知", "收到退款回调后发企微消息"):
      result = plan(ROOT, None, None, phrase, {})
      self.assertEqual(set(result["choices"]), {"cp-message", "cp-robot"})
    for phrase in ("前端支付回调后发送企业微信应用消息", "服务商支付回调后发送企微应用消息",
                   "微信支付 V2 回调后发送企微应用消息"):
      self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))

  def test_custom_package_changes_only_template_java(self):
    for selection in (list(SINGLE_ACCOUNT_TEMPLATES), ["multi-tenant", "miniapp-phone"]):
      original = compose(ROOT, selection, maven_sdk="4.8.7.B")
      moved = compose(ROOT, selection, maven_sdk="4.8.7.B", java_package="com.shop.wechat")
      self.assertEqual(len(original["files"]), len(moved["files"]))
      for old, new in zip(original["files"], moved["files"]):
        if not old["path"].endswith(".java"):
          self.assertEqual(old, new)
          continue
        self.assertNotIn("example.wxjava", new["content"])
        if old["path"].endswith("WxJavaStarterTest.java"):
          self.assertEqual(old["path"], new["path"])
          self.assertIn('@ComponentScan("com.shop.wechat")', new["content"])
        else:
          self.assertIn("/java/com/shop/wechat/", new["path"])
          self.assertTrue(new["content"].startswith("package com.shop.wechat;"))
    for package in ("", "a.", ".a", "com..shop", "com/other", "../app", "org.3x", "java.lang", "com.null",
                    "a._", "a.class", "example.starter", "com.shop;", "com.shop\n", "a" * 201):
      with self.subTest(package=package), self.assertRaisesRegex(ValueError, "Java 包名"):
        compose(ROOT, ["miniapp-login"], java_package=package)
    with self.assertRaisesRegex(ValueError, "Java 包名"):
      compose(ROOT, ["miniapp-login"], "config", java_package="com.shop")

  def test_checkout_flow_requires_all_three_current_services(self):
    for identity, login_stem, test_class, phrase in (
        ("miniapp-login", "MiniappLogin", "MiniappCheckoutTest", "小程序登录后下单支付"),
        ("mp-oauth", "MpOauth", "MpCheckoutTest", "公众号网页授权后下单支付")):
      with self.subTest(identity=identity):
        self.check_checkout_report(identity, login_stem, test_class, phrase)

  def test_bound_checkout_report_tracks_both_payment_services(self):
    self.check_checkout_report("pay-jsapi", None, "BoundCheckoutTest", "已有公众号 OpenID，只接 JSAPI 下单和支付通知")

  def check_checkout_report(self, identity, login_stem, test_class, phrase):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "shop"
      scenarios = ([identity] if login_stem else []) + ["pay-jsapi", "pay-notify"]
      for missing in scenarios:
        partial = compose(ROOT, [item for item in scenarios if item != missing])
        self.assertFalse(any(row["path"].endswith(test_class + ".java") for row in partial["files"]))
      export_template(compose(ROOT, scenarios, maven_sdk="4.8.7.B"), project)
      test = project / f"src/test/java/example/wxjava/{test_class}.java"
      self.assertEqual(list(test.parent.glob("*CheckoutTest.java")), [test])
      methods = re.findall(r"@Test\s+public void (\w+)\(\)", test.read_text())
      self.assertEqual(len(methods), 4)
      xml = project / "target/surefire-reports/TEST-Checkout.xml"
      xml.parent.mkdir(parents=True)
      rows = "".join(f'<testcase classname="example.wxjava.{test_class}" name="{name}"/>'
                     for name in methods)
      xml.write_text("<testsuite>" + rows + "</testsuite>")

      def review():
        answers = dict(merchant="direct", refund="no", sharing="no")
        return plan(ROOT, project, None, phrase, answers, review=True, with_snapshot=True)

      result = review()
      self.assertIn("JSAPI 下单及通知入账", handoff(result)["markdown"])
      self.assertEqual(result["snapshot"]["scenarios"][identity]["evidence"]["checkoutMethodsPassed"], 4)
      if not login_stem:
        self.assertIn("已有 OpenID 的 JSAPI 下单及通知入账", handoff(result)["markdown"])
      for stem in ([login_stem] if login_stem else []) + ["PayJsapi", "PayNotify"]:
        service = project / f"src/main/java/example/wxjava/{stem}Service.java"
        before = service.stat().st_mtime_ns
        later = xml.stat().st_mtime_ns + 1000000000
        os.utime(service, ns=(later, later))
        stale = review()
        self.assertEqual(stale["steps"][0]["review"]["checkoutTest"]["execution"]["status"], "stale")
        self.assertEqual(stale["snapshot"]["scenarios"][identity]["gaps"]["checkoutTest"], 1)
        os.utime(service, ns=(before, before))

  def test_tenant_flow_tracks_the_selected_phone_sources(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "shop"
      pair = ["multi-tenant", "miniapp-phone"]
      export_template(compose(ROOT, pair, maven_sdk="4.8.7.B"), project)
      test = project / "src/test/java/example/wxjava/MultiTenantLoginPhoneTest.java"
      methods = re.findall(r"@Test\s+public void (\w+)\(\)", test.read_text())
      self.assertEqual(len(methods), 4)
      xml = project / "target/surefire-reports/TEST-Flow.xml"
      xml.parent.mkdir(parents=True)
      rows = "".join(f'<testcase classname="example.wxjava.MultiTenantLoginPhoneTest" name="{name}"/>'
                     for name in methods)
      xml.write_text("<testsuite>" + rows + "</testsuite>")

      def review():
        result = plan(ROOT, project, None, "多个小程序登录并绑定手机号", {}, review=True)
        login, phone = result["steps"]
        self.assertEqual(login["template"]["scenarios"], pair)
        self.assertNotIn("flowTest", phone["review"])
        self.assertIn("多租户登录到手机号绑定", handoff(result)["markdown"])
        return login["review"]["flowTest"]["execution"]["status"]

      self.assertEqual(review(), "passed")
      service = project / "src/main/java/example/wxjava/MultiTenantPhoneService.java"
      later = xml.stat().st_mtime_ns + 1000000000
      os.utime(service, ns=(later, later))
      self.assertEqual(review(), "stale")

  def test_relocated_flow_only_accepts_current_package_reports(self):
    with tempfile.TemporaryDirectory() as tmp:
      app = Path(tmp) / "test"
      pair = ["pay-notify", "miniapp-subscribe"]
      package = "com.test.wechat"
      export_template(compose(ROOT, pair, maven_sdk="4.8.7.B", java_package=package), app)
      folder = app / "target/surefire-reports"
      folder.mkdir(parents=True)
      xml = folder / "TEST-TestSuite.xml"
      test = app / "src/test/java/com/test/wechat/PaidMiniappMessageTest.java"
      methods = re.findall(r"@Test\s+public void (\w+)\(\)", test.read_text())

      def review():
        result = plan(ROOT, Path(tmp), None, "处理支付回调后发送小程序订阅消息", {}, build="test/pom.xml", review=True)
        for step in result["steps"]:
          self.assertTrue(step["review"]["calls"])
        return result["steps"][0]["review"]["flowTest"]

      rows = "".join(f'<testcase classname="example.wxjava.PaidMiniappMessageTest" name="{name}"/>'
                     for name in methods)
      xml.write_text("<testsuite>" + rows + "</testsuite>")
      self.assertEqual(review()["execution"]["status"], "unknown")
      xml.write_text("<testsuite>" + rows.replace("example.wxjava", package) + "</testsuite>")
      self.assertEqual(review()["execution"]["status"], "passed")
      duplicate = app / "src/test/java/example/wxjava" / test.name
      duplicate.parent.mkdir(parents=True)
      duplicate.write_text(test.read_text().replace(package, "example.wxjava"))
      flow = review()
      self.assertEqual((flow["fixture"], flow["execution"]["status"]), ("ambiguous", "unknown"))

  def test_flow_review_requires_every_method_in_one_fresh_report(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "shop"
      pair = ["pay-refund-notify", "miniapp-subscribe"]
      export_template(compose(ROOT, pair, maven_sdk="4.8.7.B"), project)
      test = project / "src/test/java/example/wxjava/RefundMiniappMessageTest.java"
      code = test.read_text()
      methods = re.findall(r"@Test\s+public void (\w+)\(\)", code)
      self.assertEqual(len(methods), 4)
      folder = project / "target/surefire-reports"
      folder.mkdir(parents=True)
      xml = folder / "TEST-Flow.xml"

      def write(names, detail=""):
        rows = [f'<testcase classname="example.wxjava.RefundMiniappMessageTest" name="{name}">'
                + (detail if index == 0 else "") + '</testcase>' for index, name in enumerate(names)]
        xml.write_text("<testsuite>" + "".join(rows) + "</testsuite>")

      def check(status, passed, fixture="matched", **options):
        result = plan(ROOT, Path(tmp), None, "处理退款回调后发送小程序订阅消息", {},
                      build="shop/pom.xml", review=True, with_snapshot=True, **options)
        callback, delivery = result["steps"]
        self.assertNotIn("flowTest", delivery["review"])
        flow = callback["review"]["flowTest"]
        self.assertEqual((flow["execution"]["status"], flow["passedMethods"], flow["fixture"]),
                         (status, passed, fixture))
        self.assertIn(f"可确认通过 {passed}/4", handoff(result)["markdown"])
        metrics = result["snapshot"]["scenarios"][pair[0]]
        self.assertEqual(metrics["gaps"]["flowTest"], int(status != "passed"))
        self.assertEqual(metrics["evidence"]["flowMethodsPassed"], passed)
        return result

      check("unknown", 0)
      write(methods)
      full = check("passed", 4)
      check("stale", 0, reports_after_ms=xml.stat().st_mtime_ns // 1000000)
      write([methods[0]] * 4)
      partial = check("partial", 1, baseline=full["snapshot"])
      self.assertIn("flowTest", [row["metric"] for row in partial["incremental"]["regressions"]])
      write(methods, "<skipped/>")
      check("partial", 3)
      write(methods, "<failure/>")
      check("failed", 3)
      write(methods)
      service = project / "src/main/java/example/wxjava/MiniappSubscribeService.java"
      later = xml.stat().st_mtime_ns + 1000000000
      os.utime(service, ns=(later, later))
      check("stale", 0)
      os.utime(xml, ns=(later, later))
      check("passed", 4)
      test.write_text(code.replace("assertEquals", "assertNotEquals"))
      check("unknown", 0, "modified")
      test.unlink()
      check("unknown", 0, "missing")

  def test_message_flows_follow_selected_callbacks(self):
    for callback, name in (("pay-notify", "PaidMiniappMessageTest.java"),
                           ("pay-refund-notify", "RefundMiniappMessageTest.java")):
      with self.subTest(callback=callback):
        self.check_message_flow(callback, name, "miniapp-subscribe")
        self.check_message_flow(callback, name.replace("Miniapp", "Cp"), "cp-message")
        self.check_message_flow(callback, name.replace("MiniappMessage", "CpRobot"), "cp-robot")
        self.check_message_flow(callback, name.replace("MiniappMessage", "MpTemplate"), "mp-template")
        self.check_message_flow(callback, name.replace("MiniappMessage", "MpSubscribe"), "mp-subscribe")

  def test_official_account_delivery_reports_are_not_interchangeable(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "shop"
      export_template(compose(ROOT, ["pay-notify", "mp-template", "mp-subscribe"], maven_sdk="4.8.7.B"), project)
      test = project / "src/test/java/example/wxjava/PaidMpTemplateTest.java"
      methods = re.findall(r"@Test\s+public void (\w+)\(\)", test.read_text())
      xml = project / "target/surefire-reports/TEST-Flow.xml"
      xml.parent.mkdir(parents=True)
      rows = "".join(f'<testcase classname="example.wxjava.PaidMpTemplateTest" name="{name}"/>'
                     for name in methods)
      xml.write_text("<testsuite>" + rows + "</testsuite>")
      for label, stem, expected in (("模板消息", "Template", "passed"), ("订阅通知", "Subscribe", "unknown")):
        result = plan(ROOT, project, None, "处理支付回调后发送公众号" + label, {}, review=True)
        flow = result["steps"][0]["review"]["flowTest"]
        self.assertTrue(flow["file"].endswith(f"PaidMp{stem}Test.java"))
        self.assertEqual(flow["fixture"], "matched")
        self.assertEqual(flow["execution"]["status"], expected)

  def check_message_flow(self, callback, name, delivery):
    pair = [callback, delivery]

    def flow_files(selection, part="all", **options):
      return [row for row in compose(ROOT, selection, part, **options)["files"] if row["path"].endswith(name)]

    for selection in (pair, pair[::-1], ["pay-order-query", *pair],
                      ["pay-notify", "pay-refund-notify", pair[1]]):
      test, = flow_files(selection)
      self.assertEqual(test["path"], "src/test/java/example/wxjava/" + name)
      self.assertEqual(test["role"], "test")
      self.assertEqual(test["content"], (ROOT / "docs/ai/templates/flows" / name).read_text())
      junit, = flow_files(selection, "test", test_framework="junit5")
      self.assertIn("org.junit.jupiter.api.Test", junit["content"])
      self.assertEqual(junit["content"].count("@Test"), 4)
      self.assertNotIn("org.testng", junit["content"])
    for part in ("controller", "service", "config"):
      self.assertFalse(flow_files(pair, part))
    other = "mp-template" if delivery == "mp-subscribe" else "mp-subscribe"
    for selection in ([pair[0]], [pair[1]], ["pay-order-query", pair[1]], [pair[0], other]):
      self.assertFalse(flow_files(selection))
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      folder = root / "docs/ai/templates"
      folder.mkdir(parents=True)
      for scenario in pair:
        (folder / scenario).symlink_to(ROOT / "docs/ai/templates" / scenario, target_is_directory=True)
      older = compose(root, pair, "test")
      self.assertEqual(len(older["files"]), 2)

  def test_customer_message_flow_requires_both_guides(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      docs = root / "docs/ai"
      docs.mkdir(parents=True)
      catalog = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      rows = [row for row in catalog["capabilities"] if row["id"] != "cp-message"]
      (docs / "capabilities.json").write_text(json.dumps({"capabilities": rows}))
      for phrase in ("支付成功后发送企业微信应用消息", "退款回调后发送企微应用消息"):
        with self.assertRaisesRegex(ValueError, "缺少"):
          plan(root, None, None, phrase, {})
      for missing in ("pay-refund-notify", "mp-template"):
        rows = [row for row in catalog["capabilities"] if row["id"] != missing]
        (docs / "capabilities.json").write_text(json.dumps({"capabilities": rows}))
        single = "已有退款回调，只发送公众号模板消息" if missing == "mp-template" else "退款回调后不要发公众号模板消息"
        for topic, answers in (("退款回调后发送公众号模板消息", {}), (single, {}),
                               ("messaging", dict(recipient="payment-event", event="refunded", delivery="mp-template"))):
          with self.assertRaisesRegex(ValueError, "所选版本缺少"):
            plan(root, None, None, topic, answers)

  def test_subscription_messages_select_the_right_product(self):
    for phrase in ("公众号订阅消息", "微信公众号发送订阅通知", "给公众号用户推送订阅消息", "WxMpSubscribeMessage"):
      with self.subTest(phrase=phrase):
        step, = plan(ROOT, None, None, phrase, {})["steps"]
        self.assertEqual(step["scenario"], "mp-subscribe")
        self.assertIn("getSubscribeMsgService().send(", step["examples"][0])
        self.assertNotIn("WxMaService", step["examples"][0])
    for phrase in ("发订阅消息", "退款完成后给用户发订阅通知", "小程序订阅消息和公众号订阅消息"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual(set(result["choices"]), {"miniapp-subscribe", "mp-subscribe"})
        self.assertNotIn("steps", result)
    result = plan(ROOT, None, None, "处理支付回调后发送订阅消息", {})
    self.assertEqual(result["answers"], {"recipient": "payment-event", "event": "paid"})
    self.assertEqual(set(result["choices"]), {"miniapp-subscribe", "mp-subscribe"})
    for phrase, expected in (("小程序支付成功后给公众号用户发送订阅消息", "mp-subscribe"),
                             ("公众号支付成功后给小程序用户发送订阅通知", "miniapp-subscribe")):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], expected)
    for phrase in ("公众号一次性订阅消息", "公众号 sendOnce"):
      result = plan(ROOT, None, None, phrase, {})
      self.assertIn("sendOnce", result["question"])
      self.assertNotIn("steps", result)
    selected = guide(ROOT, "messaging", {"recipient": "follower", "direction": "subscribe"})
    self.assertEqual(selected["scenarios"], ["mp-subscribe"])

  def test_missing_mp_subscription_guide_does_not_select_miniapp(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      docs = root / "docs/ai"
      docs.mkdir(parents=True)
      data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      data["capabilities"] = [row for row in data["capabilities"] if row["id"] != "mp-subscribe"]
      next(row for row in data["capabilities"] if row["id"] == "miniapp-subscribe")["aliases"].append("订阅消息")
      (docs / "capabilities.json").write_text(json.dumps(data))
      with self.assertRaisesRegex(ValueError, "所选版本缺少公众号订阅"):
        plan(root, None, None, "公众号发订阅消息", {})

  def test_missing_payment_notification_guide_cannot_fall_back_to_order(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      docs = root / "docs/ai"
      docs.mkdir(parents=True)
      data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      data["capabilities"] = [row for row in data["capabilities"] if row["id"] != "pay-notify"]
      (docs / "capabilities.json").write_text(json.dumps(data))
      with self.assertRaisesRegex(ValueError, "所选版本缺少支付通知"):
        plan(root, None, None, "小程序支付回调", {})

  def test_payment_plans_respect_explicit_refund_and_sharing_exclusions(self):
    for phrase, expected in (
        ("已有扫码支付，只接查单和通知，不需要退款", "已有扫码支付，只接查单和通知"),
        ("Native 下单、查单和回调，不涉及分账", "Native 下单、查单和回调"),
        ("只接支付通知，不做退款", "pay-notify"),
        ("不需要退款通知，只接支付通知", "pay-notify"),
        ("只接支付回调，不用退款和分账", "pay-notify"),
        ("不用退款，只查支付状态", "pay-order-query"),
        ("不申请退款，只查询退款状态", "pay-refund-query")):
      with self.subTest(phrase=phrase):
        self.assertEqual(plan(ROOT, None, None, phrase, {}), plan(ROOT, None, None, expected, {}))
    for phrase in ("不需要退款", "已有扫码支付，只接查单和通知，需要退款",
                   "已有扫码支付，只接查单和通知，需要分账", "只接支付通知，退款通知还需要吗"):
      self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))

  def test_refund_operations_do_not_submit_a_new_refund(self):
    for scenario, method, phrases in (
        ("pay-refund-notify", "parseRefundNotifyV3Result",
         ("微信退款回调", "微信支付退款通知", "退款结果通知", "微信支付 V3 退款成功回调", "部分退款结果回调",
          "收到微信退款的回调", "退款异步回调", "微信支付退款的结果通知", "退款申请回调", "我们已经提交退款，接收异步通知",
          "申请退款的结果回调", "不需要申请退款，只接收退款完成通知")),
        ("pay-refund-query", "refundQueryV3",
         ("微信退款查询", "查询微信支付退款状态", "查退款进度", "微信支付 V3 查询单笔退款", "部分退款查询", "微信支付退款状态",
          "微信支付退款单查询", "微信退款单号查单", "微信支付退款结果怎么查", "微信退款到账了吗", "查询微信支付V3部分退款",
          "不要发起退款，只要查单", "已申请退款，想查下进度", "只查已申请退款的状态，不要发起退款", "查询微信支付 V3 已发起退款"))):
      for phrase in phrases:
        with self.subTest(phrase=phrase):
          result = plan(ROOT, None, None, phrase, {})
          self.assertEqual(result["topic"], scenario)
          step, = result["steps"]
          self.assertIn("." + method + "(", step["examples"][0])
          self.assertNotIn(".refundV3(", step["examples"][0])
          self.assertEqual(step["template"]["path"], "templates/" + scenario)
    for phrase in ("发起部分退款", "申请微信支付退款", "微信支付 V3 申请退款", "提交退款", "pay-refund"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], "pay-refund")
    self.assertEqual(plan(ROOT, None, None, "申请退款或接收退款通知", {})["id"], "topic")
    combined = plan(ROOT, None, None, "退款查询与退款结果回调", {})
    self.assertEqual([step["scenario"] for step in combined["steps"]], ["pay-refund-query", "pay-refund-notify"])
    for step in combined["steps"]:
      self.assertNotIn(".refundV3(", step["examples"][0])
    for phrase in ("已申请退款", "禁止重新提交微信支付退款", "不要发起退款", "无需再次申请部分退款"):
      self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))

  def test_prior_refund_is_context_not_a_new_submission(self):
    query, notice = "pay-refund-query", "pay-refund-notify"
    for expected, phrases in (
        ([query], ("退款申请已完成，只查进度", "退款申请超时了，怎么查询结果", "申请退款超时，按原退款单号查询",
                   "已提交部分退款，查询到账情况", "已接入申请退款，只需要退款查询", "退款申请超时了，怎么查？",
                   "已经申请退款，只需要查询", "申请退款一直超时，怎么查进度", "之前申请退款了，只查进度",
                   "申请退款失败后查询结果")),
        ([notice], ("已有退款申请，只接回调", "已接入申请退款，只需要退款通知", "不要发起退款，只接回调",
                    "退款申请已完成，只接退款通知", "申请退款超时，只接收退款通知")),
        ([query, notice], ("申请退款已实现，现在只接查询和回调", "已发起退款，查询结果并接收回调",
                           "不需要申请退款，只查退款和接收退款通知", "退款申请超时，查询进度和退款回调",
                           "我已申请退款，只要查状态和回调", "退款申请超时，如何接入查询和回调"))):
      for phrase in phrases:
        with self.subTest(phrase=phrase):
          result = plan(ROOT, None, None, phrase, {})
          self.assertEqual([step["scenario"] for step in result["steps"]], expected)
          for step in result["steps"]:
            self.assertNotIn(".refundV3(", step["examples"][0])
    for phrase in ("退款申请超时", "退款申请超时，怎么办", "申请退款已接入", "不需要退款申请", "已有退款申请"):
      unresolved = plan(ROOT, None, None, phrase, {})
      self.assertNotIn("steps", unresolved)
      self.assertEqual(list(unresolved["choices"]), [query, notice])
    for phrase in ("服务商退款申请超时，只查进度", "V2 已提交退款，查询结果并接收回调"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")
    for phrase in ("申请退款超时，按商户订单号查询退款", "已申请退款，按交易号查询结果", "已发起退款，用 refund_id 查询"):
      wrong = plan(ROOT, None, None, phrase, {})
      self.assertIn("out_refund_no", wrong["question"])
      self.assertNotIn("steps", wrong)

  def test_refund_lookups_use_the_refund_record_not_the_payment_channel(self):
    for phrase in ("小程序支付退款查询", "查询小程序支付退款", "查一下公众号支付的退款进度",
                   "APP 支付退款状态查询", "微信支付 JSAPI 订单的退款查询", "小程序支付查退款",
                   "查询微信支付订单的退款状态", "小程序支付订单退款查询", "按 out_refund_no 查询",
                   "小程序支付按商户退款单号查询", "小程序支付按 out_refund_no 查单"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual(result["topic"], "pay-refund-query")
        step, = result["steps"]
        self.assertIn("refundQueryV3", step["examples"][0])
    for phrase in ("按商户订单号查询退款", "通过微信支付订单号查退款状态", "只有 out_trade_no，如何查退款",
                   "用 transaction_id 查退款进度", "按 refund_id 查询退款", "小程序支付按商户订单号查询退款",
                   "小程序支付通过交易号查退款"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase + " private-text", {})
        self.assertEqual(list(result["choices"]), ["pay-refund-query"])
        self.assertIn("out_refund_no", result["question"])
        self.assertNotIn("private-text", json.dumps(result))
        self.assertNotIn("steps", result)
    for phrase in ("服务商小程序支付退款查询", "全球支付退款进度", "V2 按商户订单号查询退款"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")
    for phrase, first in (("JSAPI 下单和退款查询", "pay-jsapi"), ("小程序支付和退款查询", "pay-jsapi"),
                          ("查询支付状态和退款状态", "pay-order-query"), ("支付回调和退款查询", "pay-notify")):
      self.assertEqual(set(plan(ROOT, None, None, phrase, {})["choices"]), {first, "pay-refund-query"})

  def test_unqualified_or_other_product_refunds_need_confirmation(self):
    for phrase in ("微信退款", "微信支付 V3 退款", "部分退款", "微信支付退款一直没收到"):
      result = plan(ROOT, None, None, phrase, {})
      self.assertEqual(result["id"], "topic")
      self.assertEqual(set(result["choices"]), {"pay-refund", "pay-refund-query", "pay-refund-notify"})
      self.assertNotIn("steps", result)
    for phrase in ("服务商退款回调", "微信支付 V2 退款通知", "子商户查询退款", "境外交易退款查询", "跨境支付退款回调"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")
    global_pay = plan(ROOT, None, None, "境外交易退款查询", {"merchant": "global"})
    self.assertEqual(global_pay["status"], "review")
    self.assertFalse(global_pay["scenarios"])
    self.assertIn("GlobalRefundService", global_pay["notes"][0])
    for phrase, expected in (("微信小店退款回调", "pay-refund-notify"), ("小店售后退款单查询", "pay-refund-query")):
      result = plan(ROOT, None, None, phrase, {})
      self.assertEqual(result["id"], "topic")
      self.assertEqual(set(result["choices"]), {"store-after-sale", expected})
      self.assertNotIn("steps", result)
    for phrase in ("微信小店售后查询", "小店售后单查询", "小店售后状态刷新"):
      step, = plan(ROOT, None, None, phrase, {})["steps"]
      self.assertEqual(step["template"]["path"], "templates/store-after-sale")
    for phrase in ("微信小店售后审核", "微信小店售后通知", "微信小店售后退货入库", "微信小店售后列表"):
      with self.subTest(phrase=phrase), self.assertRaises(ValueError):
        plan(ROOT, None, None, phrase, {})

  def test_mp_incoming_text_preserves_reply_mode(self):
    from wxjava import search
    for phrase in ("公众号接收文本消息并自动回复", "微信公众号收到用户消息后自动回复",
                   "公众号粉丝发来文本消息时自动回复", "公众号接收消息并被动回复",
                   "公众号关键词自动回复", "公众号接收用户发来的消息，回复文本",
                   "公众号接收文本消息", "公众号消息自动回复"):
      with self.subTest(phrase=phrase):
        self.assertEqual(plan(ROOT, None, None, phrase, {}), plan(ROOT, None, None, "mp-message", {}))
    for phrase in ("公众号安全模式接收文本消息并自动回复", "公众号接收文本并回复，采用兼容模式",
                   "Java 8 Maven 公众号安全模式接收文本消息并自动回复",
                   "Spring Boot 3.2 项目接入微信公众号接收文本消息，使用安全模式",
                   "微信公众号收到粉丝消息后自动回复，需要 msg_signature", "公众号接收文本消息，不能用明文"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertTrue(result["steps"][0]["template"]["mpEncrypted"])
        self.assertFalse(result["steps"][0]["examples"])
    question = plan(ROOT, None, None, "公众号收到消息后回复，明文还是安全模式", {})
    self.assertEqual(set(question["choices"]), {"reply", "encrypted-reply"})
    for phrase in ("公众号主动给粉丝发送文本消息", "公众号接收图片消息并自动回复",
                   "公众号不接收文本消息", "小程序收到消息后自动回复", "公众号发送模板消息"):
      self.assertNotIn("mp-message", [item["id"] for item in search(phrase).get("matches", [])])

  def test_mp_callback_mode_survives_search_and_clarification(self):
    from wxjava import search
    for phrase, secure in (("公众号安全模式回调", True), ("公众号消息回调需要 msg_signature", True),
                           ("公众号自动回复，不能用明文", True), ("公众号回调不加密", False),
                           ("公众号回调不能不加密", True), ("公众号不要明文回调", True),
                           ("公众号明文回调，不用加密", False)):
      with self.subTest(phrase=phrase):
        intent = search(phrase)
        routed = plan(ROOT, None, None, intent["topic"], intent["answers"])
        self.assertEqual(routed, plan(ROOT, None, None, phrase, {}))
        self.assertEqual(routed["steps"][0]["template"].get("mpEncrypted", False), secure)
    for phrase in ("公众号回调，明文还是安全模式", "公众号明文或加密模式自动回复", "公众号回调不用兼容模式",
                   "公众号回调是否需要加密", "公众号回调要不要加密", "公众号回调需不需要加密"):
      question = plan(ROOT, None, None, phrase, {})
      self.assertEqual(set(question["choices"]), {"reply", "encrypted-reply"})
      for direction in question["choices"]:
        answers = {**question["answers"], question["id"]: direction}
        step, = plan(ROOT, None, None, phrase, answers)["steps"]
        self.assertEqual(step["template"].get("mpEncrypted", False), direction == "encrypted-reply")
      with self.assertRaisesRegex(ValueError, "冲突"):
        plan(ROOT, None, None, phrase, {"direction": "push"})

  def test_mp_callback_mode_checks_selected_project_configuration(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      for module in ("app", "other"):
        (root / module).mkdir()
        (root / module / "build.gradle").touch()
      config = root / "other/application-prod.properties"
      config.write_text("wx.mp.aesKey=PRIVATE_FIXTURE_VALUE")
      tests = root / "app/src/test/resources"
      tests.mkdir(parents=True)
      (tests / "application.yaml").write_text("wx:\n  mp:\n    aes-key: ignored")
      build = "app/build.gradle"
      included = ["other/build.gradle"]
      self.assertEqual(plan(ROOT, root, None, "公众号回调", {})["id"], "build")
      self.assertTrue(plan(ROOT, root, None, "公众号回调", {}, build)["steps"])
      for phrase in ("mp-message", "公众号消息回调", "公众号自动回复"):
        question = plan(ROOT, root, None, phrase, {}, build, include_builds=included)
        self.assertEqual(question["id"], "direction")
        self.assertEqual(set(question["choices"]), {"reply", "encrypted-reply"})
        self.assertNotIn("PRIVATE_FIXTURE_VALUE", str(question))
        for direction in question["choices"]:
          answers = {**question["answers"], "direction": direction}
          result = plan(ROOT, root, None, phrase, answers, build, include_builds=included)
          self.assertNotIn("PRIVATE_FIXTURE_VALUE", str(result))
          step, = result["steps"]
          self.assertEqual(step["template"].get("mpEncrypted", False), direction == "encrypted-reply")
          if direction == "reply":
            self.assertIn("wx.mp.aes-key", str(result["notes"]))
        with self.assertRaises(ValueError):
          plan(ROOT, root, None, phrase, {"direction": "push"}, build, include_builds=included)
      config.unlink()
      (root / "app/application.yml").write_text("wx:\n  mp:\n    aes-key: ${WX_MP_AES_KEY}")
      self.assertEqual(plan(ROOT, root, None, "公众号回调", {}, build)["id"], "direction")
      plain = plan(ROOT, root, None, "公众号明文回调", {}, build)
      self.assertIn("wx.mp.aes-key", str(plain["notes"]))
      self.assertTrue(plan(ROOT, root, None, "公众号安全模式回调", {}, build)["steps"][0]["template"]["mpEncrypted"])

  def test_mp_encrypted_callbacks_require_aes_key_and_hide_plain_example(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp) / "app"
      export_template(compose(ROOT, ["mp-message"], maven_sdk="4.8.7.B"), folder)
      for phrase in ("公众号安全模式回调", "公众号加密消息", "公众号回调使用安全模式", "公众号安全模式自动回复",
                     "公众号兼容模式回调", "公众号消息加解密", "公众号加密模式关注后自动回复"):
        with self.subTest(phrase=phrase):
          result = plan(ROOT, folder, None, phrase, {}, review=True, with_snapshot=True)
          step, = result["steps"]
          self.assertEqual(step["scenario"], "mp-message")
          self.assertEqual(step["examples"], [])
          self.assertIn("requireEncryption", step["template"]["integration"])
          self.assertTrue(step["template"]["mpEncrypted"])
          self.assertIn("--mp-encrypted", handoff(result)["markdown"])
          self.assertIn("aes-key: ${WX_MP_AES_KEY}", result["dependencies"][0]["configurationExample"])
          self.assertIn("wx.mp.aes-key", handoff(result)["markdown"])
          self.assertEqual(result["snapshot"]["scope"]["topic"], "mp-message")
          self.assertEqual(result["snapshot"]["scope"]["answers"], {})
          self.assertTrue(result["snapshot"]["scope"]["mpEncrypted"])
          self.assertEqual(result["snapshot"]["scenarios"]["mp-message"]["gaps"]["missingKeys"], 1)
      sdk = LocalSdk(fixture_classpath(Path(tmp)))
      with patch("plan.preflight", return_value={"status": "failed"}) as compile_check:
        plan(ROOT, folder, sdk, "公众号安全模式回调", {}, verify=True)
        self.assertEqual(compile_check.call_args.kwargs["template"], "main")
        self.assertTrue(compile_check.call_args.kwargs["mp_encrypted"])
      plain = plan(ROOT, folder, None, "公众号明文回调", {})
      self.assertIn("checkSignature", plain["steps"][0]["examples"][0])
      self.assertNotIn("WX_MP_AES_KEY", plain["dependencies"][0]["configurationExample"])
      config = folder / "src/main/resources/application-wxjava.yaml"
      config.write_text(config.read_text().replace("    token:", "    aes-key: ${WX_MP_AES_KEY}\n    token:"))
      ready = plan(ROOT, folder, None, "公众号加密回调", {}, review=True, with_snapshot=True)
      self.assertEqual(ready["snapshot"]["scenarios"]["mp-message"]["gaps"]["missingKeys"], 0)

  def test_mp_encrypted_key_review_rejects_invalid_literals_without_echoing_values(self):
    with tempfile.TemporaryDirectory() as tmp:
      app = Path(tmp) / "app"
      export_template(compose(ROOT, ["mp-message"], maven_sdk="4.8.7.B", mp_encrypted=True), app)
      config = app / "src/main/resources/application-wxjava.yaml"
      template = config.read_text()

      def review(value, baseline=None):
        config.write_text(template.replace("${WX_MP_AES_KEY}", value))
        return plan(ROOT, app, None, "公众号安全模式回调", {}, review=True, with_snapshot=True, baseline=baseline)

      valid = "A" * 43
      clean = review("${CUSTOM_AES_KEY}")["snapshot"]
      for value in (valid, valid + "=", "A " + valid[1:], "${CUSTOM_KEY:}", "ENC(local-ciphertext)"):
        self.assertNotIn("configurationChecks", review(value)["steps"][0]["review"])
      for value in ("private-fixture", "B" * 42, "C" * 44, "D" * 42 + "!", "E" * 43 + "=="):
        broken = review(value, clean)
        issue, = broken["steps"][0]["review"]["configurationChecks"]
        self.assertEqual((issue["key"], issue["code"]), ("wx.mp.aes-key", "invalidMpAesKey"))
        self.assertIn("configurationChecks", [row["metric"] for row in broken["incremental"]["regressions"]])
        report = handoff(broken)["markdown"]
        self.assertIn("EncodingAESKey", report)
        self.assertNotIn(value, json.dumps(broken) + report)
      for value, code in (("${WX_MP_TOKEN}", "placeholderMismatch"), ("''", "emptySetting")):
        issue, = review(value)["steps"][0]["review"]["configurationChecks"]
        self.assertEqual(issue["code"], code)

  def test_mp_encrypted_export_uses_one_config_and_requires_encryption(self):
    for selection in (["mp-message"], ["mp-oauth", "mp-message"], ["mp-message", "mp-oauth"]):
      result = compose(ROOT, selection, maven_sdk="4.8.7.B", mp_encrypted=True, java_package="shop.chat")
      self.assertTrue(result["mpEncrypted"])
      config, = [f["content"] for f in result["files"] if f["role"] == "config"]
      self.assertEqual(config.count("    aes-key: ${WX_MP_AES_KEY}"), 1)
      service, = [f for f in result["files"] if f["path"].endswith("/MpMessageService.java")]
      self.assertIn("shop/chat/", service["path"])
      self.assertIn("boolean requireEncryption() {\n      return true;", service["content"])
      starter, = [f for f in result["files"] if f["path"].endswith("/WxJavaStarterTest.java")]
      self.assertIn("getAesKey()", starter["content"])
      self.assertIn("requireEncryption()", starter["content"])
      default = compose(ROOT, selection, "config")["files"][0]["content"]
      self.assertNotIn("WX_MP_AES_KEY", default)
    with self.assertRaisesRegex(ValueError, "mp-message"):
      compose(ROOT, ["mp-oauth"], mp_encrypted=True)
    with self.assertRaisesRegex(ValueError, "mp-message"):
      preflight(ROOT, None, "mp-message", mp_encrypted=True)

  def test_mp_token_is_scoped_to_message_callbacks(self):
    def config(*scenarios):
      return compose(ROOT, list(scenarios), "config")["files"][0]["content"]

    oauth = config("mp-oauth")
    self.assertNotIn("WX_MP_TOKEN", oauth)
    self.assertIn("WX_MP_SECRET", oauth)
    for selection in (("mp-message",), ("mp-message", "mp-oauth"), ("mp-oauth", "mp-message")):
      self.assertEqual(config(*selection).count("token: ${WX_MP_TOKEN}"), 1)
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp) / "app"
      export_template(compose(ROOT, ["mp-oauth"], maven_sdk="4.8.7.B"), folder)
      for scenario in ("mp-oauth", "mp-menu", "mp-tags", "mp-template", "mp-subscribe", "mp-js-sdk", "mp-message"):
        with self.subTest(scenario=scenario):
          result = plan(ROOT, folder, None, scenario, {}, review=True, with_snapshot=True)
          expected = scenario == "mp-message"
          self.assertEqual("WX_MP_TOKEN" in result["dependencies"][0]["configurationExample"], expected)
          self.assertEqual("wx.mp.token" in handoff(result)["markdown"], expected)
          self.assertEqual(result["snapshot"]["scenarios"][scenario]["gaps"]["missingKeys"], int(expected))

  def test_payment_urls_match_selected_operations(self):
    def config(*scenarios):
      return compose(ROOT, list(scenarios), "config")["files"][0]["content"]

    query = config("pay-refund-query")
    self.assertEqual(query, config("pay-order-query"))
    self.assertNotIn("notify-url", query)
    self.assertNotIn("notify-url", config("pay-notify"))
    self.assertNotIn("refund-notify-url", config("pay-jsapi"))
    self.assertIn("WX_PAY_NOTIFY_URL", config("pay-jsapi"))
    for scenario in ("pay-refund", "pay-refund-notify"):
      self.assertIn("WX_PAY_REFUND_NOTIFY_URL", config(scenario))
      self.assertNotIn("WX_PAY_NOTIFY_URL", config(scenario))
    self.assertEqual(config("pay-refund-query", "pay-jsapi", "pay-refund-notify"),
                     config("pay-refund-notify", "pay-jsapi", "pay-refund-query"))

    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      (folder / "pom.xml").write_text("<project/>")
      (folder / "application.yaml").write_text(query)
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      starter = "wx-java-pay-spring-boot-starter"
      cp = folder / "classpath.txt"
      cp.write_text("\n".join(str(ROOT / module / "target" / f"{Path(module).name}-{version}.jar")
                              for module in ("weixin-java-pay", "spring-boot-starters/" + starter)))
      sdk = LocalSdk(cp)

      def review(topic, **answers):
        return plan(ROOT, folder, sdk, topic, answers, review=True, with_snapshot=True)

      def missing(result, name):
        return result["snapshot"]["scenarios"][name]["gaps"]["missingKeys"]

      result = review("payment", merchant="direct", channel="native", refund="full", sharing="no")
      self.assertEqual(missing(result, "pay-native"), 1)
      for scenario in ("pay-notify", "pay-refund", "pay-refund-query", "pay-refund-notify"):
        self.assertEqual(missing(result, scenario), 0)
        standalone = review(scenario)
        self.assertEqual(standalone["dependencies"][0]["configurationExample"], config(scenario).strip())
        self.assertNotIn("核实生效配置、动态绑定及外部配置来源", standalone["steps"][0]["review"]["pending"])
      self.assertIn("可选", handoff(result)["markdown"])
      self.assertNotIn("notify-url", handoff(review("pay-refund-query"))["markdown"])
      lookup = review("pay-order-query")
      self.assertEqual(missing(lookup, "pay-order-query"), 0)
      self.assertNotIn("notify-url", handoff(lookup)["markdown"])
      sdk.properties.pop("wx.pay.refund-notify-url")
      item, = review("pay-refund-notify")["dependencies"]
      self.assertNotIn("refund-notify-url", item["configurationExample"])
      self.assertIn("商户平台", item["configurationReview"])
      self.assertFalse(item["unconfirmedKeys"])
      sdk.properties.pop("wx.pay.notify-url")
      item, = review("pay-jsapi")["dependencies"]
      self.assertNotIn("configurationExample", item)
      self.assertEqual(item["unconfirmedKeys"], ["wx.pay.notify-url"])

  def test_existing_refund_query_and_notification_skip_submission(self):
    expected = ["pay-refund-query", "pay-refund-notify"]
    explicit = plan(ROOT, None, None, "payment", {"merchant": "direct-refund-followup"})
    for phrase in ("退款查询和回调", "查退款和退款通知", "已有退款，只接查询和退款通知",
                   "已有退款，只查退款和接收退款通知", "微信支付 V3 退款通知与退款状态查询", "查询退款进度并接收退款结果通知"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual(result, explicit)
        self.assertEqual([step["scenario"] for step in result["steps"]], expected)
        for step in result["steps"]:
          self.assertEqual(step["template"]["scenarios"], expected)
    for phrase in ("退款查询或退款通知", "退款查询还是回调？", "退款通知或者查询"):
      self.assertEqual(list(plan(ROOT, None, None, phrase, {})["choices"]), expected)
    for phrase in ("退款查询和通知用户", "申请退款、查询退款和退款通知",
                   "小店退款查询和退款通知", "不需要退款查询和退款通知"):
      self.assertNotEqual(plan(ROOT, None, None, phrase, {}), explicit)
    for phrase in ("服务商退款查询和通知", "V2 退款查询和回调"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")
    with self.assertRaisesRegex(ValueError, "冲突"):
      plan(ROOT, None, None, "退款查询和回调", {"merchant": "direct-callbacks"})

  def test_refund_submission_with_callback(self):
    pair = ["pay-refund", "pay-refund-notify"]
    full = ["pay-refund", "pay-refund-query", "pay-refund-notify"]
    for phrase, expected in (("申请退款和退款查询", full[:2]), ("申请退款后查询退款状态", full[:2]),
                             ("申请部分退款，然后查进度", full[:2]), ("微信支付退款申请和退款通知", pair),
                             ("申请退款，并接收退款结果通知", pair), ("申请退款后查询结果并接收回调", full),
                             ("接入退款申请、退款通知和退款查询", full),
                             ("申请退款和回调", pair), ("普通商户 V3 申请退款并接收退款通知", pair),
                             ("发起部分退款及退款结果通知", pair), ("申请退款、查询退款和退款通知", full)):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual([step["scenario"] for step in result["steps"]], expected)
        for step in result["steps"]:
          self.assertEqual(step["template"]["scenarios"], expected)
    self.assertEqual(list(plan(ROOT, None, None, "申请退款还是退款通知", {})["choices"]), pair)
    for phrase in ("申请退款或查询退款状态", "申请退款、查询结果还是退款通知"):
      self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))
    for phrase in ("服务商申请退款和回调", "V2 申请退款并接收退款通知"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["id"], "merchant")
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "shop"
      export_template(compose(ROOT, full, maven_sdk="4.8.7.B"), project)
      (project / "src/test/java/example/wxjava/RefundRecoveryTest.java").unlink()
      result = plan(ROOT, project, None, "申请退款、查询退款和退款通知", {}, review=True, with_snapshot=True)
      submit, query, notice = result["steps"]
      self.assertEqual(submit["review"]["flowTest"]["fixture"], "missing")
      self.assertNotEqual(query["review"]["flowTest"]["fixture"], "missing")
      self.assertNotIn("flowTest", notice["review"])
      self.assertIn("退款申请与通知恢复", handoff(result)["markdown"])

  def test_refund_followup_handoff_identifies_missing_inbox_coverage(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "shop"
      export_template(compose(ROOT, ["pay-refund-query", "pay-refund-notify"], maven_sdk="4.8.7.B"), project)
      (project / "src/test/java/example/wxjava/RefundStatusTest.java").unlink()
      result = plan(ROOT, project, None, "退款查询和回调", {}, review=True, with_snapshot=True)
      query, notice = result["steps"]
      self.assertEqual(query["review"]["flowTest"]["fixture"], "missing")
      self.assertNotIn("flowTest", notice["review"])
      self.assertEqual(result["snapshot"]["scenarios"]["pay-refund-query"]["gaps"]["flowTest"], 1)
      self.assertIn("只读退款查询与通知存储", handoff(result)["markdown"])
      self.assertIn("部分退款隔离", handoff(result)["markdown"])

  def test_older_guide_cannot_turn_a_refund_followup_into_submission(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      docs = root / "docs/ai"
      docs.mkdir(parents=True)
      data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      data["capabilities"] = [row for row in data["capabilities"] if not row["id"].startswith("pay-refund-")]
      next(row for row in data["capabilities"] if row["id"] == "pay-refund")["aliases"].append("微信退款")
      data["clarifications"] = [row for row in data["clarifications"] if "退款" not in row["aliases"]]
      (docs / "capabilities.json").write_text(json.dumps(data))
      for topic in ("申请退款后查询退款状态", "退款查询和回调", "退款申请超时，怎么查进度", "已有退款申请，只接回调",
                    "申请退款已实现，现在只接查询和回调", "退款申请超时", "微信退款", "微信退款的回调", "微信退款回调", "微信支付退款查询", "pay-refund-notify", "pay-refund-query",
                    "小程序支付退款查询", "按商户订单号查询退款", "按 out_refund_no 查询"):
        with self.assertRaisesRegex(ValueError, "所选版本"):
          plan(root, None, None, topic, {})

  def test_natural_language_plan(self):
    result = plan(ROOT, None, None, "请帮我实现小程序绑定手机号 private-text", {})
    self.assertEqual(result["topic"], "miniapp-phone")
    self.assertNotIn("private-text", json.dumps(result))
    self.assertEqual(result["steps"][0]["template"]["path"], "templates/miniapp-phone")
    for text in ("服务商 JSAPI 支付", "请接入微信支付", "小程序登录后 JSAPI 支付"):
      result = plan(ROOT, None, None, text, {})
      self.assertEqual((result["topic"], result["id"]), ("payment", "merchant"))
      self.assertNotIn("steps", result)
    question = plan(ROOT, None, None, "企业微信发消息", {})
    self.assertEqual(question["id"], "topic")
    self.assertEqual(set(question["choices"]), {"cp-robot", "cp-message"})
    self.assertNotIn("steps", plan(ROOT, None, None, "微信扫码登录", {}))
    self.assertEqual(plan(ROOT, None, None, "公众号网页授权和菜单管理，公众号菜单", {})["id"], "topic")
    self.assertEqual(plan(ROOT, None, None, "小程序支付和公众号菜单", {})["id"], "topic")
    self.assertEqual(plan(ROOT, None, None, "微信支付 V2 回调", {"merchant": "legacy"})["scenarios"], [])
    self.assertEqual(plan(ROOT, None, None, "帮我实现微信支付回调", {})["topic"], "pay-notify")
    with self.assertRaises(ValueError):
      plan(ROOT, None, None, "没有对应的服务", {})

  def test_store_product_routes_only_price_reads(self):
    for phrase in ("微信小店商品比价", "小店商品比价", "微信小店 SKU 价格对比", "微信小店商品草稿与线上价格差",
                   "小店商品价格对比", "微信小店商品管理"):
      with self.subTest(phrase=phrase):
        step, = plan(ROOT, None, None, phrase, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/store-product")
        self.assertIn("只比较售价", step["requires"])
    for phrase in ("微信小店商品上架", "修改小店商品草稿", "微信小店商品列表", "微信小店商品库存",
                   "创建商品草稿", "公众号商品草稿", "微信小店商品比价后改价"):
      with self.subTest(phrase=phrase), self.assertRaises(ValueError):
        plan(ROOT, None, None, phrase, {})

  def test_store_order_query_routing(self):
    for phrase in ("查询微信小店订单状态", "查询小店订单", "小店订单详情", "微信小店查询订单状态", "小店查单"):
      with self.subTest(phrase=phrase):
        step, = plan(ROOT, None, None, phrase, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/store-order")
    for phrase in ("微信小店订单列表", "微信小店订单回调", "取消微信小店订单", "微信小店订单批量导出"):
      with self.subTest(phrase=phrase), self.assertRaises(ValueError):
        plan(ROOT, None, None, phrase, {})
    for phrase in ("微信小店订单发货", "微信小店自寄发货"):
      step, = plan(ROOT, None, None, phrase, {})["steps"]
      self.assertEqual(step["template"]["path"], "templates/store-delivery")
    for phrase in ("取消微信小店订单发货", "微信小店发货通知", "微信小店发货无需物流"):
      with self.subTest(phrase=phrase), self.assertRaises(ValueError):
        plan(ROOT, None, None, phrase, {})
    for phrase, name in (("微信小店订单发货", "store-delivery"), ("微信小店订单售后查询", "store-after-sale")):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["steps"][0]["scenario"], name)

  def test_store_order_missing_default_http_client_and_explicit_repair(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      starter = "wx-java-store-spring-boot-starter"
      (root / "build.gradle").write_text(f"implementation 'com.github.binarywang:{starter}:{version}'")
      cp = root / "classpath.txt"
      jars = [ROOT / module / "target" / f"{Path(module).name}-{version}.jar"
              for module in ("weixin-java-store", "spring-boot-starters/" + starter)]
      libs = (ROOT / "weixin-java-store/target/ai-classpath.txt").read_text().strip().split(os.pathsep)
      client = [j for j in libs if Path(j).name.startswith(("httpclient-4.", "httpcore-4."))]
      cp.write_text("\n".join([str(j) for j in jars] + client))
      sdk = LocalSdk(cp)
      missing, = plan(ROOT, root, sdk, "store-order", {})["dependencies"]
      self.assertEqual(missing["httpClient"]["status"], "missingClasses")
      self.assertIn("org.apache.hc.core5.http.io.HttpClientResponseHandler", missing["httpClient"]["missingClasses"])
      self.assertIn("wx.store.config-storage.http-client-type=HttpClient", missing["configurationReview"])
      (root / "application.properties").write_text("wx.store.config-storage.http-client-type=HttpClient")
      fixed, = plan(ROOT, root, sdk, "store-order", {})["dependencies"]
      self.assertEqual(fixed["httpClient"]["status"], "classesFound")

  def test_delegated_code_routing_and_versions(self):
    for phrase in ("代小程序生成小程序码", "第三方平台生成小程序码", "第三方平台代小程序生成无限码",
                   "已授权小程序生成二维码", "给授权小程序生成小程序码", "代小程序调用生成码"):
      with self.subTest(phrase=phrase):
        step, = plan(ROOT, None, None, phrase, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/open-miniapp")
    with self.assertRaises(ValueError):
      plan(ROOT, None, None, "代小程序调用", {})
    for phrase, selection in (("第三方平台授权后代小程序生成小程序码", ["open-authorize", "open-miniapp"]),
                              ("第三方平台授权后代公众号读取菜单并代小程序生成码", ["open-authorize", "open-mp", "open-miniapp"])):
      flow = plan(ROOT, None, None, phrase, {})
      self.assertEqual([step["scenario"] for step in flow["steps"]], selection)
      self.assertEqual(flow["steps"][0]["template"]["scenarios"], selection)
    for name in ("miniapp-code", "open-miniapp"):
      with self.assertRaisesRegex(ValueError, "checkPath"):
        compose(ROOT, [name], maven_sdk="4.1.0")
      compose(ROOT, [name], maven_sdk="4.8.0")

  def test_open_authorize_routing(self):
    for topic in ("第三方平台授权回调", "第三方平台接入授权", "getPreAuthUrl", "getQueryAuth"):
      with self.subTest(topic=topic):
        step, = plan(ROOT, None, None, topic, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/open-authorize")
        self.assertIn("浏览器", step["requires"])
    for topic in ("第三方平台授权事件推送", "第三方平台授权的取消授权事件", "第三方平台授权 component_verify_ticket"):
      with self.subTest(topic=topic), self.assertRaisesRegex(ValueError, "事件"):
        plan(ROOT, None, None, topic, {})

  def test_reward_transfer_routing(self):
    for topic in ("微信支付商家转账", "给用户打款", "给用户发放活动奖励", "transferBills"):
      with self.subTest(topic=topic):
        step, = plan(ROOT, None, None, topic, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/pay-transfer")
        self.assertIn("活动奖励", step["requires"])
    for topic in ("服务商商家转账", "微信支付 V2 商家转账"):
      self.assertEqual(plan(ROOT, None, None, topic, {})["id"], "merchant")
    for topic in ("旧版商家转账", "商家转账发放佣金", "批量商家转账", "transferBillsAfterAuthorization",
                  "transferBillsWithAuthorization", "商家转账免确认", "商家转账回调"):
      with self.subTest(topic=topic), self.assertRaises(ValueError):
        plan(ROOT, None, None, topic, {})

  def test_trade_bill_routing(self):
    for topic in ("微信支付 V3 下载账单", "下载微信支付交易账单", "下载微信支付账单", "微信支付对账单", "applyTradeBill"):
      with self.subTest(topic=topic):
        step, = plan(ROOT, None, None, topic, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/pay-bill")
        self.assertIn("直连商户", step["requires"])
    for topic in ("服务商交易账单", "微信支付 V2 下载账单"):
      self.assertEqual(plan(ROOT, None, None, topic, {})["id"], "merchant")
    for topic in ("企业微信小程序收款交易账单", "微信小店交易账单", "下载资金账单"):
      with self.subTest(topic=topic), self.assertRaises(ValueError):
        plan(ROOT, None, None, topic, {})

  def test_cp_login_and_message_share_one_application(self):
    answers = {"entry": "enterprise-message"}
    pair = ["cp-oauth", "cp-message"]
    for phrase in ("企业微信网页授权后发送应用消息", "企微登录后给员工发应用消息",
                   "企业微信内 H5 登录成功后，向当前成员推送应用消息", "企业微信登录后给员工发通知",
                   "企微登录后给当前用户发送应用消息", "企业微信登录后发送应用消息，不要群发"):
      result = plan(ROOT, None, None, phrase, {})
      self.assertEqual(result, plan(ROOT, None, None, "login", answers))
      self.assertEqual([step["scenario"] for step in result["steps"]], pair)
      self.assertEqual(result["steps"][0]["template"]["scenarios"], pair)
      self.assertEqual([dep["artifact"] for dep in result["dependencies"]], ["weixin-java-cp"])
      self.assertIn("只通知本人", handoff(result)["markdown"])
    for phrase, expected in (("企业微信登录后无需发送应用消息", "cp-oauth"),
                             ("已有企业微信登录，只发应用消息", "cp-message"),
                             ("企微登录已接好，只发送应用消息", "cp-message")):
      step, = plan(ROOT, None, None, phrase, {})["steps"]
      self.assertEqual(step["scenario"], expected)
    for phrase in ("企业微信登录后发群机器人消息", "企微登录后发送应用消息和小程序订阅消息",
                   "企微登录后发送应用消息到客户群", "企业微信网页登录后发送应用消息给所有员工"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["status"], "question")
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "docs/ai").mkdir(parents=True)
      file = Path("docs/ai/capabilities.json")
      data = json.loads((ROOT / file).read_text())
      data["capabilities"] = [item for item in data["capabilities"] if item["id"] != "cp-message"]
      (root / file).write_text(json.dumps(data))
      for topic, choices in (("企业微信网页授权后发送应用消息", {}), ("login", answers)):
        with self.assertRaisesRegex(ValueError, "缺少企业微信"):
          plan(root, None, None, topic, choices)

  def test_cp_robot_text_routing(self):
    for topic in ("企微群机器人", "企业微信群通知", "企微群 Webhook", "企业微信机器人 webhook", "给企微群发通知"):
      with self.subTest(topic=topic):
        step, = plan(ROOT, None, None, topic, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/cp-robot")
        self.assertIn("文本", step["requires"])
    for topic in ("企业微信群机器人接收回调", "企业微信群机器人发图片", "企微群机器人发 Markdown", "企微群机器人@所有人"):
      with self.subTest(topic=topic), self.assertRaises(ValueError):
        plan(ROOT, None, None, topic, {})
    self.assertIn("question", plan(ROOT, None, None, "微信群通知", {}))
    self.assertEqual(plan(ROOT, None, None, "企业微信应用消息", {})["steps"][0]["scenario"], "cp-message")

  def test_cp_customer_links_routing(self):
    for topic in ("同步企微客户", "企业微信同步客户", "企业微信获取客户列表", "企微同步客户", "同步外部联系人", "listExternalContacts"):
      with self.subTest(topic=topic):
        step, = plan(ROOT, None, None, topic, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/cp-customers")
        self.assertIn("增量合并", step["requires"])
    for topic in ("企业微信客户群", "企微客户标签", "外部联系人详情", "删除企业微信客户", "客户联系回调", "企业微信客户朋友圈"):
      with self.subTest(topic=topic), self.assertRaises(ValueError):
        plan(ROOT, None, None, topic, {})

  def test_cp_directory_routing(self):
    for topic in ("同步企业微信通讯录", "同步企微的组织架构", "企业微信部门同步", "企微同步部门", "拉取企业微信部门列表", "企业微信获取部门"):
      with self.subTest(topic=topic):
        step, = plan(ROOT, None, None, topic, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/cp-directory")
        self.assertIn("仅同步部门", step["requires"])
    for topic in ("企业微信同步通讯录成员", "企微同步部门下的成员", "同步手机通讯录", "公众号部门列表", "企业微信删除部门列表"):
      with self.subTest(topic=topic), self.assertRaises(ValueError):
        plan(ROOT, None, None, topic, {})

  def test_mp_ordinary_menu_routing(self):
    for topic in ("预览公众号菜单", "公众号发布菜单", "公众号配置菜单", "公众号创建菜单", "微信自定义菜单", "menuCreate"):
      with self.subTest(topic=topic):
        step, = plan(ROOT, None, None, topic, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/mp-menu")
    for topic in ("第三方平台代公众号查询菜单", "代公众号读取菜单", "查询授权公众号的自定义菜单",
                  "第三方平台读取公众号菜单", "代公众号调用 menuGet", "代公众号读取个性化菜单"):
      with self.subTest(topic=topic):
        step, = plan(ROOT, None, None, topic, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/open-mp")
        self.assertIn("菜单读取权限", step["requires"])
    flow = plan(ROOT, None, None, "第三方平台授权后代公众号读取菜单", {})
    self.assertEqual([row["scenario"] for row in flow["steps"]], ["open-authorize", "open-mp"])
    self.assertEqual([row["artifact"] for row in flow["dependencies"]], ["weixin-java-open"])
    selection = ["open-authorize", "open-mp"]
    for step in flow["steps"]:
      self.assertEqual(step["template"]["scenarios"], selection)
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "shop"
      export_template(compose(ROOT, selection, maven_sdk="4.8.7.B"), project)
      existing = plan(ROOT, project, None, "第三方平台授权后代公众号读取菜单", {})
      self.assertEqual([row["artifact"] for row in existing["dependencies"]], ["wx-java-open-spring-boot-starter"])
    for topic in ("代公众号调用客服消息", "代公众号调用模板消息", "代公众号管理标签",
                  "第三方平台代公众号发布菜单", "代公众号查询菜单并删除"):
      with self.subTest(topic=topic), self.assertRaises(ValueError):
        plan(ROOT, None, None, topic, {})
    for topic in ("企业微信自定义菜单", "公众号删除自定义菜单", "清空公众号菜单", "公众号菜单删除", "公众号菜单改为个性化菜单"):
      with self.subTest(topic=topic), self.assertRaises(ValueError):
        plan(ROOT, None, None, topic, {})

  def test_mp_tag_assignment_routing(self):
    for topic in ("给公众号粉丝批量打标签", "公众号批量打标签", "给公众号用户打标签", "公众号粉丝打标签", "batchTagging"):
      with self.subTest(topic=topic):
        step, = plan(ROOT, None, None, topic, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/mp-tags")
    for topic in ("企业微信用户打标签", "给小程序用户打标签", "公众号取消粉丝标签", "查询公众号用户标签", "公众号用户标签列表"):
      with self.subTest(topic=topic), self.assertRaises(ValueError):
        plan(ROOT, None, None, topic, {})

  def test_miniapp_tracking_routing(self):
    for topic in ("小程序查询物流轨迹", "微信小程序查物流", "小程序订单物流查询", "小程序查询快递轨迹", "小程序查快递"):
      with self.subTest(topic=topic):
        step, = plan(ROOT, None, None, topic, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/miniapp-logistics")
    for topic in ("微信小店查快递", "公众号查轨迹"):
      with self.subTest(topic=topic), self.assertRaises(ValueError):
        plan(ROOT, None, None, topic, {})

  def test_miniapp_text_moderation_routing(self):
    for topic in ("小程序文本检测", "小程序敏感词检测", "小程序评论审核", "小程序评论文本检测", "微信小程序发帖前检测敏感词", "小程序文本审核"):
      with self.subTest(topic=topic):
        step, = plan(ROOT, None, None, topic, {})["steps"]
        self.assertEqual(step["template"]["path"], "templates/miniapp-content")
    for topic in ("小程序图片敏感词审核", "小程序音频内容安全", "公众号评论审核", "小程序视频内容安全", "小程序图片内容安全", "企业微信文本审核"):
      with self.subTest(topic=topic), self.assertRaises(ValueError):
        plan(ROOT, None, None, topic, {})

  def test_web_login_uses_the_product_and_not_the_shared_scope(self):
    cases = {
      "mp-oauth": ("微信公众号网页静默授权", "公众号微信登录", "微信公众号 OAuth2 网页授权", "公众号静默登录",
                   "微信内 H5 登录", "微信浏览器内登录", "微信内网页获取 OpenID", "公众号使用 snsapi_base"),
      "cp-oauth": ("企微授权登录", "企业微信内 H5 登录", "企业微信网页授权 snsapi_base", "企微使用 snsapi_base"),
    }
    for scenario, phrases in cases.items():
      for phrase in phrases:
        with self.subTest(phrase=phrase):
          result = plan(ROOT, None, None, phrase, {})
          self.assertEqual([step["scenario"] for step in result["steps"]], [scenario])
          service = "WxMpService" if scenario == "mp-oauth" else "WxCpService"
          self.assertIn(service, result["steps"][0]["examples"][0])
          self.assertEqual(result["steps"][0]["template"]["path"], "templates/" + scenario)

  def test_web_login_keeps_ambiguous_or_unsupported_requests_open(self):
    for phrase in ("snsapi_base", "H5 登录", "公众号静默登录和企业微信内 H5 登录"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual(set(result["choices"]), {"mp-oauth", "cp-oauth"})
        self.assertNotIn("steps", result)
    for phrase in ("公众号网页授权获取头像昵称", "公众号 OAuth2 登录 snsapi_userinfo", "微信内 H5 登录获取用户信息"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertIn("snsapi_base", result["question"])
        self.assertNotIn("steps", result)
    self.assertEqual(plan(ROOT, None, None, "H5 支付", {})["topic"], "pay-h5")
    self.assertEqual(plan(ROOT, None, None, "微信内 H5 登录并 JSAPI 支付", {})["topic"], "payment")

  def test_website_login_isolates_the_website_application(self):
    for phrase in ("网站扫码登录", "PC 网站微信扫码登录", "电脑端用微信扫码登录", "网站应用授权登录",
                   "网站微信登录", "PC 扫码登录", "snsapi_login", "buildQrConnectUrl"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase + " private-text", {})
        self.assertNotIn("private-text", json.dumps(result))
        step, = result["steps"]
        self.assertEqual(step["scenario"], "website-login")
        self.assertIn("buildQrConnectUrl", step["examples"][0])
        self.assertNotIn("buildAuthorizationUrl", step["examples"][0])
        self.assertEqual(result["dependencies"][0]["artifact"], "weixin-java-mp")
    with tempfile.TemporaryDirectory() as tmp:
      app = Path(tmp)
      (app / "build.gradle").write_text("plugins { id 'org.springframework.boot' version '2.5.15' }")
      (app / "application.yaml").write_text("wx:\n  website:\n    secret: private-value\n    callback: ${WX_PRIVATE}\n")
      direct = plan(ROOT, app, None, "login", {"entry": "website"}, review=True)
      plain = handoff(direct)["markdown"]
      self.assertIn("`wx.website.callback`", plain)
      self.assertNotIn("WX_WEBSITE_", plain)
      checklist = handoff(direct, env_checklist=True)["markdown"]
      self.assertIn("WX_WEBSITE_CALLBACK", checklist)
      self.assertNotRegex(checklist, "private-value|WX_PRIVATE|WX_MP_")
      public = handoff(plan(ROOT, app, None, "mp-oauth", {}), env_checklist=True)["markdown"]
      self.assertNotIn("WX_WEBSITE_", public)
      self.assertEqual(direct["dependencies"][0]["artifact"], "weixin-java-mp")
      (app / "build.gradle").write_text("dependencies { implementation 'com.github.binarywang:wx-java-mp-spring-boot-starter:4.8.7.B' }")
      existing = plan(ROOT, app, None, "网站扫码登录", {})
      dependency, = existing["dependencies"]
      self.assertIn("wx-java-mp-spring-boot-starter", dependency["existing"])
      self.assertNotIn("configurationExample", dependency)
      text = handoff(existing, env_checklist=True)["markdown"]
      self.assertNotIn("WX_MP_SECRET", text)
      self.assertIn("网站应用", text)
      self.assertEqual(dependency["action"], "review")
      with (app / "build.gradle").open("a") as build:
        build.write("\nimplementation 'com.github.binarywang:weixin-java-mp:4.8.7.B'\n")
      combined = plan(ROOT, app, None, "网站扫码登录", {})
      native, = combined["dependencies"]
      self.assertEqual((native["action"], native["artifact"]), ("reuse", "weixin-java-mp"))
      self.assertNotIn("configurationExample", native)

  def test_website_template_configuration_review(self):
    with tempfile.TemporaryDirectory() as tmp:
      app = Path(tmp)
      for row in compose(ROOT, ["website-login"], maven_sdk="4.8.7.B")["files"]:
        path = app / row["path"]
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(row["content"])
      service, = app.rglob("WebsiteLoginService.java")
      config, = app.rglob("application-wxjava.yaml")

      def inspect():
        return plan(ROOT, app, None, "网站扫码登录", {}, review=True, with_snapshot=True)

      initial = inspect()["steps"][0]["review"]
      self.assertEqual(len(initial["configuration"]), 3)
      self.assertTrue(all(row["location"] for row in initial["configuration"]))
      self.assertNotIn("configurationChecks", initial)
      config.write_text("wx:\n  website:\n    secret: ${WX_MP_SECRET}\n    callback: http://private.invalid/secret\n")
      result = inspect()
      review = result["steps"][0]["review"]
      gaps = result["snapshot"]["scenarios"]["website-login"]["gaps"]
      self.assertEqual((gaps["missingKeys"], gaps["configurationChecks"]), (1, 2))
      self.assertIsNone(review["configuration"][0]["location"])
      self.assertEqual([(item["key"], item["code"], item["line"], item["scope"])
                        for item in review["configurationChecks"]],
                       [("wx.website.secret", "websiteAccountMismatch", 3, "profile"),
                        ("wx.website.callback", "invalidWebsiteCallback", 4, "profile")])
      delivery = handoff(result)["markdown"]
      self.assertIn("未定位 `wx.website.app-id`", delivery)
      self.assertNotRegex(json.dumps(result) + delivery, "private.invalid|WX_MP_SECRET")
      config.unlink()
      props = app / "application.properties"
      props.write_text("wx.website.app-id=${WX_WEBSITE_SECRET}\nwx.website.secret=\n"
                       "wx.website.callback=https://private.invalid/login#private-fragment\n")
      self.assertEqual([row["code"] for row in inspect()["steps"][0]["review"]["configurationChecks"]],
                       ["placeholderMismatch", "emptySetting", "invalidWebsiteCallback"])
      props.write_text("wx.website.app-id=${SITE_ID}\nwx.website.secret=${SITE_SECRET}\n"
                       "wx.website.callback=https://${SITE_HOST}/login\n")
      fixed = inspect()
      gaps = fixed["snapshot"]["scenarios"]["website-login"]["gaps"]
      self.assertEqual((gaps["missingKeys"], gaps["configurationChecks"]), (0, 0))
      self.assertNotIn("configurationChecks", fixed["steps"][0]["review"])
      for callback in ("/login", "https:///login", "https://private@site.invalid/login", "ftp://site.invalid"):
        props.write_text("wx.website.app-id=${wx.mp.app-id}\nwx.website.callback=" + callback + "\n")
        self.assertEqual([row["code"] for row in inspect()["steps"][0]["review"]["configurationChecks"]],
                         ["websiteAccountMismatch", "invalidWebsiteCallback"])
      props.write_text("wx.website.secret=${WX_MP_SECRET}\n")
      source = service.read_text()
      service.write_text(source.replace("wx.website.", "custom.site.") + '\n// @Value("${wx.website.secret}")\n')
      custom = inspect()["steps"][0]["review"]
      self.assertEqual(custom["configuration"], [])
      self.assertNotIn("configurationChecks", custom)

  def test_website_template_never_installs_a_public_account_by_itself(self):
    for selection in (["website-login"], ["mp-oauth", "website-login"], ["website-login", "mp-oauth"]):
      with self.subTest(selection=selection):
        export = compose(ROOT, selection, maven_sdk="4.8.7.B")
        pom = export["files"][-1]["content"]
        self.assertEqual(export["sdks"], ["weixin-java-mp"])
        self.assertEqual(pom.count("<artifactId>weixin-java-mp</artifactId>"), 1)
        self.assertEqual(pom.count("wx-java-mp-spring-boot-starter"), int("mp-oauth" in selection))
        yaml, = [row["content"] for row in export["files"] if row["role"] == "config"]
        self.assertEqual(yaml.count("WX_WEBSITE_SECRET"), 1)
        self.assertEqual("WX_MP_SECRET" in yaml, "mp-oauth" in selection)
        service, = [row["content"] for row in export["files"] if row["path"].endswith("/WebsiteLoginService.java")]
        self.assertNotIn("wx.mp.", service)
        self.assertIn("WxMpConfigStorageHolder.set(previous)", service)

  def test_choose_login_entry_before_suggesting_a_service(self):
    for phrase in ("微信登录", "微信扫码登录", "扫码登录", "网站扫码登录和公众号登录", "APP 微信登录和小程序登录",
                   "网站扫码登录或 App 微信登录", "企业微信扫码登录"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual(result["id"], "entry")
        self.assertTrue({"website", "app", "wechat", "enterprise", "miniapp"} <= set(result["choices"]))
        self.assertNotIn("steps", result)
    for phrase in ("App 微信登录", "移动应用微信授权登录", "Android 微信登录", "iOS 接入微信登录"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual(result, guide(ROOT, "login", {"entry": "app"}))
        self.assertEqual(result["status"], "review")
        self.assertFalse(result["scenarios"])
    with self.assertRaisesRegex(ValueError, "冲突"):
      plan(ROOT, None, None, "App 微信登录", {"entry": "wechat"})
    self.assertEqual(plan(ROOT, None, None, "微信扫码登录", {"entry": "website"})["steps"][0]["scenario"],
                     "website-login")
    for phrase in ("APP 登录并微信支付", "PC 网站扫码登录和 Native 支付"):
      self.assertEqual(set(plan(ROOT, None, None, phrase, {})["choices"]), {"login", "payment"})
    for phrase, topic in (("微信 APP 支付", "pay-app"), ("PC 网站扫码支付", "pay-native"),
                          ("第三方平台授权", "open-authorize")):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], topic)

    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "docs/ai").mkdir(parents=True)
      data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      data["capabilities"] = [row for row in data["capabilities"] if row["id"] != "website-login"]
      (root / "docs/ai/capabilities.json").write_text(json.dumps(data))
      with self.assertRaisesRegex(ValueError, "buildQrConnectUrl"):
        plan(root, None, None, "网站扫码登录", {})

  def test_shared_web_login_scope_is_ambiguous_even_with_an_old_catalog(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "docs/ai").mkdir(parents=True)
      data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      data["clarifications"] = [row for row in data["clarifications"] if "snsapi_base" not in row["aliases"]]
      next(row for row in data["capabilities"] if row["id"] == "mp-oauth")["aliases"].append("snsapi_base")
      (root / "docs/ai/capabilities.json").write_text(json.dumps(data))
      self.assertEqual(set(plan(root, None, None, "snsapi_base", {})["choices"]), {"mp-oauth", "cp-oauth"})

  def test_account_routing_respects_the_product_and_credential_owner(self):
    for phrase in ("帮我接入多个小程序登录", "不同租户使用不同小程序登录", "小程序多账号切换",
                   "两个微信小程序共用后端", "多租户小程序登录", "WxMaMultiServices", "多租户 wx.login"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual(result["topic"], "multi-tenant")
        self.assertEqual(result["dependencies"][0]["artifact"], "wx-java-miniapp-multi-spring-boot-starter")
        self.assertEqual(result["steps"][0]["template"]["path"], "templates/multi-tenant")
    for phrase in ("公众号多租户", "公众号多账号切换", "支持多个公众号", "两个公众号切换"):
      with self.subTest(phrase=phrase):
        self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], "multi-account")
    for phrase in ("多租户", "多账号切换", "公众号和小程序多账号", "第三方平台代多个小程序生成小程序码"):
      with self.subTest(phrase=phrase):
        self.assertEqual(plan(ROOT, None, None, phrase, {}), guide(ROOT, "account-mode", {}))
    delegated = plan(ROOT, None, None, "多租户", {"mode": "delegated"})
    self.assertEqual(delegated["steps"][0]["scenario"], "open-authorize")
    accounts = plan(ROOT, None, None, "多账号切换", {"mode": "multi", "product": "mp"})
    self.assertEqual(accounts["steps"][0]["scenario"], "multi-account")
    self.assertEqual(plan(ROOT, None, None, "多租户支付", {})["topic"], "payment")
    for phrase, scenario in (("小程序登录，无需多账号", "miniapp-login"), ("生成多个小程序码", "miniapp-code"),
                             ("多租户支付通知", "pay-notify"), ("多租户退款查询", "pay-refund-query")):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], scenario)
    self.assertEqual(set(plan(ROOT, None, None, "多个小程序登录还是获取手机号", {})["choices"]),
                     {"multi-tenant", "miniapp-phone"})

  def test_mp_registry_ignored_result_is_reported_for_each_wrapper(self):
    for suffix in ("spring-boot-starter", "solon-plugin"):
      with self.subTest(suffix=suffix), tempfile.TemporaryDirectory() as tmp:
        project = Path(tmp)
        (project / "build.gradle").write_text(
          f"implementation 'com.github.binarywang:wx-java-mp-multi-{suffix}:4.8.7.B'")
        source = project / "MultiAccount.java"
        example = plan(ROOT, project, None, "multi-account", {})["steps"][0]["examples"][0]

        def review(code, baseline=None):
          source.write_text(code)
          return plan(ROOT, project, None, "multi-account", {}, review=True, with_snapshot=True, baseline=baseline)

        clean = review(example)
        bad = review(example.replace("try {", 'try { services.getWxMpService("private-account");'), clean["snapshot"])
        step = bad["steps"][0]["review"]
        first, second = step["business"]["sites"]
        self.assertTrue(first.get("switchResultIgnored"))
        self.assertNotIn("switchResultIgnored", second)
        self.assertEqual([r["metric"] for r in bad["incremental"]["regressions"]], ["mpSwitchIgnored"])
        text = handoff(bad)["markdown"]
        self.assertIn("忽略了 `getWxMpService`", text)
        self.assertNotIn("private-account", text + json.dumps(step))
        fixed = review(example, bad["snapshot"])
        self.assertEqual([r["metric"] for r in fixed["incremental"]["improvements"]], ["mpSwitchIgnored"])

  def test_mp_account_registries_keep_their_service_type_and_reject_unknown_accounts(self):
    version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
    for parent, artifact, package in [
        ("spring-boot-starters", "wx-java-mp-multi-spring-boot-starter", "spring.starter.wxjava.mp"),
        ("solon-plugins", "wx-java-mp-multi-solon-plugin", "solon.wxjava.mp_multi")]:
      with self.subTest(artifact=artifact), tempfile.TemporaryDirectory() as tmp:
        project = Path(tmp)
        (project / "build.gradle").write_text(f"implementation 'com.github.binarywang:{artifact}:{version}'")
        source = project / "MultiAccount.java"
        initial = plan(ROOT, project, None, "公众号多账号", {})
        for scenario in ("shared-redis", "http-proxy"):
          existing = plan(ROOT, project, None, scenario, {})
          self.assertEqual(existing["dependencies"][0]["action"], "review")
          self.assertNotIn("template", existing["steps"][0])
        source.write_text(initial["steps"][0]["examples"][0], encoding="utf-8")
        cp = project / "classpath.txt"
        jars = [ROOT / name / "target" / f"{name}-{version}.jar" for name in ("weixin-java-common", "weixin-java-mp")]
        jars.append(ROOT / parent / artifact / "target" / f"{artifact}-{version}.jar")
        cp.write_text("\n".join(map(str, jars)))
        result = plan(ROOT, project, LocalSdk(cp), "multi-account", {}, verify=True, review=True)
        dep, = result["dependencies"]
        self.assertEqual((dep["artifact"], dep["action"]), (artifact, "reuse"))
        self.assertNotIn("configurationExample", dep)
        self.assertIn("wx.mp.apps", dep["configurationReview"])
        step, = result["steps"]
        self.assertEqual(step["preflight"]["status"], "compiled")
        self.assertEqual(step["examples"][0], source.read_text())
        self.assertEqual(step["review"]["business"]["anchor"], "getWxMpService")
        site, = step["review"]["business"]["sites"]
        self.assertIn("cleanupInFinally", site["observed"])
        runner = project / "AccountTrial.java"
        shared = ""
        if parent == "spring-boot-starters":
          shared = """
    com.binarywang.spring.starter.wxjava.mp.service.WxMpMultiServicesSharedImpl shared =
        new com.binarywang.spring.starter.wxjava.mp.service.WxMpMultiServicesSharedImpl(mp);
    when(mp.switchover("south")).thenAnswer(call -> {
      WxMpConfigStorageHolder.set("south");
      return true;
    });
    when(menus.menuGet()).thenAnswer(call -> {
      assertEquals(WxMpConfigStorageHolder.get(), "south");
      throw new me.chanjar.weixin.common.error.WxErrorException("offline");
    });
    WxMpConfigStorageHolder.set("north");
    expectThrows(IllegalArgumentException.class, () -> MultiAccount.read(shared, "missing"));
    assertEquals(WxMpConfigStorageHolder.get(), "default");
    expectThrows(me.chanjar.weixin.common.error.WxErrorException.class, () -> MultiAccount.read(shared, "south"));
    assertEquals(WxMpConfigStorageHolder.get(), "default");
    verify(mp).switchover("south");
    verify(menus, times(2)).menuGet();
"""
        runner.write_text(f"""import com.binarywang.{package}.service.WxMpMultiServicesImpl;
import me.chanjar.weixin.mp.api.*;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

class AccountTrial {{
  public static void main(String[] args) throws Exception {{
    WxMpMultiServicesImpl services = new WxMpMultiServicesImpl();
    WxMpService mp = mock(WxMpService.class);
    WxMpMenuService menus = mock(WxMpMenuService.class);
    when(mp.getMenuService()).thenReturn(menus);
    WxMpMenu menu = new WxMpMenu();
    when(menus.menuGet()).thenReturn(menu);
    services.addWxMpService("north", mp);
    WxMpConfigStorageHolder.set("north");
    expectThrows(IllegalArgumentException.class, () -> MultiAccount.read(services, "missing"));
    assertEquals(WxMpConfigStorageHolder.get(), "default");
    verifyNoInteractions(mp);
    assertSame(MultiAccount.read(services, "north"), menu);
    verify(mp, never()).switchover(anyString());
    verify(menus).menuGet();
{shared}  }}
}}
""", encoding="utf-8")
        deps = (ROOT / "weixin-java-mp/target/ai-classpath.txt").read_text().strip()
        path = os.pathsep.join([str(project), *map(str, jars), deps])
        subprocess.run(["javac", "-encoding", "UTF-8", "-proc:none", "-cp", path, source, runner], check=True)
        subprocess.run(["java", "-cp", path, "AccountTrial"], check=True)
        from check_templates import run_tests
        self.assertEqual(step["template"]["registry"], artifact)
        self.assertNotIn("template", initial["steps"][0])
        native = project / "native.txt"
        native.write_text("\n".join(map(str, jars[:-1])))
        mismatch = plan(ROOT, project, LocalSdk(native), "multi-account", {})
        self.assertNotIn("template", mismatch["steps"][0])
        self.assertTrue(any("WxMpMultiServices" in note for note in mismatch["notes"]))
        sdk = LocalSdk(cp)
        exported = compose(ROOT, ["multi-account"], local=sdk, maven_sdk="auto")
        self.assertEqual(exported["registry"], artifact)
        service, test, pom = exported["files"]
        self.assertIn(f"import com.binarywang.{package}.service.WxMpMultiServices;", test["content"])
        self.assertIn(f"import com.binarywang.{package}.service.WxMpMultiServices;", service["content"])
        self.assertNotIn(".switchover(", service["content"])
        self.assertIn(f"<artifactId>{artifact}</artifactId>", pom["content"])
        folder = project / "export"
        export_template(exported, folder)
        run_tests(folder, path.split(os.pathsep), reports=True)
        (folder / "target/junitreports").rename(folder / "target/surefire-reports")
        report = plan(ROOT, folder, sdk, "multi-account", {}, review=True)["steps"][0]["review"]
        self.assertEqual(report["business"]["anchor"], "getWxMpService")
        candidate, = report["testCandidates"]
        self.assertEqual([method["execution"]["status"] for method in candidate["methods"]], ["passed"] * 3)
        self.assertEqual(preflight(ROOT, sdk, "multi-account", "main")["status"], "compiled")
        single = {"artifact": "wx-java-mp-spring-boot-starter"}
        with patch.object(sdk, "artifacts", [single]):
          with self.assertRaisesRegex(ValueError, "单账号"):
            compose(ROOT, ["multi-account"], local=sdk)
        with patch.object(sdk, "artifacts", [*sdk.artifacts, single]):
          with self.assertRaisesRegex(ValueError, "单账号"):
            compose(ROOT, ["multi-account"], local=sdk)

  def test_tenant_login_preserves_native_and_solon_services(self):
    version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
    plugin = "wx-java-miniapp-multi-solon-plugin"
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      cp = project / "classpath.txt"
      jars = [ROOT / name / "target" / f"{name}-{version}.jar" for name in ("weixin-java-common", "weixin-java-miniapp")]
      build = project / "build.gradle"
      build.write_text("implementation 'org.noear:solon:3.2.0'")
      result = plan(ROOT, project, None, "多个小程序登录", {})
      self.assertEqual(result["dependencies"][0]["artifact"], plugin)
      for artifact, snippet in [("weixin-java-miniapp", "Map<String, WxMaService> services"),
                                (plugin, "com.binarywang.solon.wxjava.miniapp.service.WxMaMultiServices")]:
        if artifact == plugin:
          jars.append(ROOT / "solon-plugins" / plugin / "target" / f"{plugin}-{version}.jar")
        cp.write_text("\n".join(map(str, jars)))
        build.write_text(f"implementation 'com.github.binarywang:{artifact}:{version}'")
        local = LocalSdk(cp)
        query = "小程序登录并绑定手机号" if artifact == plugin else "多个小程序登录并绑定手机号"
        result = plan(ROOT, project, local, query, {}, verify=True)
        dep, = result["dependencies"]
        self.assertEqual((dep["artifact"], dep["action"]), (artifact, "reuse"))
        self.assertNotIn("configurationExample", dep)
        login, phone = result["steps"]
        self.assertEqual(login["scenario"], "multi-tenant")
        self.assertIn(snippet, login["examples"][0])
        self.assertNotIn("spring.starter", login["examples"][0])
        self.assertIn("WxMaConfigHolder.remove()", login["examples"][0])
        for step in (login, phone):
          self.assertEqual(step["preflight"]["status"], "compiled")
          self.assertEqual(step["template"]["status"], "review")
        self.assertEqual(preflight(ROOT, local, "multi-tenant")["status"], "compiled")

        self.run_tenant_flow(project, jars, login, phone, artifact == plugin)

  def run_tenant_flow(self, project, jars, login, phone, solon):
    output = project / ("solon" if solon else "native")
    output.mkdir()
    registry = ("com.binarywang.solon.wxjava.miniapp.service.WxMaMultiServicesImpl" if solon
                else "java.util.HashMap<String, cn.binarywang.wx.miniapp.api.WxMaService>")
    methods = "services::addWxMaService, services::getWxMaService" if solon else "services::put, services::get"
    runner = output / "TenantTrial.java"
    runner.write_text(f"""class TenantTrial {{
  public static void main(String[] args) throws Exception {{
    {registry} services = new {registry}();
    TenantFlowChecks.verifyFlow({methods}, (tenant, code) -> MultiTenant.login(services, tenant, code));
  }}
}}
""", encoding="utf-8")
    sources = [runner]
    for step in (login, phone):
      source = output / (step["scenario"] + ".java")
      source.write_text(step["examples"][0], encoding="utf-8")
      sources.append(source)
    examples = ROOT / "docs/ai/examples/miniapp-login"
    sources.extend([examples / "MultiTenantPhone.java", examples / "TenantFlowChecks.java"])
    dependencies = (ROOT / "weixin-java-miniapp/target/ai-classpath.txt").read_text().strip()
    cp = os.pathsep.join([str(output), *map(str, jars), dependencies])
    subprocess.run(["javac", "-encoding", "UTF-8", "-proc:none", "-cp", cp, "-d", output, *sources], check=True)
    subprocess.run(["java", "-cp", cp, "TenantTrial"], check=True)

  def test_multi_tenant_login_and_phone_share_one_account_mapping(self):
    starter = "wx-java-miniapp-multi-spring-boot-starter"
    for phrase in ("多个小程序登录并绑定手机号", "多租户 wx.login 后获取手机号", "多租户小程序一键登录并获取手机号",
                   "多个小程序登录成功后绑定手机号", "多租户 wx.login 成功后再调用 getPhoneNumber"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual(result, plan(ROOT, None, None, "login", {"entry": "multi-tenant-phone"}))
        self.assertEqual([s["scenario"] for s in result["steps"]], ["multi-tenant", "miniapp-phone"])
        dep, = result["dependencies"]
        self.assertEqual(dep["artifact"], starter)
        self.assertIn("  ma:", dep["configurationExample"])
        self.assertNotIn("  miniapp:", dep["configurationExample"])
        self.assertEqual(result["steps"][1]["template"]["status"], "review")
        checklist = handoff(result)["markdown"]
        for hint in ("detail.code", "租户", "AppID", "OpenID", "WxMaConfigHolder.remove()"):
          self.assertIn(hint, checklist)
    for phrase in ("多个小程序登录，无需绑定手机号", "多租户小程序登录成功后暂不绑定手机号"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], "multi-tenant")
    self.assertEqual(plan(ROOT, None, None, "多租户小程序登录后绑定手机号再发订阅消息", {})["status"], "question")
    with self.assertRaisesRegex(ValueError, "冲突"):
      plan(ROOT, None, None, "多个小程序登录并绑定手机号", {"entry": "miniapp-phone"})
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      build = project / "build.gradle"
      build.write_text(f"implementation 'com.github.binarywang:{starter}:4.8.7.B'")
      result = plan(ROOT, project, None, "多个小程序登录并绑定手机号", {}, review=True, with_snapshot=True)
      self.assertEqual(set(result["snapshot"]["scenarios"]), {"multi-tenant", "miniapp-phone"})
      dep, = result["dependencies"]
      self.assertEqual((dep["artifact"], dep["action"]), (starter, "reuse"))
      build.write_text(build.read_text().replace("-multi-", "-"))
      conflict = plan(ROOT, project, None, "多个小程序登录并绑定手机号", {})
      dep, = conflict["dependencies"]
      self.assertEqual(dep["action"], "review")
      self.assertNotIn("configurationExample", dep)
      self.assertTrue(all(step["template"]["status"] == "review" for step in conflict["steps"]))

  def test_multi_tenant_existing_login_only_needs_phone(self):
    starter = "wx-java-miniapp-multi-spring-boot-starter"
    for phrase in ("多个小程序已登录，只需要绑定手机号", "多租户小程序登录已接好，只获取手机号",
                   "多租户，已有小程序登录，只绑手机号", "多个小程序 getPhoneNumber", "多租户小程序获取手机号",
                   "已有 WxMaMultiServices，只需绑定手机号", "多租户已实现小程序登录，现在需要获取手机号",
                   "多租户已接入 wx.login，只需调用 getPhoneNumber"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase, {})
        self.assertEqual([s["scenario"] for s in result.get("steps", [])], ["miniapp-phone"])
        self.assertEqual(result, plan(ROOT, None, None, "login", {"entry": "multi-tenant-phone-only"}))
        dependency, = result["dependencies"]
        self.assertEqual(dependency["artifact"], starter)
        self.assertIn("  ma:", dependency["configurationExample"])
        step, = result["steps"]
        self.assertEqual(step["template"]["miniappMode"], "multi")
        self.assertIn("--miniapp-mode multi", handoff(result)["markdown"])
    for phrase in ("多个小程序登录还是获取手机号", "第三方平台代多个小程序获取手机号",
                   "多租户小程序已登录，获取手机号再发订阅消息", "多租户小程序手机号一键登录"):
      self.assertEqual(plan(ROOT, None, None, phrase, {})["status"], "question")
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "build.gradle").write_text(
        "implementation 'com.github.binarywang:wx-java-miniapp-spring-boot-starter:4.8.7.B'")
      conflict = plan(ROOT, project, None, "多租户小程序获取手机号", {})
      self.assertEqual(conflict["dependencies"][0]["action"], "review")
      template = conflict["steps"][0]["template"]
      self.assertEqual((template["starter"], template["status"]), (starter, "review"))

  def test_multi_tenant_template_is_isolated_from_single_account(self):
    starter = "wx-java-miniapp-multi-spring-boot-starter"
    export = compose(ROOT, ["multi-tenant"], maven_sdk="4.8.7.B")
    self.assertEqual(export["starter"], starter)
    files = {row["role"]: row["content"] for row in export["files"]}
    self.assertIn("<artifactId>" + starter + "</artifactId>", files["build"])
    self.assertNotIn("wx-java-miniapp-spring-boot-starter", files["build"])
    self.assertIn("WX_NORTH_APP_ID", files["config"])
    self.assertIn("WX_SOUTH_SECRET", files["config"])
    self.assertNotIn("miniapp:", files["config"])
    self.assertIn("WxMaMultiServices", files["service"])
    self.assertIn("WxMaConfigHolder.remove()", files["service"])
    self.assertIn('@RequestAttribute', files["controller"])
    for name in ("miniapp-login", "miniapp-subscribe"):
      with self.assertRaisesRegex(ValueError, "单账号"):
        compose(ROOT, [name, "multi-tenant"])
      with self.assertRaisesRegex(ValueError, "单账号"):
        compose(ROOT, ["multi-tenant", name], "config")
    mixed = compose(ROOT, ["multi-tenant", "mp-message"], maven_sdk="4.8.7.B")
    self.assertEqual(mixed["starters"], [starter, "wx-java-mp-spring-boot-starter"])
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "app"
      export_template(export, project)
      review = plan(ROOT, project, None, "multi-tenant", {}, review=True)["steps"][0]["review"]
      self.assertIn("starterTest", review)
      business, = review["testCandidates"]
      self.assertTrue(business["file"].endswith("/MultiTenantTest.java"))
      sdk = LocalSdk(fixture_classpath(Path(tmp)))
      sdk.artifacts.append({"artifact": starter, "version": sdk.artifacts[0]["version"]})
      with self.assertRaisesRegex(ValueError, "另一种小程序 Starter"):
        compose(ROOT, ["miniapp-login"], maven_sdk="auto", local=sdk)

  def test_multi_tenant_phone_export_uses_one_starter_in_either_order(self):
    pair = ["multi-tenant", "miniapp-phone"]
    starter = "wx-java-miniapp-multi-spring-boot-starter"
    for selection in (pair, pair[::-1], [*pair, "mp-message"]):
      with self.subTest(selection=selection):
        result = compose(ROOT, selection, maven_sdk="4.8.7.B", test_framework="junit5")
        self.assertEqual([s for s in result["starters"] if "miniapp" in s], [starter])
        files = {Path(row["path"]).name: row["content"] for row in result["files"]}
        self.assertEqual(files["pom.xml"].count("<artifactId>" + starter + "</artifactId>"), 1)
        self.assertNotIn("wx-java-miniapp-spring-boot-starter", files["pom.xml"])
        self.assertEqual(files["application-wxjava.yaml"].count("  ma:"), 1)
        self.assertNotIn("miniapp:", files["application-wxjava.yaml"])
        self.assertIn("WxMaMultiServices", files["MultiTenantPhoneService.java"])
        self.assertNotIn("MiniappPhoneService.java", files)
        self.assertIn("org.junit.jupiter", files["MultiTenantPhoneTest.java"])
        self.assertIn("org.junit.jupiter", files["MultiTenantLoginPhoneTest.java"])
        self.assertNotIn("MiniappLoginPhoneTest.java", files)
        self.assertIn("MultiTenantPhoneService.Bindings", files["WxJavaStarterTest.java"])
        self.assertNotIn("MiniappPhoneService", files["WxJavaStarterTest.java"])
        self.assertIn("verifiedIdentity", result["integration"]["miniapp-phone"])
    self.assertIn("MiniappPhoneService.java", compose(ROOT, ["miniapp-phone"], "service")["files"][0]["path"])
    for incompatible in ("miniapp-login", "miniapp-subscribe"):
      with self.assertRaisesRegex(ValueError, "单账号"):
        compose(ROOT, [*pair, incompatible])
    with tempfile.TemporaryDirectory() as tmp:
      with self.assertRaisesRegex(ValueError, "缺少多租户手机号模板"):
        compose(Path(tmp), pair, "config")
      sdk = LocalSdk(fixture_classpath(Path(tmp)))
      with self.assertRaisesRegex(ValueError, "另一种小程序 Starter"):
        compose(ROOT, pair, maven_sdk="auto", local=sdk)

  def test_existing_miniapp_account_mode_drives_login_planning(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      app = project / "app"
      app.mkdir()
      multi = "wx-java-miniapp-multi-spring-boot-starter"
      single = "wx-java-miniapp-spring-boot-starter"
      (project / "build.gradle").write_text(f"implementation 'com.github.binarywang:{single}:4.8.7.B'")
      gradle = app / "build.gradle"
      gradle.write_text(f"implementation 'com.github.binarywang:{multi}:4.8.7.B'")

      def choose(query, answers=None, sdk=None):
        return plan(ROOT, project, sdk, query, answers or {}, build="app/build.gradle", review=True,
                    with_snapshot=True, include_builds=["build.gradle"])

      auto = choose("小程序登录")
      self.assertEqual(auto["topic"], "multi-tenant")
      self.assertEqual(set(auto["snapshot"]["scenarios"]), {"multi-tenant"})
      step, = auto["steps"]
      self.assertEqual(step["template"]["starter"], multi)
      self.assertIn("getWxMaService", step["examples"][0])
      self.assertEqual(step["review"]["business"]["anchor"], "getWxMaService")
      self.assertIn("多账号", handoff(auto)["markdown"])
      phone, = choose("小程序登录已接好，只需要绑定手机号")["steps"]
      self.assertEqual(phone["scenario"], "miniapp-phone")
      self.assertEqual(phone["template"]["starter"], multi)
      self.assertEqual(phone["template"]["scenarios"], ["miniapp-phone"])
      self.assertEqual(phone["template"]["miniappMode"], "multi")
      self.assertIn("--miniapp-mode multi", phone["template"]["next"])
      for explicit in ("miniapp-login", "小程序登录，无需多账号", "单账号小程序登录"):
        result = choose(explicit)
        self.assertEqual(result["steps"][0]["scenario"], "miniapp-login")
        self.assertEqual(result["steps"][0]["template"]["status"], "review")
        self.assertIn("multi-tenant", handoff(result)["markdown"])
      combined = choose("小程序登录并绑定手机号")
      self.assertEqual([s["scenario"] for s in combined["steps"]], ["multi-tenant", "miniapp-phone"])
      self.assertEqual([d["artifact"] for d in combined["dependencies"]], [multi])
      self.assertEqual(combined["steps"][1]["template"]["status"], "review")
      self.assertEqual(combined["steps"][1]["template"]["starter"], multi)
      self.assertEqual(combined["steps"][1]["template"]["scenarios"], ["multi-tenant", "miniapp-phone"])
      self.assertIn("租户", handoff(combined)["markdown"])
      self.assertIn("WxMaConfigHolder.remove()", handoff(combined)["markdown"])
      self.assertEqual(choose("login", {"entry": "miniapp"})["steps"][0]["scenario"], "multi-tenant")
      pay = choose("payment", {"merchant": "direct", "channel": "miniapp", "refund": "no", "sharing": "no"})
      self.assertEqual([item["scenario"] for item in pay["steps"]], ["multi-tenant", "pay-jsapi", "pay-notify"])
      # An included build alone, competing wrappers or a contradictory classpath cannot select the tenant guide.
      main = plan(ROOT, project, None, "小程序登录", {}, build="build.gradle", include_builds=["app/build.gradle"])
      self.assertEqual(main["steps"][0]["scenario"], "miniapp-login")
      mixed = choose("小程序登录", sdk=LocalSdk(fixture_classpath(project)))
      self.assertEqual(mixed["steps"][0]["scenario"], "miniapp-login")
      self.assertEqual(mixed["dependencies"][0]["action"], "review")
      sdk = LocalSdk(fixture_classpath(project))
      sdk.artifacts = [a for a in sdk.artifacts if a["artifact"] != single]
      self.assertEqual(choose("小程序登录", sdk=sdk)["steps"][0]["scenario"], "miniapp-login")
      sdk.artifacts.append({"artifact": multi, "version": sdk.artifacts[0]["version"]})
      self.assertEqual(plan(ROOT, None, sdk, "小程序登录", {})["topic"], "multi-tenant")
      self.assertEqual(compose(ROOT, ["miniapp-phone"], local=sdk)["starter"], multi)
      phone_only = compose(ROOT, ["miniapp-phone"], local=sdk, maven_sdk="auto")
      self.assertEqual(phone_only, compose(ROOT, ["miniapp-phone"], miniapp_mode="multi",
                                           maven_sdk=sdk.artifacts[0]["version"]))
      with self.assertRaisesRegex(ValueError, "单账号"):
        compose(ROOT, ["miniapp-phone"], local=sdk, miniapp_mode="single")
      sdk.artifacts.append({"artifact": single, "version": sdk.artifacts[0]["version"]})
      with self.assertRaisesRegex(ValueError, "两种"):
        compose(ROOT, ["miniapp-phone"], local=sdk)
      sdk.artifacts.pop()
      sdk.missing = 1
      self.assertEqual(choose("小程序登录", sdk=sdk)["steps"][0]["scenario"], "miniapp-login")
      with self.assertRaisesRegex(ValueError, "补齐 classpath"):
        compose(ROOT, ["miniapp-phone"], local=sdk)
      self.assertEqual(preflight(ROOT, sdk, "miniapp-phone", "main")["status"], "blocked")

  def test_phone_only_multi_template_does_not_replace_existing_login(self):
    result = compose(ROOT, ["miniapp-phone"], miniapp_mode="multi", maven_sdk="4.8.7.B")
    self.assertEqual(result["starter"], "wx-java-miniapp-multi-spring-boot-starter")
    files = {Path(row["path"]).name: row["content"] for row in result["files"]}
    self.assertEqual(set(files), {"MultiTenantPhoneController.java", "MultiTenantPhoneService.java",
                                  "MultiTenantPhoneTest.java", "WxJavaStarterTest.java",
                                  "application-wxjava.yaml", "pom.xml"})
    self.assertIn("MultiTenantPhoneService.Bindings", files["WxJavaStarterTest.java"])
    self.assertNotIn("MultiTenantService", "".join(files.values()))
    self.assertNotIn("/wechat/miniapp/login", "".join(files.values()))
    self.assertEqual(compose(ROOT, ["miniapp-phone"], miniapp_mode="single"), compose(ROOT, ["miniapp-phone"]))
    for selection, mode in ((["miniapp-phone", "multi-tenant"], "single"), (["miniapp-phone"], "unknown"),
                            (["miniapp-login", "miniapp-phone"], "multi"), (["mp-message"], "multi")):
      with self.subTest(selection=selection, mode=mode), self.assertRaises(ValueError):
        compose(ROOT, selection, miniapp_mode=mode)

  def test_account_routing_with_older_catalogs(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      target = root / "docs/ai/capabilities.json"
      target.parent.mkdir(parents=True)
      data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      data["clarifications"] = [group for group in data["clarifications"] if "多租户" not in group["aliases"]]
      for row in data["capabilities"]:
        if row["id"] == "multi-tenant":
          row["aliases"] = ["多租户"]
      target.write_text(json.dumps(data))
      self.assertEqual(plan(root, None, None, "多租户", {}), guide(ROOT, "account-mode", {}))
      data["capabilities"] = [row for row in data["capabilities"] if row["id"] != "multi-tenant"]
      target.write_text(json.dumps(data))
      with self.assertRaisesRegex(ValueError, "多账号指南"):
        plan(root, None, None, "多个小程序登录", {})
      (target.parent / "configuration.md").write_bytes((ROOT / "docs/ai/configuration.md").read_bytes())
      sdk = LocalSdk(fixture_classpath(root))
      sdk.artifacts = [dict(artifact="wx-java-miniapp-multi-spring-boot-starter", version="4.8.0")]
      with self.assertRaisesRegex(ValueError, "多租户登录指南"):
        plan(root, None, sdk, "小程序登录", {})

  def test_miniapp_login_and_phone_share_one_module(self):
    answers = {"entry": "miniapp-phone"}
    for phrase in ("小程序通过 code 获取 OpenID 后绑定手机号", "微信小程序一键登录并获取手机号", "小程序登录并绑定手机号", "小程序登录和手机号授权",
                   "小程序登录后获取用户手机号", "先 wx.login 再 getPhoneNumber", "小程序静默登录后绑定手机号码",
                   "小程序登录成功后绑定手机号", "小程序登录完成后获取手机号", "小程序登录成功，再绑定手机号",
                   "小程序登录后不强制绑定手机号，但支持用户主动绑定手机号"):
      with self.subTest(phrase=phrase):
        result = plan(ROOT, None, None, phrase + " private-text", {})
        self.assertEqual(result["topic"], "login")
        self.assertEqual([s["scenario"] for s in result["steps"]], ["miniapp-login", "miniapp-phone"])
        self.assertEqual([d["artifact"] for d in result["dependencies"]], ["weixin-java-miniapp"])
        self.assertNotIn("private-text", json.dumps(result))
        self.assertIn("detail.code", " ".join(result["notes"]))
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "pom.xml").write_text("<project/>")
      def review(topic, selected):
        return plan(ROOT, root, None, topic, selected, review=True, with_snapshot=True)

      combined = review("小程序登录并获取手机号", {})
      self.assertEqual(combined, review("login", answers))
      self.assertEqual(set(combined["snapshot"]["scenarios"]), {"miniapp-login", "miniapp-phone"})
      markdown = handoff(combined)["markdown"]
      self.assertIn("detail.code", markdown)
      self.assertIn("登录到手机号绑定", markdown)
      self.assertNotIn("回调到消息发送", markdown)
      flow = combined["steps"][0]["review"]["flowTest"]
      self.assertEqual((flow["fixture"], flow["expectedMethods"]), ("missing", 4))
      self.assertNotIn("flowTest", combined["steps"][1]["review"])
      self.assertNotIn("flowTest", review("miniapp-phone", {})["steps"][0]["review"])
    with self.assertRaisesRegex(ValueError, "冲突"):
      plan(ROOT, None, None, "小程序登录并绑定手机号", {"entry": "wechat"})
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "docs/ai").mkdir(parents=True)
      data = json.loads((ROOT / "docs/ai/capabilities.json").read_text())
      data["capabilities"] = [r for r in data["capabilities"] if r["id"] != "miniapp-phone"]
      (root / "docs/ai/capabilities.json").write_text(json.dumps(data))
      with self.assertRaisesRegex(ValueError, "未匹配完整"):
        plan(root, None, None, "小程序登录并绑定手机号", {})
      with self.assertRaisesRegex(ValueError, "手机号指南"):
        plan(root, None, None, "小程序手机号一键登录", {"entry": "miniapp-phone-only"})
      with self.assertRaisesRegex(ValueError, "未匹配完整"):
        plan(root, None, None, "多个小程序登录并绑定手机号", {})
      with self.assertRaisesRegex(ValueError, "手机号指南"):
        plan(root, None, None, "多租户小程序获取手机号", {})

  def test_phone_login_clarification_preserves_account_mode(self):
    for phrase, prefix, login in (("小程序手机号一键登录", "miniapp", "miniapp-login"),
                                  ("多个微信小程序用手机号登录", "multi-tenant", "multi-tenant"),
                                  ("多租户小程序手机号登录", "multi-tenant", "multi-tenant")):
      with self.subTest(phrase=phrase):
        question = plan(ROOT, None, None, phrase, {})
        self.assertEqual(question["id"], "entry")
        self.assertEqual(set(question["choices"]), {prefix + "-phone", prefix + "-phone-only"})
        for choice in question["choices"]:
          answer = {"entry": choice}
          result = plan(ROOT, None, None, phrase, answer)
          self.assertEqual(result, plan(ROOT, None, None, "login", answer))
          expected = ["miniapp-phone"] if choice.endswith("-only") else [login, "miniapp-phone"]
          self.assertEqual([step["scenario"] for step in result["steps"]], expected)
          template = result["steps"][-1]["template"]
          if choice == "miniapp-phone-only":
            self.assertEqual(template["path"], "templates/miniapp-phone")
            self.assertNotIn("miniappMode", template)
          else:
            self.assertEqual(template["scenarios"], expected)
          if prefix == "multi-tenant":
            self.assertEqual(result["dependencies"][0]["artifact"], "wx-java-miniapp-multi-spring-boot-starter")
            if choice.endswith("-only"):
              self.assertEqual(template["miniappMode"], "multi")
        with self.assertRaisesRegex(ValueError, "冲突"):
          plan(ROOT, None, None, phrase, {"entry": "wechat"})

  def test_miniapp_identity_requests_respect_existing_login(self):
    for phrase in ("小程序登录已接好，只需要绑定手机号", "小程序用户已登录，获取手机号", "小程序获取用户手机号",
                   "小程序获取电话号码", "已有小程序登录，只接手机号授权",
                   "我们已经实现小程序登录，现在需要获取手机号", "已完成微信小程序登录，只要绑定手机号",
                   "已接入 wx.login，再调用 getPhoneNumber", "小程序不要重复登录，只需要绑定手机号",
                   "无需重复接入小程序登录，只需要绑定手机号"):
      with self.subTest(phrase=phrase):
        self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], "miniapp-phone")
    for phrase in ("小程序一键登录", "小程序静默登录", "小程序用 code 换 OpenID", "小程序登录，不需要获取手机号",
                   "小程序用 code 获取 OpenID", "小程序换取 OpenID", "小程序后端通过登录码获取用户 OpenID",
                   "小程序登录后不绑定手机号", "小程序登录后暂不获取用户手机号", "小程序登录后不要调用 getPhoneNumber",
                   "小程序登录成功后先不接手机号授权", "小程序登录，无需再获取手机号码",
                   "小程序登录后不调用 getPhoneNumber 获取手机号"):
      with self.subTest(phrase=phrase):
        self.assertEqual(plan(ROOT, None, None, phrase, {})["topic"], "miniapp-login")
    for phrase in ("小程序登录还是获取手机号", "小程序登录和获取手机号再发订阅消息", "小程序手机号一键登录",
                   "小程序登录成功后绑定手机号还是发订阅消息", "小程序登录后绑定手机号还是只登录"):
      with self.subTest(phrase=phrase):
        self.assertNotIn("steps", plan(ROOT, None, None, phrase, {}))

  def test_local(self):
    self.assertEqual(types("[[ILjava/lang/String;[B"), ["int[][]", "java.lang.String", "byte[]"])
    with tempfile.TemporaryDirectory() as tmp:
      path = fixture_classpath(Path(tmp))
      sdk = LocalSdk(path)
      self.assertEqual(len(sdk.report()["dependencies"]), 2)
      self.assertTrue(sdk.check("WxMaUserService", "getPhoneNumber", ["java.lang.String"] * 2)["available"])
      self.assertFalse(sdk.check("WxMaUserService", "getPhoneNumber", ["int"])["available"])
      rows = sdk.keys(["wx.miniapp.appid", "wx.miniapp.unknown"])["keys"]
      self.assertTrue(rows[0]["sources"])
      self.assertFalse(rows[1]["sources"])

  def test_preflight(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      path = fixture_classpath(folder)
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      common = ROOT / "weixin-java-common/target" / f"weixin-java-common-{version}.jar"
      path.write_text(path.read_text() + "\n" + str(common))
      sdk = LocalSdk(path)
      self.assertEqual(preflight(ROOT, sdk, "miniapp-phone")["status"], "compiled")
      with self.assertRaisesRegex(ValueError, "预检模板"):
        preflight(ROOT, sdk, "miniapp-phone", miniapp_mode="single")
      with self.assertRaisesRegex(ValueError, "实际小程序 Starter"):
        preflight(ROOT, sdk, "miniapp-phone", "main", miniapp_mode="multi")
      redis = preflight(ROOT, sdk, "shared-redis", "main")
      self.assertEqual(redis["status"], "failed")
      self.assertNotIn("Spring MVC", redis["next"])
      for part in ("main", "all"):
        report = preflight(ROOT, sdk, "miniapp-login", part)
        self.assertEqual(report["status"], "failed")
        self.assertEqual(report["template"], part)
        self.assertIn(report["diagnostics"][0]["file"], {"MiniappLoginController.java", "MiniappLoginService.java",
                                                        "MiniappLoginTest.java"})
        self.assertNotIn(tmp, json.dumps(report))
      with self.assertRaises(ValueError):
        preflight(ROOT, sdk, "../configuration")
      with patch("preflight.shutil.which", return_value=None):
        self.assertEqual(preflight(ROOT, sdk, "miniapp-login")["status"], "blocked")
      docs = folder / "docs/ai/scenarios"
      docs.mkdir(parents=True)
      page = docs / "sample.md"
      page.write_text("# Test\n```java\nclass Sample {\n  MissingType value;\n}\n```\n")
      report = preflight(folder, sdk, "sample")
      self.assertEqual(report["status"], "failed")
      self.assertEqual(report["diagnostics"][0]["line"], 4)
      self.assertNotIn(tmp, json.dumps(report))
      self.assertNotIn("MissingType", json.dumps(report))
      path.write_text(path.read_text() + "\nmissing.jar")
      self.assertEqual(preflight(ROOT, LocalSdk(path), "miniapp-login")["status"], "blocked")

  def test_combined_preflight_matches_export(self):
    scenarios = ["miniapp-login", "pay-jsapi", "pay-notify"]
    with tempfile.TemporaryDirectory() as tmp:
      sdk = LocalSdk(fixture_classpath(Path(tmp)))
      with patch("preflight._compile", side_effect=lambda sdk, sources, report, mode: report) as compiler:
        for mode in ("main", "all"):
          framework = "junit5" if mode == "all" else None
          result = preflight(ROOT, sdk, scenarios[0], mode, test_framework=framework,
                             include_scenarios=scenarios[1:])
          self.assertEqual(result["scenarios"], scenarios)
          self.assertEqual(result["scenario"], scenarios[0])
          export = compose(ROOT, scenarios, test_framework=framework)
          roles = {"controller", "service", "test"} if framework else {"controller", "service"}
          expected = {Path(row["path"]).name: (row["content"], 0)
                      for row in export["files"] if row["role"] in roles}
          self.assertEqual(compiler.call_args.args[1], expected)
        self.assertEqual(compiler.call_count, 2)
        for mode, extra in (("", "pay-jsapi"), ("main", "miniapp-login"), ("all", "shared-redis"),
                            ("main", "../configuration")):
          with self.assertRaises(ValueError):
            preflight(ROOT, sdk, "miniapp-login", mode, include_scenarios=[extra])
        self.assertEqual(compiler.call_count, 2)

  def test_plan_catalog(self):
    catalog = json.loads((ROOT / "docs/ai/capabilities.json").read_text(encoding="utf-8"))
    for item in catalog["capabilities"]:
      result = plan(ROOT, None, None, item["id"], {})
      step = result["steps"][0]
      self.assertTrue(any(targets(step["examples"]).values()), item["id"])
      self.assertTrue(step["acceptance"] and step["examples"], item["id"])
      name = item["id"]
      self.assertEqual(step["template"]["path"], "templates/" + name)
      for framework in ("testng", "junit5"):
        with self.subTest(scenario=name, framework=framework):
          export = compose(ROOT, [name], test_framework=framework, maven_sdk="4.8.7.B", java_package="com.shop.wechat")
          paths = [row["path"] for row in export["files"]]
          self.assertEqual(len(paths), len(set(paths)))
          self.assertTrue({"service", "test", "build"} <= {row["role"] for row in export["files"]})
          for row in export["files"]:
            if row["path"].endswith(".java"):
              self.assertNotIn("example.wxjava", row["content"])
      self.assertEqual(step["preflight"]["status"], "unchecked")
      self.assertEqual(result["status"], "review")
    self.assertEqual(plan(ROOT, None, None, "payment", {})["id"], "merchant")
    partner = plan(ROOT, None, None, "payment", {"merchant": "partner"})
    self.assertTrue(partner["notes"])
    self.assertFalse(partner["scenarios"])

  def test_catalog_starter_placeholders(self):
    """Compare the rendered checklist with the YAML, then miswire each single-account example."""
    catalog = json.loads((ROOT / "docs/ai/capabilities.json").read_text(encoding="utf-8"))
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "build.gradle").write_text("plugins { id 'org.springframework.boot' version '2.5.15' }")
      config = project / "application.yaml"
      for item in catalog["capabilities"]:
        name = item["id"]
        with self.subTest(scenario=name):
          config.write_text("")
          result = plan(ROOT, project, None, name, {})
          dep, = result["dependencies"]
          markdown = handoff(result, env_checklist=True)["markdown"]
          rows = re.findall(r"(?m)^\| `([^`]+)` \| `(WX_\w+)` \| (需提供|可省略) \|$", markdown)
          if name == "website-login":
            self.assertNotIn("configurationExample", dep)
            example = result["steps"][0]["template"]["configurationExample"]
            self.assertEqual(example, compose(ROOT, [name], "config")["files"][0]["content"])
            self.assertEqual(rows, [("wx.website." + key, "WX_WEBSITE_" + var, "需提供")
                                    for key, var in (("app-id", "APP_ID"), ("secret", "SECRET"), ("callback", "CALLBACK"))])
            continue
          if name in ("multi-account", "shared-redis", "http-proxy"):
            self.assertFalse(rows)
            continue
          example = dep["configurationExample"]
          # Extract the literal placeholders independently of the production configuration parser.
          pattern = r"\$\{(WX_\w+)(:?)\}"
          variables = re.findall(pattern, example)
          self.assertTrue(variables)
          self.assertCountEqual([(var, usage) for _, var, usage in rows],
                                [(var, "可省略" if colon else "需提供") for var, colon in variables])
          if name in TEMPLATES:
            exported = compose(ROOT, [name], "config")["files"][0]["content"]
            self.assertCountEqual(re.findall(pattern, exported), variables)
          if name == "multi-tenant":
            self.assertTrue(all(key.startswith("wx.ma.apps.{account}.") for key, _, _ in rows))
            continue
          for key, var, usage in rows:
            self.assertTrue(key.startswith("wx." + item["module"] + "."))
            placeholder = "${" + var + (":}" if usage == "可省略" else "}")
            self.assertIn("    " + key.split(".")[-1] + ": " + placeholder, example.splitlines())
          config.write_text(example)
          correct = plan(ROOT, project, None, name, {}, review=True)["steps"][0]["review"]
          self.assertFalse(correct.get("configurationChecks"))
          self.assertTrue(all(row["location"] for row in correct["configuration"]))
          required = [(key, var) for key, var, usage in rows if usage == "需提供"]
          if len(required) < 2:
            continue
          names = [var for _, var in required]
          rotated = dict(zip(names, names[1:] + names[:1]))
          config.write_text(re.sub(pattern, lambda m: "${" + rotated[m[1]] + "}" if not m[2] else m[0], example))
          broken = plan(ROOT, project, None, name, {}, review=True)["steps"][0]["review"]
          self.assertCountEqual([check["key"] for check in broken.get("configurationChecks", [])],
                                [key for key, _ in required])

  def test_runtime_only_sdk_does_not_trigger_reuse(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      for name, declaration in [
          ("pom.xml", "<project><dependencies><dependency><groupId>com.github.binarywang</groupId>"
                      "<artifactId>weixin-java-pay</artifactId><scope>runtime</scope>"
                      "</dependency></dependencies></project>"),
          ("build.gradle.kts", 'dependencies { runtimeOnly("com.github.binarywang:weixin-java-pay:4.8.0") }')]:
        with self.subTest(build=name):
          path = project / name
          path.write_text(declaration)
          result = plan(ROOT, project, None, "pay-refund", {})
          path.unlink()
          dep = result["dependencies"][0]
          self.assertNotEqual(dep["action"], "reuse")
          self.assertFalse(dep["existing"])
          self.assertTrue(any("主代码编译" in note for note in result["notes"]))

  def test_compile_only_sdk_keeps_version_but_requires_runtime_confirmation(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      for name, declaration in [
          ("pom.xml", "<project><dependencies><dependency><groupId>com.github.binarywang</groupId>"
                      "<artifactId>weixin-java-pay</artifactId><version>4.8.0</version><scope>provided</scope>"
                      "</dependency></dependencies></project>"),
          ("build.gradle", "dependencies { compileOnly 'com.github.binarywang:weixin-java-pay:4.8.0' }"),
          ("build.gradle.kts", 'dependencies { compileOnlyApi("com.github.binarywang:weixin-java-pay:4.8.0") }')]:
        with self.subTest(build=name):
          path = project / name
          path.write_text(declaration)
          result = plan(ROOT, project, None, "pay-order-query", {})
          unrelated = plan(ROOT, project, None, "miniapp-login", {})
          path.unlink()
          dep, = result["dependencies"]
          self.assertEqual((dep["action"], dep["existing"]), ("reuse", ["weixin-java-pay"]))
          self.assertEqual(result["project"]["dependencies"][0]["version"], "4.8.0")
          finding, = result["project"]["findings"]
          self.assertEqual((finding["code"], finding["detail"]), ("compile_only_dependency", "weixin-java-pay"))
          self.assertIn("运行时类路径", handoff(result)["markdown"])
          self.assertNotIn("运行时类路径", handoff(unrelated)["markdown"])

  def test_handoff_reports_conflicting_runtime_request_with_a_compile_classpath(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      sdk = LocalSdk(fixture_classpath(project))
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      (project / "build.gradle").write_text(f"""dependencies {{
        runtimeOnly 'com.github.binarywang:weixin-java-miniapp:4.1.0'
        compileOnly 'com.github.binarywang:weixin-java-miniapp:{version}'
      }}""")
      result = plan(ROOT, project, sdk, "miniapp-login", {})
      self.assertEqual(result["status"], "review")
      text = handoff(result)["markdown"]
      self.assertIn("compileClasspath", text)
      self.assertIn("runtimeClasspath", text)
      self.assertIn("weixin-java-miniapp", text)

  def test_handoff_environment_uses_only_available_guide_placeholders(self):
    native = plan(ROOT, None, None, "miniapp-login", {})
    text = handoff(native, env_checklist=True)["markdown"]
    self.assertNotIn("WX_MA_APP_ID", text)
    self.assertIn("未找到", text)
    multi = plan(ROOT, None, None, "multi-tenant", {})
    text = handoff(multi, env_checklist=True)["markdown"]
    for account in ("NORTH", "SOUTH"):
      self.assertIn(f"`wx.ma.apps.{{account}}.app-secret` | `WX_{account}_SECRET`", text)
    self.assertNotIn("wx.ma.apps.north", text)
    with tempfile.TemporaryDirectory() as tmp:
      sdk = LocalSdk(fixture_classpath(Path(tmp)))
      sdk.properties.clear()
      unconfirmed = plan(ROOT, None, sdk, "miniapp-login", {})
      self.assertNotIn("WX_MA_SECRET", handoff(unconfirmed, env_checklist=True)["markdown"])

  def test_handoff_distinguishes_host_and_template_wiring(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      for artifact, topic, hint in [
          ("wx-java-miniapp-multi-spring-boot-starter", "miniapp-login", "多账号映射"),
          ("weixin-java-pay", "pay-refund", "原生 SDK"),
          ("wx-java-miniapp-solon-plugin", "miniapp-login", "Solon")]:
        with self.subTest(artifact=artifact):
          (project / "build.gradle").write_text(f"implementation 'com.github.binarywang:{artifact}:4.8.0'")
          result = plan(ROOT, project, None, topic, {})
          self.assertEqual(result["steps"][0]["template"]["status"], "review")
          text = handoff(result)["markdown"]
          self.assertIn(hint, text)
          self.assertIn("模板待核对", text)
          self.assertNotIn("采用 Spring MVC 模板", text)
          self.assertNotIn("Refunds", text)

  def test_standalone_client_is_not_a_required_project_setting(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      for scenario, module in (("miniapp-login", "miniapp"), ("mp-message", "mp"), ("store-order", "store")):
        with self.subTest(scenario=scenario):
          config = compose(ROOT, [scenario], "config")["files"][0]["content"]
          self.assertIn("    config-storage:\n      http-client-type: HttpClient\n", config)
          (project / "build.gradle").write_text(
            f"implementation 'com.github.binarywang:wx-java-{module}-spring-boot-starter:4.8.7.B'")
          client = "HttpComponents" if module == "store" else "OkHttp"
          (project / "application.properties").write_text(f"wx.{module}.config-storage.http-client-type={client}")
          dependency, = plan(ROOT, project, None, scenario, {})["dependencies"]
          self.assertNotIn("config-storage", dependency["configurationExample"])
          self.assertIn(f"wx.{module}.config-storage.http-client-type", dependency["configurationReview"])

  def test_verified_login_checks_runtime_classes_and_repair(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      (root / "build.gradle").write_text(
        f"implementation 'com.github.binarywang:wx-java-miniapp-spring-boot-starter:{version}'")
      cp = fixture_classpath(root)
      jars = (ROOT / "weixin-java-miniapp/target/ai-classpath.txt").read_text().strip().split(os.pathsep)
      extra = [p for p in jars if Path(p).name.startswith(("httpclient-4.", "httpcore-4.", "httpmime-4."))]
      extra.append(str(ROOT / f"weixin-java-common/target/weixin-java-common-{version}.jar"))
      with cp.open("a") as out:
        out.write("\n" + "\n".join(extra))
      sdk = LocalSdk(cp)
      def run(baseline=None):
        return plan(ROOT, root, sdk, "miniapp-login", {}, verify=True, review=True, with_snapshot=True,
                    baseline=baseline)

      config = root / "application.yml"
      config.write_text("wx:\n  miniapp:\n    appid: do-not-print\n    secret: do-not-print\n")
      report = run()
      self.assertEqual(report["steps"][0]["preflight"]["status"], "compiled")
      self.assertEqual(report["steps"][0]["template"]["status"], "review")
      self.assertIn("Starter 启动", report["steps"][0]["template"]["next"])
      client = report["dependencies"][0]["httpClient"]
      self.assertEqual((client["source"], client["status"]), ("starterDefault", "missingClasses"))
      self.assertIn("org.apache.hc.core5.http.HttpEntity", client["missingClasses"])
      self.assertIn("wx.miniapp.config-storage.http-client-type=HttpClient", handoff(report)["markdown"])
      self.assertNotIn("do-not-print", json.dumps(report))
      self.assertEqual(report["snapshot"]["scenarios"]["miniapp-login"]["gaps"]["httpClient"], 1)
      config.write_text(config.read_text() + "    config-storage:\n      http-client-type: 'HttpClient' # 4.x\n")
      fixed = run(report["snapshot"])
      self.assertEqual(fixed["steps"][0]["template"]["status"], "candidate")
      client = fixed["dependencies"][0]["httpClient"]
      self.assertEqual((client["source"], client["status"]), ("project", "classesFound"))
      self.assertIn("httpClient", [item["metric"] for item in fixed["incremental"]["improvements"]])
      complete = sdk
      cp.write_text("\n".join(path for path in sdk.jars if "spring-boot-starter" not in path))
      sdk = LocalSdk(cp)
      partial = run(fixed["snapshot"])
      self.assertIn("httpClient", [item["metric"] for item in partial["incremental"]["regressions"]])
      sdk = complete
      config.unlink()
      self.assertIn("httpClient", [item["metric"] for item in run(fixed["snapshot"])["incremental"]["regressions"]])

  def test_http_client_ambiguous_overrides_and_classpath_evidence(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "pom.xml").write_text("<project/>")
      cp = fixture_classpath(root)
      jars = (ROOT / "weixin-java-miniapp/target/ai-classpath.txt").read_text().strip().split(os.pathsep)
      five = [p for p in jars if Path(p).name.startswith(("httpclient5-", "httpcore5-"))]
      cp.write_text(cp.read_text() + "\n" + "\n".join(five))
      sdk = LocalSdk(cp)
      def check():
        result = plan(ROOT, root, sdk, "miniapp-login", {})
        self.assertNotIn("private-value", json.dumps(result))
        return result["dependencies"][0]["httpClient"]

      (root / "src/test").mkdir(parents=True)
      (root / "src/test/application.properties").write_text("wx.miniapp.config-storage.http-client-type=JoddHttp")
      self.assertEqual(check()["status"], "classesFound")
      config = root / "application.properties"
      config.write_text("wx.miniapp.configStorage.httpClientType=${private-value}\n")
      self.assertEqual(check()["status"], "review")
      config.write_text("wx.miniapp.configStorage.httpClientType=OkHttp\n")
      self.assertIn("okhttp3.OkHttpClient", check()["missingClasses"])
      (root / "application-prod.yml").write_text("wx.miniapp.config-storage.http-client-type: HttpComponents\n")
      self.assertEqual(check()["status"], "review")
      config.unlink()
      self.assertEqual(check()["source"], "profile")
      (root / "application-prod.yml").write_text("wx.miniapp.config-storage.http-client-type:\n  private-value\n")
      self.assertEqual(check()["status"], "review")
      (root / "application-prod.yml").unlink()
      config.write_text("spring.config.activate.on-profile=private-value\n"
                        "wx.miniapp.configStorage.httpClientType=HttpComponents\n")
      self.assertEqual(check()["source"], "profile")
      config.unlink()
      duplicate = root / "duplicate.jar"
      with ZipFile(duplicate, "w") as jar:
        jar.writestr("org/apache/hc/core5/http/HttpEntity.class", b"")
      cp.write_text(cp.read_text() + "\n" + str(duplicate))
      sdk = LocalSdk(cp)
      self.assertEqual(check()["status"], "review")
      sdk = LocalSdk(fixture_classpath(root))
      sdk.javap = None
      self.assertEqual(check()["status"], "review")

  def test_routes_match_every_controller_template(self):
    controllers = list((ROOT / "docs/ai/templates").glob("*/*Controller.java"))
    self.assertEqual(len(controllers), len(TEMPLATES) + 1)
    for path in controllers:
      source = path.read_text()
      with self.subTest(controller=path.stem):
        expected = [(verb.upper(), route) for verb, route in
                    re.findall(r'@(Get|Post)Mapping\((?:value\s*=\s*)?"([^"]+)"(?:,\s*produces = "application/json")?\)', source)]
        self.assertTrue(expected)
        self.assertEqual([(verb, route) for verb, route, _ in routes(source)], expected)

  def test_route_checks_find_renamed_handlers_in_selected_modules(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      source = """package shop;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping(path = {"/other", "/wechat/pay/"})
class Checkout {
  // @PostMapping("/orders/{id}/jsapi")
  @GetMapping("/orders/{id}/jsapi") void wrongVerb() {}
  @RequestMapping(
    value = {"orders/{internalId}/jsapi", "orders/{second}/jsapi"},
    headers = "private-marker", method = {RequestMethod.POST, RequestMethod.PUT})
  void issue() {}
  @PostMapping(PREFIX + "/orders/{id}/jsapi") void dynamic() {}
  @PostMapping("/orders/{id}/app") void wrongChannel() {}
  class Nested { @PostMapping("/orders/{id}/jsapi") void nested() {} }
}
"""
      for name in ("app", "lib", "other"):
        (root / name).mkdir()
        (root / name / "pom.xml").write_text("<project/>")
      for folder in ("app/src/test/java", "lib/src/main/java", "other/src/main/java"):
        path = root / folder / "shop/Checkout.java"
        path.parent.mkdir(parents=True)
        path.write_text(source)
      def choose(included):
        return plan(ROOT, root, None, "pay-jsapi", {}, build="app/pom.xml", include_builds=included)
      self.assertNotIn("routeChecks", choose([])["steps"][0]["template"])
      result = choose(["lib/pom.xml"])
      template = result["steps"][0]["template"]
      self.assertNotIn("mergeChecks", template)
      self.assertEqual(template["routeChecks"], [
        {"method": "POST", "path": "/wechat/pay/orders/{orderNo}/jsapi", "count": 1,
         "matches": [{"file": "lib/src/main/java/shop/Checkout.java", "line": 8}]}])
      text = handoff(result)["markdown"]
      self.assertIn("POST /wechat/pay/orders/{orderNo}/jsapi", text)
      self.assertNotIn("Checkout.java", text)
      for marker in ("private-marker", "internalId", "second}"):
        self.assertNotIn(marker, json.dumps(result) + text)

  def test_route_checks_distinguish_verbs_and_limit_locations(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      src = root / "src/main/java/shop"
      src.mkdir(parents=True)
      (root / "build.gradle").touch()
      source = """@org.springframework.stereotype.Controller
class Webhook {
  @org.springframework.web.bind.annotation.RequestMapping("/wechat/mp/message")
  void receive() {}
}
"""
      for i in range(6):
        (src / f"Webhook{i}.java").write_text(source.replace("Webhook", f"Webhook{i}"))
      result = plan(ROOT, root, None, "mp-message", {}, review=True)
      checks = result["steps"][0]["template"]["routeChecks"]
      self.assertEqual([(row["method"], row["count"], len(row["matches"])) for row in checks],
                       [("GET", 6, 5), ("POST", 6, 5)])

  def test_route_changes_expire_related_reports_even_after_path_changes(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      app = root / "app"
      export_template(compose(ROOT, ["pay-notify", "miniapp-subscribe"], maven_sdk="4.8.7.B"), app)
      src = app / "src/main/java/example/wxjava"
      controller = src / "PayNotifyController.java"
      controller.write_text(controller.read_text().replace('"/wechat/pay/notify"', 'shared.Paths.PAY'))
      paths = root / "lib/src/main/java/shared/Paths.java"
      paths.parent.mkdir(parents=True)
      (root / "lib/pom.xml").write_text("<project/>")
      code = 'package shared; public class Paths { public static final String PAY = "/wechat/pay/notify"; }'
      paths.write_text(code)
      reports = app / "target/surefire-reports"
      reports.mkdir(parents=True)
      xml = reports / "TEST-Suite.xml"
      rows = []
      for test in (app / "src/test/java").rglob("*.java"):
        package = re.search(r"package ([\w.]+);", test.read_text())[1]
        for method in re.findall(r"@Test\s+public void (\w+)\(", test.read_text()):
          rows.append(f'<testcase classname="{package}.{test.stem}" name="{method}"/>')
      xml.write_text("<testsuite>" + "".join(rows) + "</testsuite>")
      stamp = xml.stat().st_mtime_ns + 1000000000

      def check(expected):
        result = plan(ROOT, root, None, "处理支付回调后发送小程序订阅消息", {}, review=True,
                      build="app/pom.xml", include_builds=["lib/pom.xml"], with_snapshot=True)
        payment, delivery = result["steps"]
        for step in (payment, delivery):
          self.assertEqual(step["review"]["starterTest"]["execution"]["status"], expected)
        self.assertEqual(payment["review"]["flowTest"]["execution"]["status"], expected)
        for step, status, filename in ((payment, expected, "/PayNotifyTest.java"),
                                       (delivery, "passed", "/MiniappSubscribeTest.java")):
          test, = [t for t in step["review"]["testCandidates"] if t["file"].endswith(filename)]
          self.assertEqual(test["execution"]["status"], status)
          self.assertEqual({m["execution"]["status"] for m in test["methods"]}, {status})
        self.assertEqual(result["snapshot"]["scenarios"]["pay-notify"]["evidence"]["flowMethodsPassed"],
                         4 if expected == "passed" else 0)
        return payment["template"]

      self.assertIn("routeChecks", check("passed"))
      other = src / "Unrelated.java"
      other.write_text('import org.springframework.web.bind.annotation.*; @RestController class Unrelated {'
                       '@GetMapping("/health") void health() {} }')
      os.utime(other, ns=(stamp, stamp))
      check("passed")
      os.utime(paths, ns=(stamp, stamp))
      self.assertIn("routeChecks", check("stale"))
      paths.write_text(code.replace("/pay/", "/other/"))
      os.utime(paths, ns=(stamp, stamp))
      self.assertNotIn("routeChecks", check("stale"))
      os.utime(xml, ns=(stamp, stamp))
      check("passed")

  def test_renamed_controller_keeps_report_dependency_after_route_change(self):
    with tempfile.TemporaryDirectory() as tmp:
      app = Path(tmp) / "app"
      export_template(compose(ROOT, ["pay-notify"], maven_sdk="4.8.7.B"), app)
      src = app / "src/main/java/example/wxjava"
      controller = (src / "PayNotifyController.java").rename(src / "BillingEvents.java")
      code = controller.read_text().replace("PayNotifyController", "BillingEvents")
      controller.write_text(code.replace('"/wechat/pay/notify"', 'Paths.PAY'))
      paths = src / "Paths.java"
      paths.write_text('package example.wxjava; class Paths { static final String PAY = "/wechat/pay/notify"; }')
      folder = app / "target/surefire-reports"
      folder.mkdir(parents=True)
      xml = folder / "TEST-PayNotifyTest.xml"
      xml.write_text('<testsuite><testcase classname="example.wxjava.PayNotifyTest" '
                     'name="rejectBeforeCredit"/></testsuite>')

      def status():
        step, = plan(ROOT, app, None, "pay-notify", {}, review=True)["steps"]
        test, = step["review"]["testCandidates"]
        return test["execution"]["status"]

      self.assertEqual(status(), "passed")
      later = xml.stat().st_mtime_ns + 1000000000
      paths.write_text(paths.read_text().replace("/pay/", "/other/"))
      os.utime(paths, ns=(later, later))
      self.assertEqual(status(), "stale")
      controller.write_text(code.replace('@PostMapping("/wechat/pay/notify")', ''))
      os.utime(controller, ns=(later, later))
      self.assertEqual(status(), "stale")

  def test_route_constants_resolve_after_selected_modules_are_scanned(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      for module in ("app", "shared", "fork"):
        (root / module / "src/main/java/shop").mkdir(parents=True)
        (root / module / "pom.xml").write_text("<project/>")
      handler = "app/src/main/java/shop/Payments.java"
      (root / handler).write_text("""package shop;
import org.springframework.web.bind.annotation.*;
import shop.api.Paths;
import static shop.api.Paths.SUFFIX;
@RestController @RequestMapping(Paths.PAY)
class Payments {
  private static final String ORDER = "/orders/{privateOrder}";
  @GetMapping(path = ORDER + "/" + SUFFIX)
  void status() {}
}
""")
      shared = "shared/src/main/java/shop/api/Paths.java"
      (root / shared).parent.mkdir()
      code = """package shop.api;
public interface Paths {
  String ROOT = "/wechat";
  String PAY = ROOT + "/pay";
  String SUFFIX = "status";
  String OTHER = "unrelated-private-value";
}"""
      (root / shared).write_text(code)

      def inspect(*modules):
        result = plan(ROOT, root, None, "pay-order-query", {}, build="app/pom.xml",
                      include_builds=[module + "/pom.xml" for module in modules])
        for private in ("privateOrder", "unrelated-private-value", "SUFFIX"):
          self.assertNotIn(private, json.dumps(result) + handoff(result)["markdown"])
        return result["steps"][0]["template"].get("routeChecks", [])

      self.assertFalse(inspect())
      check, = inspect("shared")
      self.assertEqual(check["path"], "/wechat/pay/orders/{orderNo}/status")
      self.assertEqual(check["matches"], [{"file": handler, "line": 8, "constantSources": [
        {"file": handler, "line": 7}, {"file": shared, "line": 3}, {"file": shared, "line": 4},
        {"file": shared, "line": 5}]}])
      original = (root / handler).read_text()
      (root / handler).write_text(original.replace("class Payments {", 'class Payments { static final String SUFFIX = "other";'))
      self.assertFalse(inspect("shared"))
      (root / handler).write_text(original)
      fork = root / shared.replace("shared/", "fork/")
      fork.parent.mkdir()
      fork.write_text(code.replace('"/pay"', '"/other"'))
      self.assertFalse(inspect("shared", "fork"))
      self.assertFalse(inspect("fork", "shared"))

  def test_route_constants_ignore_nested_fields_cycles_and_dynamic_values(self):
    code = """import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping(Hook.ROOT)
class Hook {
  final static String ROOT = "/wechat" + "/pay";
  static final String NEXT = Hook.END;
  static final String END = "/notify";
  @PostMapping(NEXT) void receive() {}
  class Shadow { static final String END = "/other"; }
}
"""
    self.assertEqual(list(routes(code)), [("POST", "/wechat/pay/notify", 7)])
    for replacement in ('Hook.NEXT', 'Unknown.END', 'factory()', '"x" + missing', 'System.getenv("PATH")'):
      with self.subTest(replacement=replacement):
        self.assertFalse(list(routes(code.replace('"/notify"', replacement))))
    self.assertFalse(list(routes(code.replace("static final String END", "String END"))))
    self.assertFalse(list(routes(code.replace('"/notify"', ' + '.join(['"x"'] * 17)))))
    self.assertFalse(list(routes(code.replace('static final String END = "/notify";', ''))))

  def test_mapping_parser_ignores_unresolved_and_unrelated_annotations(self):
    for prefix in ('@RequestMapping(BASE)', '@RequestMapping(path = BASE + "/x")',
                   '@RequestMapping(path = (BASE))'):
      source = ('import org.springframework.web.bind.annotation.*; @RestController ' + prefix +
                ' class App { @PostMapping("/wechat/pay/notify") void pay() {} }')
      self.assertEqual(list(routes(source)), [])
    source = """import org.springframework.web.bind.annotation.*;
@RestController class Web {
  String note = "@PostMapping";
  @other.PostMapping("/wechat/pay/notify") void fake() {}
  /* @PostMapping("/wechat/pay/notify") */
}
class Helper { @GetMapping("/wechat/pay/notify") void fake() {} }
"""
    self.assertEqual(list(routes(source)), [])

  def test_template_merge_checks_prioritize_target_and_respect_selected_modules(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      for module in ("shop", "lib", "other"):
        (root / module).mkdir()
        (root / module / "pom.xml").write_text("<project/>")
      src = root / "shop/src/main/java/com/shop"
      target = src / "wechat/MiniappLoginController.java"
      target.parent.mkdir(parents=True)
      target.write_text("class MiniappLoginController { /* private-marker */ }")
      (src / "App.java").write_text("package com.shop; @org.springframework.boot.autoconfigure.SpringBootApplication class App {}")
      for i in range(6):
        folder = src / f"legacy{i}"
        folder.mkdir()
        (folder / target.name).touch()
      for module in ("lib", "other"):
        folder = root / module / "src/main/java/com/shop/wechat"
        folder.mkdir(parents=True)
        (folder / "MiniappLoginService.java").touch()
      test = root / "shop/src/test/java/com/shop/wechat"
      test.mkdir(parents=True)
      (test / "MiniappLoginTest.java").touch()
      (test / "MiniappLoginService.java").touch()
      (test / "MiniappPhoneTest.java").touch()
      result = plan(ROOT, root, None, "miniapp-login", {}, build="shop/pom.xml", include_builds=["lib/pom.xml"])
      template = result["steps"][0]["template"]
      controller, service, tests = template["mergeChecks"]
      self.assertEqual((controller["role"], controller["count"], len(controller["matches"])), ("controller", 7, 5))
      self.assertEqual(controller["matches"][0], {"kind": "targetPath", "file": target.relative_to(root).as_posix()})
      self.assertEqual(service, {"role": "service", "count": 1, "matches": [
        {"kind": "sameName", "file": "lib/src/main/java/com/shop/wechat/MiniappLoginService.java"}]})
      self.assertEqual((tests["role"], tests["matches"][0]["kind"]), ("test", "targetPath"))
      self.assertNotIn("private-marker", json.dumps(result))
      self.assertIn("private-marker", target.read_text())
      text = handoff(result)["markdown"]
      self.assertIn("9 个同名 Java 文件。其中 2 个位于推荐路径", text)
      self.assertNotIn("legacy", text)
      self.assertNotIn("com.shop", text)
      single = plan(ROOT, root, None, "miniapp-login", {}, build="shop/pom.xml")
      self.assertEqual([row["role"] for row in single["steps"][0]["template"]["mergeChecks"]], ["controller", "test"])

  def test_merge_checks_follow_the_exported_flow_and_phone_variants(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      app = root / "checkout"
      export_template(compose(ROOT, ["pay-refund-notify", "miniapp-subscribe"], maven_sdk="4.8.7.B"), app)
      result = plan(ROOT, app, None, "处理退款回调后发送小程序订阅消息", {}, review=True)
      callback, message = result["steps"]
      self.assertEqual([row["role"] for row in callback["template"]["mergeChecks"]],
                       ["controller", "service", "test", "flowTest"])
      self.assertEqual(len(message["template"]["mergeChecks"]), 3)
      self.assertIn("目标包名尚待确认", handoff(result)["markdown"])
      self.assertNotIn("mergeChecks", plan(ROOT, app, None, "pay-notify", {})["steps"][0]["template"])
      tenant = root / "tenant"
      export_template(compose(ROOT, ["multi-tenant", "miniapp-phone"], maven_sdk="4.8.7.B"), tenant)
      phone, = plan(ROOT, tenant, None, "login", {"entry": "multi-tenant-phone-only"})["steps"]
      checks = phone["template"]["mergeChecks"]
      self.assertEqual(len(checks), 3)
      self.assertTrue(all("MultiTenantPhone" in row["matches"][0]["file"] for row in checks))

  def test_template_package_uses_only_the_selected_application(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      src = root / "app/src/main/java/com/shop"
      src.mkdir(parents=True)
      (root / "app/pom.xml").write_text("<project/>")
      app = src / "Shop.java"
      code = ("package com.shop;\nimport org.springframework.boot.autoconfigure.SpringBootApplication;\n"
              "// @SpringBootApplication(scanBasePackages=PRIVATE)\n"
              "@SpringBootApplication\npublic class Shop { String note = \"@ComponentScan\"; }")
      app.write_text(code)
      (src / "Decoy.java").write_text('class Decoy { String text = "@SpringBootApplication"; }')
      other = root / "lib/src/main/java"
      other.mkdir(parents=True)
      (root / "lib/build.gradle").touch()
      (other / "Lib.java").write_text(code.replace("com.shop", "com.lib"))
      tests = root / "app/src/test/java"
      tests.mkdir(parents=True)
      (tests / "TestApp.java").write_text(code)

      def inspect(review=False):
        return plan(ROOT, root, None, "处理退款回调后发送小程序订阅消息", {}, build="app/pom.xml",
                    include_builds=["lib/build.gradle"], review=review)

      for review in (True, False):
        result = inspect(review)
        self.assertEqual(result["packageSelection"],
                         {"status": "candidate", "file": "app/src/main/java/com/shop/Shop.java", "line": 4,
                          "base": "com.shop", "javaPackage": "com.shop.wechat"})
        for step in result["steps"]:
          self.assertEqual(step["template"]["javaPackage"], "com.shop.wechat")
        checklist = handoff(result)["markdown"]
        self.assertIn("--java-package", checklist)
        self.assertNotIn("com.shop", checklist)
        self.assertNotIn("PRIVATE", json.dumps(result))
      app.write_text("package com.shop.wechat; @org.springframework.boot.autoconfigure.SpringBootApplication class Shop {}")
      self.assertEqual(inspect()["packageSelection"]["javaPackage"], "com.shop.wechat")
      (src / "Second.java").write_text(code)
      self.assertEqual(inspect()["packageSelection"], {"status": "ambiguous"})
      self.assertNotIn("javaPackage", inspect()["steps"][0]["template"])
      self.assertIn("多个启动类", handoff(inspect())["markdown"])

  def test_package_hint_abstains_when_scan_is_uncertain(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      src = root / "src/main/java"
      src.mkdir(parents=True)
      (root / "build.gradle").touch()
      app = src / "App.java"
      boot = "@org.springframework.boot.autoconfigure.SpringBootApplication"
      for annotation, status in ((boot + '(scanBasePackages = "private-value")', "customScan"),
                                 (boot + "(scanBasePackageClasses = Other.class)", "customScan"),
                                 ("@ComponentScan " + boot, "customScan"),
                                 ("@SpringBootApplication", "unconfirmed"),
                                 ("class Outer { " + boot, "unconfirmed")):
        with self.subTest(annotation=annotation):
          app.write_text(f"package com.app; {annotation} class App {{}}")
          result = plan(ROOT, root, None, "miniapp-login", {})
          self.assertEqual(result["packageSelection"]["status"], status)
          self.assertNotIn("javaPackage", result["steps"][0]["template"])
          self.assertNotIn("private-value", json.dumps(result))
      app.write_text("class App {}")
      self.assertNotIn("packageSelection", plan(ROOT, root, None, "miniapp-login", {}))
      app.write_bytes(b"\xff")
      self.assertEqual(plan(ROOT, root, None, "miniapp-login", {})["packageSelection"]["status"], "unreadable")

  def test_plan_modules(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      app = project / "app"
      app.mkdir()
      (project / "pom.xml").write_text("<project/>")
      (project / "OtherOrder.java").touch()
      (app / "OrderService.java").touch()
      (app / "application.yml").write_text("wx:\n  miniapp:\n    secret: not-for-report")
      (app / "build.gradle").write_text("implementation 'com.github.binarywang:wx-java-miniapp-spring-boot-starter:1.0'")
      answers = dict(merchant="direct", channel="miniapp", refund="yes", sharing="no")
      question = plan(ROOT, project, None, "payment", answers)
      self.assertEqual(question["id"], "build")
      with self.assertRaises(ValueError):
        plan(ROOT, project, None, "payment", answers, "../pom.xml")
      result = plan(ROOT, project, None, "payment", answers, "app/build.gradle")
      self.assertEqual(len(result["steps"]), 4)
      self.assertEqual(len(result["dependencies"]), 2)
      self.assertEqual(result["dependencies"][0]["action"], "reuse")
      self.assertIn("WX_MA_SECRET", result["dependencies"][0]["configurationExample"])
      self.assertEqual(result["dependencies"][1]["artifact"], "wx-java-pay-spring-boot-starter")
      self.assertEqual(result["reuseCandidates"]["订单与资金"], ["app/OrderService.java"])
      self.assertNotIn("not-for-report", json.dumps(result))
      self.assertNotIn("OtherOrder", json.dumps(result))
      self.assertNotIn("OrderService", json.dumps(plan(ROOT, project, None, "miniapp-login", {}, "pom.xml")))
      conflict = plan(ROOT, project, LocalSdk(fixture_classpath(project)), "multi-tenant", {}, "app/build.gradle")
      self.assertTrue(any("构建声明" in msg for msg in conflict["notes"]))
      self.assertTrue(any("账号模式" in msg for msg in conflict["notes"]))
      self.assertNotIn("configurationExample", conflict["dependencies"][0])
      (app / "build.gradle").write_text("implementation 'com.github.binarywang:wx-java-miniapp-solon-plugin:1.0'")
      solon = plan(ROOT, app, None, "miniapp-login", {})["dependencies"][0]
      self.assertEqual(solon["artifact"], "wx-java-miniapp-solon-plugin")
      self.assertNotIn("configurationExample", solon)

  def test_reuse_evidence(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "pom.xml").write_text("<project/>")
      sdk_type = "cn.binarywang.wx.miniapp.api.WxMaService"
      header = f"import {sdk_type};\n"
      call = 'this.internalClient.getUserService()\n  .getSessionInfo("not-for-report");'
      source = header + "class Gateway {\n  private WxMaService internalClient;\n  void apply() {\n" + call + "\n}}"
      (project / "Gateway.java").write_text(source)
      (project / "Factory.java").write_text(f"class Factory {{ {sdk_type} make() {{return null;}} }}")
      (project / "Other.java").write_text(source.replace(sdk_type, "other.WxMaService"))
      (project / "Ignored.java").write_text(header + """
        /* WxMaService mock; */
        // WxMaService mock;
        class Ignored {
          String note = "WxMaService mock;";
          String block = \"\"\"
            WxMaService mock;
          \"\"\";
        }
      """)
      for folder in ("test", "target", "another", "benchmark", "benchmarks", "src/testFixtures", "src/jmh"):
        (project / folder).mkdir(parents=True)
        (project / folder / "Hidden.java").write_text(source)
      (project / "another/pom.xml").write_text("<project/>")
      (project / "Mirror.java").symlink_to(project / "Gateway.java")

      def evidence(name):
        result = plan(ROOT, project, None, name, {}, "pom.xml")
        self.assertNotIn("internalClient", json.dumps(result))
        self.assertNotIn("not-for-report", json.dumps(result))
        return result["steps"][0]["reuseEvidence"]

      rows = evidence("miniapp-login")
      self.assertEqual([row["file"] for row in rows], ["Gateway.java", "Factory.java"])
      self.assertEqual(rows[0], {"file": "Gateway.java", "line": 5, "kind": "call", "type": sdk_type,
                                 "method": "getUserService.getSessionInfo"})
      self.assertEqual(rows[1]["kind"], "returnType")
      self.assertEqual(evidence("miniapp-phone")[1]["kind"], "declaration")
      self.assertEqual(evidence("pay-notify"), [])
      for i in range(7):
        (project / f"A{i}.java").write_text(header + f"class A{i} {{ WxMaService service; }}")
      self.assertEqual([row["file"] for row in evidence("miniapp-login")],
                       ["Gateway.java", "Factory.java", "A0.java", "A1.java", "A2.java"])

  def test_review(self):
    with self.assertRaises(ValueError):
      plan(ROOT, None, None, "miniapp-login", {}, review=True)
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "build.gradle").write_text("implementation 'com.github.binarywang:wx-java-miniapp-spring-boot-starter:1.0'")
      (project / "application.properties").write_text("wx.miniapp.app-id=private-value")
      source = ("import cn.binarywang.wx.miniapp.api.WxMaService;\n"
                "class Gateway { void run(WxMaService ma) { try { ma.getUserService().getSessionInfo(\"private-value\"); }\n"
                "catch (Exception e) { /* ignored */ } }}")
      (project / "Gateway.java").write_text(source)
      tests = project / "src/test/java"
      tests.mkdir(parents=True)
      (tests / "DemoTest.java").write_text(source.replace("void run", "@Test void run"))
      (tests / "application.properties").write_text("wx.miniapp.secret=private-value")
      result = plan(ROOT, project, None, "miniapp-login", {}, review=True)
      self.assertEqual(result["status"], "review")
      self.assertNotIn("private-value", json.dumps(result))
      row = result["steps"][0]["review"]
      self.assertEqual(row["dependency"], "declared")
      self.assertEqual(row["configuration"][0]["location"]["line"], 1)
      self.assertIsNone(row["configuration"][1]["location"])
      self.assertEqual(row["calls"][0]["file"], "Gateway.java")
      self.assertEqual(row["exceptionMarkers"][0]["kind"], "emptyCatch")
      self.assertEqual(row["testCandidates"][0]["file"], "src/test/java/DemoTest.java")
      other = plan(ROOT, project, None, "miniapp-phone", {}, review=True)["steps"][0]["review"]
      self.assertFalse(other["calls"] or other["testCandidates"] or other["exceptionMarkers"])

  def test_maven_parent_in_plan_and_report_freshness(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      parent = root / "pom.xml"
      coords = "<groupId>example</groupId><artifactId>shop</artifactId><version>${revision}</version>"
      sdk = "<groupId>com.github.binarywang</groupId><artifactId>weixin-java-miniapp</artifactId>"
      parent.write_text(f"""<project>{coords}<packaging>pom</packaging>
        <properties><java.version>1.8</java.version><revision>1.2.3</revision></properties>
        <dependencyManagement><dependencies><dependency>{sdk}<version>4.1.0</version></dependency>
        </dependencies></dependencyManagement></project>""")
      api = root / "api"
      tests = api / "src/test/java"
      tests.mkdir(parents=True)
      (api / "pom.xml").write_text(f"""<project><parent>{coords}</parent>
        <dependencies><dependency>{sdk}</dependency></dependencies></project>""")
      (tests / "LoginTest.java").write_text("import cn.binarywang.wx.miniapp.api.WxMaService; "
        "class LoginTest { @Test void login(WxMaService ma) { ma.getUserService().getSessionInfo(null); }}")
      reports = api / "target/surefire-reports"
      reports.mkdir(parents=True)
      report = reports / "TEST-LoginTest.xml"
      report.write_text('<testsuite><testcase classname="LoginTest" name="login"/></testsuite>')

      def run():
        return plan(ROOT, root, None, "miniapp-login", {}, build="api/pom.xml", review=True)

      result = run()
      self.assertEqual(result["project"]["mavenParents"], ["pom.xml"])
      self.assertEqual(result["dependencies"][0]["action"], "reuse")
      self.assertIn("项目声明 4.1.0", handoff(result)["markdown"])
      self.assertNotIn(str(root), handoff(result)["markdown"])
      self.assertEqual(result["steps"][0]["review"]["testCandidates"][0]["execution"]["status"], "passed")
      future = report.stat().st_mtime + 10
      os.utime(parent, (future, future))
      self.assertEqual(run()["steps"][0]["review"]["testCandidates"][0]["execution"]["status"], "stale")

  def test_review_can_limit_business_and_starter_results_to_a_new_run(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "app"
      export_template(compose(ROOT, ["pay-jsapi"], maven_sdk="4.8.7.B"), project)
      reports = project / "target/surefire-reports"
      reports.mkdir(parents=True)
      xml = reports / "TEST-TestSuite.xml"
      xml.write_text('<testsuite><testcase classname="example.wxjava.PayJsapiTest" name="returnSixLaunchStrings"/>'
                     '<testcase classname="example.starter.WxJavaStarterTest" name="bindExportedYamlAndWireControllers"/>'
                     '</testsuite>')
      cutoff = xml.stat().st_mtime_ns // 1000000

      def check(timestamp, status, baseline=None):
        result = plan(ROOT, project, None, "pay-jsapi", {}, review=True, with_snapshot=True,
                      baseline=baseline, reports_after_ms=timestamp)
        review = result["steps"][0]["review"]
        candidate, = review["testCandidates"]
        method, = [m for m in candidate["methods"] if "counts" in m["execution"]]
        for execution in (review["starterTest"]["execution"], candidate["execution"], method["execution"]):
          self.assertEqual(execution["status"], status)
        return result

      ordinary = check(None, "passed")
      before = check(cutoff - 1000, "passed")
      self.assertNotIn(str(cutoff - 1000), json.dumps(before["snapshot"]))
      stale = check(cutoff, "stale", before["snapshot"])
      self.assertEqual(stale["incremental"]["status"], "regression")
      self.assertIn("测试报告已过期", handoff(stale)["markdown"])
      self.assertIn("指定起点后", handoff(stale)["markdown"])
      self.assertNotIn("未限定本次构建起点", handoff(stale)["markdown"])
      with self.assertRaisesRegex(ValueError, "范围"):
        check(cutoff, "stale", ordinary["snapshot"])
      later = (cutoff + 1000) * 1000000
      os.utime(xml, ns=(later, later))
      fresh = check(cutoff, "passed", stale["snapshot"])
      improved = {row["metric"] for row in fresh["incremental"]["improvements"]}
      self.assertTrue({"passedMethods", "starterTestPassed"} <= improved)
      for invalid in (True, cutoff // 1000, cutoff * 1000000, -1, str(cutoff)):
        with self.assertRaisesRegex(ValueError, "毫秒"):
          check(invalid, "stale")
      for options in ({}, {"review": True, "injection_summary": True, "compare_qualifiers": True}):
        with self.assertRaisesRegex(ValueError, "完整 review"):
          plan(ROOT, project, None, "pay-jsapi", {}, reports_after_ms=cutoff, **options)

  def test_report_only_matches_direct_methods_of_the_outer_test_class(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "pom.xml").write_text("<project/>")
      folder = root / "src/test/java/example"
      folder.mkdir(parents=True)
      source = folder / "DeliveryTest.java"
      code = """package example;
import cn.binarywang.wx.miniapp.api.WxMaSubscribeService;
public class DeliveryTest {
  @Test public void outer() throws Exception {
    WxMaSubscribeService api = mock(WxMaSubscribeService.class);
    verify(api).sendSubscribeMsg(any());
  }
  static class Nested {
    @Test public void inner() throws Exception {
      WxMaSubscribeService api = mock(WxMaSubscribeService.class);
      verify(api).sendSubscribeMsg(any());
    }
  }
}
"""
      reports = root / "target/surefire-reports"
      reports.mkdir(parents=True)
      for extra, expected in (("", "passed"), ("class Other {}", "unknown")):
        source.write_text(code + extra)
        (reports / "TEST-Delivery.xml").write_text(
          '<testsuite><testcase classname="example.DeliveryTest" name="outer"/>'
          '<testcase classname="example.DeliveryTest" name="inner"/></testsuite>')
        result = plan(ROOT, root, None, "miniapp-subscribe", {}, review=True)
        candidate, = result["steps"][0]["review"]["testCandidates"]
        self.assertEqual([m["execution"]["status"] for m in candidate["methods"]], [expected, "unknown"])

  def test_maven_launch_inputs_expire_business_and_starter_reports(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      app = root / "shop/api"
      export_template(compose(ROOT, ["pay-jsapi"], maven_sdk="4.8.7.B"), app)
      reports = app / "target/surefire-reports"
      reports.mkdir(parents=True)
      xml = reports / "TEST-TestSuite.xml"
      xml.write_text('<testsuite><testcase classname="example.wxjava.PayJsapiTest" name="returnSixLaunchStrings"/>'
                     '<testcase classname="example.starter.WxJavaStarterTest" name="bindExportedYamlAndWireControllers"/>'
                     '</testsuite>')
      now = xml.stat().st_mtime_ns
      later = now + 1000000000

      def check(expected, baseline=None):
        result = plan(ROOT, root, None, "pay-jsapi", {}, build="shop/api/pom.xml", review=True,
                      with_snapshot=True, baseline=baseline)
        review = result["steps"][0]["review"]
        candidate, = review["testCandidates"]
        self.assertEqual(review["starterTest"]["execution"]["status"], expected)
        self.assertEqual(candidate["execution"]["status"], expected)
        self.assertEqual([m["execution"]["status"] for m in candidate["methods"] if "counts" in m["execution"]],
                         [expected])
        self.assertNotIn("private-value", json.dumps(result) + handoff(result)["markdown"])
        return result

      def change(file):
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_text("-DskipTests -Dexample=private-value")
        os.utime(file, ns=(later, later))

      change(root / "other/.mvn/maven.config")
      change(root / "gradle.properties")
      initial = check("passed")
      outer = root / ".mvn"
      change(outer / "maven.config")
      stale = check("stale", initial["snapshot"])
      regressions = {r["metric"] for r in stale["incremental"]["regressions"]}
      self.assertTrue({"starterTestPassed", "passedMethods"} <= regressions)
      local = app.parent / ".mvn"
      local.mkdir()
      check("passed")
      for name in ("maven.config", "jvm.config", "extensions.xml", "wrapper/maven-wrapper.properties"):
        path = local / name
        change(path)
        check("stale")
        os.utime(path, ns=(now, now))
        check("passed")
        path.unlink()
        path.symlink_to(outer / "maven.config")
        check("unknown")
        path.unlink()
      (local / "wrapper").rmdir()
      (local / "wrapper").symlink_to(outer, target_is_directory=True)
      check("unknown")
      (local / "wrapper").unlink()
      local.rmdir()
      local.symlink_to(outer, target_is_directory=True)
      check("unknown")

  def test_gradle_report_inputs_stop_at_nested_settings_and_exclude_siblings(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      app = root / "nested/shop/api"
      (app / "src/test/java").mkdir(parents=True)
      (app / "build.gradle").touch()
      (app / "src/test/java/LoginTest.java").write_text(
        "import cn.binarywang.wx.miniapp.api.WxMaService; "
        "class LoginTest { @Test void login(WxMaService ma) { ma.getUserService().getSessionInfo(null); }}")
      settings = root / "nested/settings.gradle"
      settings.write_text("include 'shop:api'")
      report = app / "build/test-results/test/TEST-LoginTest.xml"
      report.parent.mkdir(parents=True)
      report.write_text('<testsuite><testcase classname="LoginTest" name="login"/></testsuite>')
      now = report.stat().st_mtime_ns
      later = now + 1000000000

      def check(status):
        result = plan(ROOT, root, None, "miniapp-login", {}, build="nested/shop/api/build.gradle", review=True)
        candidate, = result["steps"][0]["review"]["testCandidates"]
        self.assertEqual(candidate["execution"]["status"], status)
        self.assertEqual(candidate["methods"][0]["execution"]["status"], status)
        self.assertNotIn("private-value", json.dumps(result))

      for name in ("settings.gradle.kts", "build.gradle", "gradle.properties", "nested/other/build.gradle"):
        path = root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text("// private-value")
        os.utime(path, ns=(later, later))
      check("passed")
      for path in (settings, root / "nested/build.gradle.kts", app.parent / "build.gradle", app / "gradle.properties"):
        path.touch()
        os.utime(path, ns=(later, later))
        check("stale")
        os.utime(path, ns=(now, now))
        check("passed")
      (app / "gradle.lockfile").symlink_to(root / "gradle.properties")
      check("unknown")

  def test_report_freshness_tracks_selected_configs_and_gradle_catalog(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      def write(path, content):
        file = root / path
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_text(content)
        return file

      write("settings.gradle.kts", 'include("app", "lib", "other")')
      write("app/build.gradle.kts", "dependencies { implementation(libs.wx.mini) }")
      catalog = write("gradle/libs.versions.toml",
                      '[libraries]\nwx-mini = "com.github.binarywang:weixin-java-miniapp:4.8.7.B"')
      write("app/src/test/java/LoginTest.java", "import cn.binarywang.wx.miniapp.api.WxMaService; "
            "class LoginTest { @Test void login(WxMaService ma) { ma.getUserService().getSessionInfo(null); }}")
      write("lib/build.gradle", "")
      write("other/build.gradle", "")
      report = write("app/build/test-results/test/TEST-LoginTest.xml",
                     '<testsuite><testcase classname="LoginTest" name="login()"/></testsuite>')
      now = report.stat().st_mtime_ns
      later = now + 1000000000
      other = write("other/application.yml", "wx: private-value")
      os.utime(other, ns=(later, later))
      (root / "app/application.yaml").symlink_to(other)

      def check(expected, baseline=None):
        result = plan(ROOT, root, None, "miniapp-login", {}, build="app/build.gradle.kts",
                      include_builds=["lib/build.gradle"], review=True, with_snapshot=True, baseline=baseline)
        markdown = handoff(result)["markdown"]
        self.assertNotIn("private-value", json.dumps(result) + markdown)
        self.assertEqual("测试报告已过期" in markdown, expected == "stale")
        candidate, = result["steps"][0]["review"]["testCandidates"]
        method, = candidate["methods"]
        self.assertEqual(candidate["execution"]["status"], expected)
        self.assertEqual(method["execution"]["status"], expected)
        metrics = result["snapshot"]["scenarios"]["miniapp-login"]
        self.assertEqual(metrics["evidence"]["passedMethods"], int(expected == "passed"))
        self.assertEqual(metrics["gaps"]["unverifiedMethods"], int(expected != "passed"))
        return result

      inputs = [catalog, root / "settings.gradle.kts", write("build.gradle", "// private-value"),
                write("gradle.properties", "wxVersion=private-value"), write("app/gradle.lockfile", "# private-value"),
                write("lib/gradle.properties", "wxVersion=private-value"),
                write("app/src/main/resources/application-prod.yaml", "wx: private-value"),
                write("app/src/test/resources/application.properties", "wx.miniapp.appid=private-value"),
                write("lib/app.yml", "wx: private-value")]
      for path in inputs:
        os.utime(path, ns=(now, now))
      initial = check("passed")
      for path in inputs:
        with self.subTest(input=path.name):
          os.utime(path, ns=(later, later))
          stale = check("stale", initial["snapshot"])
          self.assertIn("passedMethods", [row["metric"] for row in stale["incremental"]["regressions"]])
          os.utime(report, ns=(later, later))
          fresh = check("passed", stale["snapshot"])
          self.assertIn("passedMethods", [row["metric"] for row in fresh["incremental"]["improvements"]])
          later += 1000000000
      old = catalog.rename(catalog.with_name("saved.toml"))
      check("unknown")
      catalog.symlink_to(old)
      check("unknown")
      catalog.unlink()
      old.rename(catalog)
      moved = catalog.parent.rename(root / "saved")
      catalog.parent.symlink_to(moved, target_is_directory=True)
      check("unknown")

  def test_startup_review_configuration_and_context_failures(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "build.gradle").write_text("plugins { id 'org.springframework.boot' version '3.5.16' }")
      (project / "application-prod.yml").write_text("wx.miniapp.appid: private-value\n")
      reports = project / "build/test-results/test"
      reports.mkdir(parents=True)
      report = reports / "TEST-Context.xml"
      error = """<testsuite><testcase classname="private-context">
        <error message="Failed to load ApplicationContext for private-value">
        Caused by: org.springframework.beans.factory.UnsatisfiedDependencyException: private-value
        Caused by: org.springframework.beans.factory.NoSuchBeanDefinitionException: private-value
        </error><system-out>Could not resolve placeholder 'private-value'</system-out>
        </testcase></testsuite>"""
      report.write_text(error)
      stamp = report.stat().st_mtime_ns // 1000000

      def run(since=None):
        result = plan(ROOT, project, None, "miniapp-login", {}, review=True, reports_after_ms=since)
        text = json.dumps(result) + handoff(result)["markdown"]
        for marker in ("private-context", "private-value", "NoSuchBeanDefinitionException"):
          self.assertNotIn(marker, text)
        return result

      for since in (None, stamp):
        unverified = run(since)["startupReview"]
        self.assertFalse(unverified["failures"])
        self.assertEqual(unverified["reportsScanned"], 0)
      result = run(stamp - 1)
      startup = result["startupReview"]
      self.assertEqual(startup["reportsScanned"], 1)
      self.assertEqual(startup["conditionalKeys"], ["wx.miniapp.appid"])
      self.assertEqual(startup["missingKeys"], ["wx.miniapp.secret"])
      self.assertEqual([x["code"] for x in startup["failures"]], ["missingBean"])
      self.assertIn("missingBean", handoff(result)["markdown"])
      self.assertTrue(any("missingBean" in issue["checks"] for issue in result["acceptance"]["issues"]))
      (project / "application.properties").write_text("wx.miniapp.appid=private-value\nwx.miniapp.secret=\n")
      report.write_text(error.replace("org.springframework.beans.factory.NoSuchBeanDefinitionException:",
                                      "java.lang.IllegalArgumentException: Could not resolve placeholder"))
      startup = run(stamp - 1)["startupReview"]
      self.assertEqual(startup["conditionalKeys"], [])
      self.assertEqual(startup["missingKeys"], [])
      self.assertEqual(startup["configurationIssues"], ["wx.miniapp.secret"])
      self.assertEqual([x["code"] for x in startup["failures"]], ["unresolvedPlaceholder"])

  def test_startup_report_filters_and_scope(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      for module in ("app", "lib"):
        (project / module / "target/surefire-reports").mkdir(parents=True)
        (project / module / "pom.xml").write_text("<project/>")
      report = project / "app/target/surefire-reports/TEST-Context.xml"
      other = project / "lib/target/surefire-reports/TEST-Context.xml"
      error = """<testsuite><testcase classname="app.ContextTest">
        <failure>Failed to load Applica<![CDATA[tionContext]]>
        Caused by: org.springframework.beans.factory.NoUniqueBeanDefinitionException: private-value
        <system-out>Could not resolve placeholder</system-out></failure></testcase></testsuite>"""
      other.write_text(error)
      def run():
        result = plan(ROOT, project, None, "miniapp-login", {}, build="app/pom.xml", include_builds=["lib/pom.xml"],
                      review=True, reports_after_ms=1700000000000)
        return [item["code"] for item in result["startupReview"]["failures"]]

      for ignored in (error + "<invalid", error.replace("failure", "system-err"),
                      error.replace("Failed to load", "not loading")):
        report.write_text(ignored)
        self.assertEqual(run(), [])
      report.write_text(error)
      self.assertEqual(run(), ["ambiguousBean"])
      report.write_text(error.replace("beans.factory.NoUniqueBeanDefinitionException",
                                      "boot.context.properties.bind.BindException"))
      self.assertEqual(run(), ["bindingFailed"])
      report.write_text(error.replace("NoUniqueBeanDefinitionException", "UnknownException"))
      self.assertEqual(run(), ["contextFailed"])

  def test_configuration_checks_use_the_startup_module_and_hide_values(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      export_template(compose(ROOT, ["cp-message"], maven_sdk="4.8.7.B"), project / "app")
      lib = project / "lib"
      lib.mkdir()
      (lib / "pom.xml").write_text("<project/>")
      config = project / "app/src/main/resources/application-wxjava.yaml"
      sample = config.read_text()
      (lib / "application.yaml").write_text(sample)
      (project / "app/src/test/application.yaml").write_text(sample)
      def run(baseline=None):
        result = plan(ROOT, project, None, "cp-message", {}, build="app/pom.xml", include_builds=["lib/pom.xml"],
                      review=True, with_snapshot=True, baseline=baseline)
        self.assertNotIn("private-value", json.dumps(result) + handoff(result)["markdown"])
        return result

      config.write_text(sample.replace("${WX_CP_AGENT_ID}", "'private-value' # ignored"))
      bad = run()
      issue, = bad["steps"][0]["review"]["configurationChecks"]
      self.assertEqual((issue["code"], issue["key"], issue["line"]), ("invalidAgentId", "wx.cp.agent-id", 5))
      self.assertEqual(issue["scope"], "profile")
      self.assertIn("wx.cp.agent-id", handoff(bad)["markdown"])
      config.write_text(sample)
      fixed = run(bad["snapshot"])
      self.assertIn("configurationChecks", [row["metric"] for row in fixed["incremental"]["improvements"]])
      config.unlink()
      moved = run(fixed["snapshot"])
      review = moved["steps"][0]["review"]
      self.assertEqual(len(review["configurationChecks"]), 3)
      self.assertEqual({row["code"] for row in review["configurationChecks"]}, {"includedOnly"})
      self.assertIn("configurationChecks", [row["metric"] for row in moved["incremental"]["regressions"]])
      config = config.with_name("application.properties")
      for value, bad in (("9223372036854775808", True), ("123", False), ("${private-value:123}", False)):
        config.write_text("wx.cp.corpId=private-value\nwx.cp.corpSecret=private-value\nwx.cp.agentId=" + value)
        self.assertEqual(bool(run()["steps"][0]["review"].get("configurationChecks")), bad)

  def test_checkout_app_ids_match_within_one_startup_document(self):
    for channel, identity, login_key in (("miniapp", "miniapp-login", "wx.miniapp.appid"),
                                         ("wechat", "mp-oauth", "wx.mp.app-id")):
      with self.subTest(channel=channel), tempfile.TemporaryDirectory() as tmp:
        app = Path(tmp) / "shop"
        export_template(compose(ROOT, [identity, "pay-jsapi", "pay-notify"], maven_sdk="4.8.7.B"), app)
        config = app / "src/main/resources/application-wxjava.yaml"
        sample = config.read_text()
        answers = dict(merchant="direct", channel=channel, refund="no", sharing="no")

        def review(baseline=None):
          result = plan(ROOT, app, None, "payment", answers, review=True, with_snapshot=True, baseline=baseline)
          for private in ("privateLogin", "privatePay"):
            self.assertNotIn(private, json.dumps(result) + handoff(result)["markdown"])
          return result

        initial = review()
        variable = "WX_MA_APP_ID" if channel == "miniapp" else "WX_MP_APP_ID"
        self.assertIn(f"`{variable}` 与 `WX_PAY_APP_ID`", handoff(initial, env_checklist=True)["markdown"])
        self.assertNotIn(variable, handoff(initial)["markdown"])
        self.assertNotIn("configurationChecks", initial["steps"][1]["review"])
        login_var = "${WX_MA_APP_ID}" if channel == "miniapp" else "${WX_MP_APP_ID}"
        config.write_text(sample.replace(login_var, "'privateLogin'").replace("${WX_PAY_APP_ID}", "privatePay"))
        broken = review(initial["snapshot"])
        login, order, notice = broken["steps"]
        self.assertNotIn("configurationChecks", login["review"])
        self.assertNotIn("configurationChecks", notice["review"])
        issue, = order["review"]["configurationChecks"]
        self.assertEqual((issue["code"], issue["key"], issue["relatedKey"]),
                         ("checkoutAppIdMismatch", "wx.pay.app-id", login_key))
        self.assertEqual(issue["scope"], "profile")
        lines = config.read_text().splitlines()
        self.assertIn("privatePay", lines[issue["line"] - 1])
        self.assertIn("privateLogin", lines[issue["relatedLine"] - 1])
        self.assertIn(login_key + " 不一致", handoff(broken)["markdown"])
        self.assertIn("configurationChecks", [r["metric"] for r in broken["incremental"]["regressions"]])
        single = plan(ROOT, app, None, "pay-jsapi", {}, review=True)
        self.assertNotIn("configurationChecks", single["steps"][0]["review"])
        self.assertNotIn("同一个非空 AppID", handoff(single, env_checklist=True)["markdown"])
        config.write_text(config.read_text().replace("privatePay", "privateLogin"))
        fixed = review(broken["snapshot"])
        self.assertIn("configurationChecks", [r["metric"] for r in fixed["incremental"]["improvements"]])
        config.unlink()
        config = app / "src/main/resources/application.properties"
        alias = login_key.replace("app-id", "appId")
        for text in (f"wx.pay.appId=privatePay\n#---\n{alias}=privateLogin",
                     f"wx.pay.appId=privatePay\n{alias}=${{CUSTOM_APP}}",
                     f"wx.pay.appId=privatePay\n{alias}=privateLogin\n{alias}=privatePay"):
          config.write_text(text)
          self.assertNotIn("configurationChecks", review()["steps"][1]["review"])
        separate = config.with_name("application-stage.yml")
        separate.write_text(f"{alias}: privateLogin")
        config.write_text("wx.pay.appId=privatePay")
        self.assertNotIn("configurationChecks", review()["steps"][1]["review"])
        separate.unlink()
        config.write_text(f"wx.pay.appId=privatePay\n{alias}=privateLogin")
        issue, = review()["steps"][1]["review"]["configurationChecks"]
        self.assertEqual((issue["scope"], issue["line"], issue["relatedLine"]), ("project", 1, 2))

  def test_multi_tenant_app_ids_are_checked_per_document_without_disclosure(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "build.gradle").write_text(
        "implementation 'com.github.binarywang:wx-java-miniapp-multi-spring-boot-starter:4.8.7.B'")
      config = root / "application.yaml"
      sample = """wx:
  ma:
    apps:
      private-north:
        app-id: '${PRIVATE_APP}'
      private-south:
        appId: ${PRIVATE_APP} # copied
"""
      def run(topic="multi-tenant", baseline=None):
        result = plan(ROOT, root, None, topic, {}, review=True, with_snapshot=True, baseline=baseline)
        report = (json.dumps(result) + handoff(result)["markdown"]).lower()
        self.assertNotRegex(report, r"private(?:[-_]|north|south|value)")
        return result

      config.write_text(sample)
      bad = run()
      issue, = bad["steps"][0]["review"]["configurationChecks"]
      self.assertEqual((issue["code"], issue["key"]), ("duplicateTenantAppId", "wx.ma.apps.{account}.app-id"))
      self.assertEqual((issue["line"], issue["relatedLine"]), (7, 5))
      self.assertIn("AppID", handoff(bad)["markdown"])
      self.assertEqual(run("miniapp-login")["steps"][0]["review"]["configurationChecks"], [issue])
      self.assertNotIn("configurationChecks", run("mp-oauth")["steps"][0]["review"])
      config.write_text(sample.replace("PRIVATE_APP", "PRIVATE_NORTH", 1))
      fixed = run(baseline=bad["snapshot"])
      self.assertIn("configurationChecks", [row["metric"] for row in fixed["incremental"]["improvements"]])
      north = "wx.ma.apps.private-north.app-id"
      south = "wx.ma.apps.private-south.appId"
      config.write_text(north + ": privateValue\n---\n" + south + ": privateValue\n")
      self.assertNotIn("configurationChecks", run()["steps"][0]["review"])
      config.unlink()
      config = root / "application-stage.properties"
      for separator, flagged in (("", True), ("#---\n", False), ("!---\n", False)):
        config.write_text(north + "=privateValue\n" + separator + south + "=privateValue\n")
        checks = run()["steps"][0]["review"].get("configurationChecks", [])
        self.assertEqual(bool(checks), flagged)
        if flagged:
          self.assertEqual(checks[0]["scope"], "profile")
      for value in ("", "${PRIVATE_APP:default}", "${nested:${PRIVATE_APP}}"):
        config.write_text(f"{north}={value}\n{south}={value}\n")
        self.assertNotIn("configurationChecks", run()["steps"][0]["review"])

  def test_multi_account_app_ids_are_isolated_by_product(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      for suffix, filename in (("spring-boot-starter", "application.properties"), ("solon-plugin", "app.properties")):
        (root / "build.gradle").write_text("".join(
          f"implementation 'com.github.binarywang:wx-java-{product}-multi-{suffix}:4.8.7.B'\n"
          for product in ("mp", "miniapp")))
        config = root / filename
        def review(topic):
          result = plan(ROOT, root, None, topic, {}, review=True, with_snapshot=True)
          self.assertNotRegex((json.dumps(result) + handoff(result)["markdown"]).lower(), r"private(-|value)")
          return result["steps"][0]["review"].get("configurationChecks", [])

        mixed = "wx.ma.apps.private-one.appId=privateValue\nwx.mp.apps.private-two.app-id=privateValue\n"
        config.write_text(mixed)
        self.assertFalse(review("multi-account"))
        self.assertFalse(review("multi-tenant"))
        config.write_text(mixed + "wx.mp.apps.private-three.appId=privateValue\n"
                          + "wx.ma.apps.private-four.app-id=privateValue\n")
        for topic, product, lines in (("multi-account", "mp", (3, 2)), ("multi-tenant", "ma", (4, 1))):
          with self.subTest(suffix=suffix, topic=topic):
            issue, = review(topic)
            self.assertEqual(issue["code"], "duplicateTenantAppId")
            self.assertEqual(issue["key"], f"wx.{product}.apps.{{account}}.app-id")
            self.assertEqual((issue["line"], issue["relatedLine"]), lines)
        config.unlink()

  def test_cp_agent_id_range_uses_the_actual_starter_metadata(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      app = folder / "app"
      export_template(compose(ROOT, ["cp-oauth"], maven_sdk="4.8.7.B"), app)
      config = app / "src/main/resources/application-wxjava.yaml"
      example = config.read_text()
      artifact = "wx-java-cp-spring-boot-starter"
      path = folder / (artifact + "-fixture.jar")
      cp = folder / "classpath.txt"
      cp.write_text(str(path))

      def sdk(*types):
        metadata = [{"name": "wx.cp.corp-id"}, {"name": "wx.cp.corp-secret"}]
        metadata.extend({"name": "wx.cp.agent-id", "type": name} for name in types)
        with ZipFile(path, "w") as jar:
          jar.writestr(f"META-INF/maven/com.github.binarywang/{artifact}/pom.properties",
                       f"artifactId={artifact}\nversion=4.8.7.B")
          jar.writestr("META-INF/spring-configuration-metadata.json", json.dumps({"properties": metadata}))
        return LocalSdk(cp)

      def review(local, value):
        config.write_text(example.replace("${WX_CP_AGENT_ID}", value))
        result = plan(ROOT, app, local, "cp-oauth", {}, review=True, with_snapshot=True)
        self.assertNotIn(value, json.dumps(result) + handoff(result)["markdown"])
        return result

      integer = sdk("java.lang.Integer")
      for value in ("2147483648", "-2147483649", "+002147483648"):
        result = review(integer, value)
        check, = result["steps"][0]["review"]["configurationChecks"]
        self.assertEqual(check["code"], "invalidAgentId")
        self.assertIn("Integer", handoff(result)["markdown"])
        self.assertEqual(result["snapshot"]["scenarios"]["cp-oauth"]["gaps"]["configurationChecks"], 1)
      for value in ("2147483647", "-2147483648", "${APP_AGENT:2147483648}"):
        self.assertNotIn("configurationChecks", review(integer, value)["steps"][0]["review"])
      for local in (sdk("java.lang.Long"), sdk("java.lang.Integer", "java.lang.Long"), sdk("unknown.Type"), None):
        self.assertNotIn("configurationChecks", review(local, "2147483648")["steps"][0]["review"])
        self.assertIn("configurationChecks", review(local, "9223372036854775808")["steps"][0]["review"])

  def test_review_separates_blank_settings_from_missing_keys_and_runtime_placeholders(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "build.gradle").write_text("plugins { id 'org.springframework.boot' version '2.5.15' }")
      config = project / "application-dev.yml"

      def review(scenario, source):
        config.write_text(source)
        result = plan(ROOT, project, None, scenario, {}, review=True, with_snapshot=True)
        self.assertNotIn("private-value", json.dumps(result) + handoff(result)["markdown"])
        return result["steps"][0]["review"], result["snapshot"]["scenarios"][scenario]["gaps"]

      base = "wx:\n  miniapp:\n    appid: ${WX_MA_APP_ID}\n    secret: "
      for blank in ("", "# private-value", "''", '"   " # private-value', "~", "null"):
        with self.subTest(blank=blank):
          report, gaps = review("miniapp-login", base + blank)
          self.assertEqual((gaps["missingKeys"], gaps["configurationChecks"]), (0, 1))
          check, = report["configurationChecks"]
          self.assertEqual((check["key"], check["line"], check["scope"], check["code"]),
                           ("wx.miniapp.secret", 4, "profile", "emptySetting"))
      for value in ("${WX_MA_SECRET:}", "'null'", "\n      ${WX_MA_SECRET}", "|\n      private-value"):
        report, _ = review("miniapp-login", base + value)
        self.assertNotIn("configurationChecks", report)
      config = config.rename(project / "application.properties")
      report, _ = review("miniapp-login", "wx.miniapp.secret=  \n")
      self.assertEqual(report["configurationChecks"][0]["code"], "emptySetting")
      report, _ = review("pay-refund", "wx.pay.refund-notify-url=\n")
      self.assertNotIn("configurationChecks", report)
      config = config.rename(project / "application.yaml")
      report, _ = review("pay-refund", "wx.pay.refund-notify-url:\n---\nspring.config.activate.on-profile: dev\n"
                         "wx.pay.refund-notify-url: ${WX_PAY_NOTIFY_URL}\n")
      check, = report["configurationChecks"]
      self.assertEqual((check["code"], check["line"]), ("callbackPlaceholderMismatch", 4))

  def test_review_flags_another_setting_of_the_same_starter_without_values(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "app"
      export_template(compose(ROOT, ["mp-message", "pay-jsapi"], maven_sdk="4.8.7.B"), project)
      config = project / "src/main/resources/application-wxjava.yaml"
      sample = config.read_text()

      def review(name, baseline=None):
        result = plan(ROOT, project, None, name, {}, review=True, with_snapshot=True, baseline=baseline)
        for hidden in ("private-value", "WX_CUSTOM_APP"):
          self.assertNotIn(hidden, json.dumps(result) + handoff(result, env_checklist=True)["markdown"])
        return result

      config.write_text(sample.replace("${WX_MP_SECRET}", "'${WX_MP_TOKEN:private-value}'")
                        .replace("${WX_MP_TOKEN}", "${WX_MP_SECRET}")
                        .replace("${WX_PAY_PRIVATE_KEY_PATH}", "${WX_PAY_PUBLIC_KEY_PATH}")
                        .replace("${WX_PAY_APP_ID}", "${WX_MP_APP_ID}"))
      broken = review("mp-message")
      checks = broken["steps"][0]["review"]["configurationChecks"]
      self.assertEqual([c["key"] for c in checks], ["wx.mp.secret", "wx.mp.token"])
      self.assertTrue(all(c["code"] == "placeholderMismatch" and c["scope"] == "profile" for c in checks))
      issue, = review("mp-oauth")["steps"][0]["review"]["configurationChecks"]
      self.assertEqual(issue["key"], "wx.mp.secret")
      issue, = review("pay-jsapi")["steps"][0]["review"]["configurationChecks"]
      self.assertEqual(issue["key"], "wx.pay.private-key-path")
      config.write_text(sample.replace("${WX_MP_APP_ID}", "${WX_CUSTOM_APP:private-value}"))
      fixed = review("mp-message", broken["snapshot"])
      self.assertNotIn("configurationChecks", fixed["steps"][0]["review"])
      self.assertIn("configurationChecks", [item["metric"] for item in fixed["incremental"]["improvements"]])

  def test_shared_callback_targets_are_local_to_one_startup_document(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      app = project / "app"
      lib = project / "lib"
      lib.mkdir()
      (lib / "pom.xml").write_text("<project/>")
      export_template(compose(ROOT, ["pay-native", "pay-notify", "pay-refund", "pay-refund-query",
                                     "pay-refund-notify"], maven_sdk="4.8.7.B"), app)
      config = app / "src/main/resources/application-wxjava.yaml"
      original = config.read_text()
      url = "https://private-host.example.org/gateway?source=private-value"
      shared = original.replace("${WX_PAY_NOTIFY_URL}", url).replace("${WX_PAY_REFUND_NOTIFY_URL:}", url)
      (lib / "application.yaml").write_text(shared)
      (app / "src/test/resources").mkdir(parents=True, exist_ok=True)
      (app / "src/test/resources/application.yaml").write_text(shared)

      def review(channel="native", refund="full", baseline=None):
        answers = dict(merchant="direct", channel=channel, refund=refund, sharing="no")
        result = plan(ROOT, project, None, "payment", answers, build="app/pom.xml", include_builds=["lib/pom.xml"],
                      review=True, with_snapshot=True, baseline=baseline)
        for private in ("private-host", "private-value", "CUSTOM_HOOK"):
          self.assertNotIn(private, json.dumps(result) + handoff(result, env_checklist=True)["markdown"])
        checks = [(step["scenario"], issue) for step in result["steps"]
                  for issue in step["review"].get("configurationChecks", []) if issue["code"] == "sharedCallbackTarget"]
        return result, checks

      initial, checks = review()
      self.assertFalse(checks)
      config.write_text(shared)
      broken, checks = review(baseline=initial["snapshot"])
      (scenario, issue), = checks
      self.assertEqual((scenario, issue["scope"], issue["key"], issue["relatedKey"]),
                       ("pay-refund", "profile", "wx.pay.refund-notify-url", "wx.pay.notify-url"))
      self.assertEqual(issue["file"], config.relative_to(project).as_posix())
      self.assertIn("refund-notify-url", shared.splitlines()[issue["line"] - 1])
      self.assertIn("notify-url:", shared.splitlines()[issue["relatedLine"] - 1])
      self.assertIn("网关共用入口", handoff(broken)["markdown"])
      self.assertIn("configurationChecks", [row["metric"] for row in broken["incremental"]["regressions"]])
      self.assertFalse(review(channel="existing")[1])
      self.assertFalse(review(refund="no")[1])
      config.write_text(original)
      fixed, checks = review(baseline=broken["snapshot"])
      self.assertFalse(checks)
      self.assertIn("configurationChecks", [row["metric"] for row in fixed["incremental"]["improvements"]])
      config.unlink()
      config = config.with_name("application.properties")
      pay = "wx.pay.notifyUrl=${CUSTOM_HOOK}"
      refund = "wx.pay.refund-notify-url=${CUSTOM_HOOK:}"
      config.write_text(refund + "\n" + pay)
      (_, issue), = review(refund="yes")[1]
      self.assertEqual((issue["scope"], issue["line"], issue["relatedLine"]), ("project", 1, 2))
      for text in (pay + "\n#---\n" + refund, pay + "\n" + pay + "\n" + refund,
                   pay + "\n" + refund.replace("CUSTOM_HOOK", "OTHER"), pay + "\nwx.pay.refundNotifyUrl="):
        config.write_text(text)
        self.assertFalse(review()[1])
      config.write_text(pay)
      config.with_name("application-stage.properties").write_text(refund)
      self.assertFalse(review()[1])

  def test_swapped_callback_routes_are_checked_only_on_outbound_requests(self):
    with tempfile.TemporaryDirectory() as tmp:
      app = Path(tmp) / "app"
      export_template(compose(ROOT, ["pay-jsapi", "pay-notify", "pay-refund", "pay-refund-query",
                                     "pay-refund-notify"], maven_sdk="4.8.7.B"), app)
      config = app / "src/main/resources/application-wxjava.yaml"
      sample = config.read_text()
      base = "https://private-host.example.org/private-path/wechat/pay/"
      payment = base + "notify"
      refund = base + "refunds/notify"

      def review(pay_url, refund_url, baseline=None):
        config.write_text(sample.replace("${WX_PAY_NOTIFY_URL}", pay_url)
                          .replace("${WX_PAY_REFUND_NOTIFY_URL:}", refund_url))
        result = plan(ROOT, app, None, "payment", dict(merchant="direct", channel="jsapi-bound",
                      refund="full", sharing="no"), review=True, with_snapshot=True, baseline=baseline)
        for private in ("private-host", "private-path", "private-query"):
          self.assertNotIn(private, json.dumps(result) + handoff(result)["markdown"])
        return result

      original = review(payment, refund)
      broken = review(refund + "/?id=private-query", payment, original["snapshot"])
      for step in broken["steps"]:
        name = step["scenario"]
        if name in ("pay-jsapi", "pay-refund"):
          check, = step["review"]["configurationChecks"]
          key = "notify-url" if name == "pay-jsapi" else "refund-notify-url"
          self.assertEqual((check["key"], check["code"]), ("wx.pay." + key, "callbackRouteMismatch"))
          self.assertTrue(config.read_text().splitlines()[check["line"] - 1].strip().startswith(key + ":"))
        else:
          self.assertNotIn("configurationChecks", step["review"])
      self.assertIn("是否填反", handoff(broken)["markdown"])
      self.assertEqual(sum(r["metric"] == "configurationChecks" for r in broken["incremental"]["regressions"]), 2)
      fixed = review(payment, refund, broken["snapshot"])
      self.assertEqual(sum(r["metric"] == "configurationChecks" for r in fixed["incremental"]["improvements"]), 2)
      for value in (payment + "?next=/wechat/pay/refunds/notify", refund + "-custom",
                    "${CUSTOM_URL}/wechat/pay/refunds/notify", "https://[invalid/wechat/pay/refunds/notify"):
        self.assertNotIn("configurationChecks", review(value, refund)["steps"][0]["review"])

  def test_callback_comparison_uses_selected_template_routes(self):
    from completeness import opposite_callback_paths
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      for scenario, stem, route in (("pay-notify", "PayNotify", "/v1/payment"),
                                    ("pay-refund-notify", "PayRefundNotify", "/v1/refund")):
        relative = Path("docs/ai/templates") / scenario / (stem + "Controller.java")
        target = root / relative
        target.parent.mkdir(parents=True)
        target.write_text(re.sub(r'@PostMapping\("[^"]+"\)', f'@PostMapping("{route}")', (ROOT / relative).read_text()))
      self.assertEqual(opposite_callback_paths(root, ["pay-native"]),
                       {"wx.pay.notifyurl": "/v1/refund", "wx.pay.refundnotifyurl": "/v1/payment"})
      target.unlink()
      self.assertEqual(opposite_callback_paths(root, ["pay-refund"]), {})

  def test_payment_callback_checks_are_scoped_to_each_operation(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "app"
      export_template(compose(ROOT, ["pay-jsapi", "pay-refund"], maven_sdk="4.8.7.B"), project)
      config = project / "src/main/resources/application-wxjava.yaml"
      def checks(name):
        result = plan(ROOT, project, None, name, {}, review=True, with_snapshot=True)
        self.assertNotIn("private-value", json.dumps(result))
        return result["steps"][0]["review"].get("configurationChecks", [])

      sample = config.read_text()
      config.write_text(sample.replace("${WX_PAY_NOTIFY_URL}", "${WX_PAY_REFUND_NOTIFY_URL:private-value}")
                        .replace("${WX_PAY_REFUND_NOTIFY_URL:}", "${WX_PAY_NOTIFY_URL}"))
      for name, key in (("pay-jsapi", "notify-url"), ("pay-refund", "refund-notify-url")):
        issue, = checks(name)
        self.assertEqual((issue["key"], issue["code"]), ("wx.pay." + key, "callbackPlaceholderMismatch"))
      for name in ("pay-refund-query", "pay-notify"):
        self.assertFalse(checks(name))
      config.write_text(sample.replace("${WX_PAY_NOTIFY_URL}", "${private-value}"))
      self.assertFalse(checks("pay-jsapi"))
      self.assertFalse(checks("pay-refund"))
      config.with_suffix(".properties").write_text("wx.pay.refundNotifyUrl=${WX_PAY_MCH_ID:private-value}")
      issue, = checks("pay-refund")
      self.assertEqual((issue["key"], issue["code"]), ("wx.pay.refund-notify-url", "placeholderMismatch"))
      self.assertFalse(checks("pay-refund-query"))

  def test_only_included_module_declares_sdk(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "build.gradle").write_text('plugins { id("org.springframework.boot") version "2.1.5.RELEASE" }')
      lib = root / "private-core"
      lib.mkdir()
      (lib / "build.gradle").write_text('implementation("com.github.binarywang:weixin-java-miniapp:4.1.0")')

      def run(topic, *include):
        return plan(ROOT, root, None, topic, {}, build="build.gradle", include_builds=list(include), review=True)

      included = "private-core/build.gradle"
      self.assertEqual(run("miniapp-login")["dependencies"][0]["action"], "consider")
      self.assertEqual(run("pay-refund", included)["dependencies"][0]["action"], "consider")
      result = run("miniapp-login", included)
      item, = result["dependencies"]
      self.assertEqual(item["action"], "review")
      self.assertIsNone(item["artifact"])
      self.assertFalse(item["existing"])
      self.assertNotIn("configurationExample", item)
      self.assertEqual(result["steps"][0]["review"]["dependency"], "unconfirmed")
      text = handoff(result)["markdown"]
      self.assertIn("weixin-java-miniapp", text)
      self.assertIn("4.1.0", text)
      self.assertNotIn("private-core", text)
      self.assertNotIn("wx-java-miniapp-spring-boot-starter", text)
      (root / "build.gradle").write_text('api("com.github.binarywang:weixin-java-miniapp:4.8.0")')
      self.assertEqual(run("miniapp-login", included)["dependencies"][0]["action"], "reuse")

  def test_cross_module_review(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "pom.xml").write_text("<project/>")
      lib = root / "payments"
      lib.mkdir()
      (lib / "build.gradle.kts").write_text('implementation("com.github.binarywang:weixin-java-pay:2.0")')
      header = "import com.github.binarywang.wxpay.service.WxPayService; "
      (lib / "Gateway.java").write_text("package pay; " + header +
        "public class Gateway { WxPayService pay; public void refund() { pay.refundV3(request); } }")
      (root / "Order.java").write_text("import pay.Gateway; class Order { Gateway gateway; "
                                      "void run() { request.setOutRefundNo(id); gateway.refund(); } }")
      (lib / "other").mkdir()
      (lib / "other/pom.xml").write_text("<project/>")
      (lib / "other/Gateway.java").write_bytes((lib / "Gateway.java").read_bytes())
      (root / "alias").symlink_to(lib, target_is_directory=True)
      xml = '<testsuite><testcase classname="PayTest" name="run">{}</testcase></testsuite>'
      for folder, output, failure in [(root, "target/surefire-reports", "<failure/>"),
                                      (lib, "build/test-results/test", "")]:
        (folder / "src/test").mkdir(parents=True)
        (folder / "src/test/PayTest.java").write_text(header +
          "class PayTest { @Test void run(WxPayService pay) { pay.refundV3(req); } }")
        (folder / output).mkdir(parents=True)
        (folder / output / "TEST-PayTest.xml").write_text(xml.format(failure))

      def run(*included):
        return plan(ROOT, root, None, "pay-refund", {}, build="pom.xml", review=True, include_builds=list(included))

      self.assertFalse(run()["steps"][0]["review"]["business"]["sites"])
      result = run("payments/build.gradle.kts")
      self.assertEqual(result["project"]["build"], "pom.xml")
      self.assertEqual(result["includedProjects"][0]["build"], "payments/build.gradle.kts")
      review = result["steps"][0]["review"]
      self.assertEqual(review["dependency"], "unconfirmed")
      self.assertEqual([row["file"] for row in review["business"]["sites"]], ["payments/Gateway.java"])
      self.assertEqual(review["business"]["traces"]["paths"][0]["calls"][0]["file"], "Order.java")
      self.assertEqual({item["build"]: item["methods"][0]["execution"]["status"] for item in review["testCandidates"]},
                       {"pom.xml": "failed", "payments/build.gradle.kts": "passed"})
      for invalid in ("pom.xml", "../pom.xml", "alias/build.gradle.kts", "payments", "missing/pom.xml"):
        with self.subTest(invalid=invalid), self.assertRaises(ValueError):
          run(invalid)
      with self.assertRaises(ValueError):
        run("payments/build.gradle.kts", "payments/build.gradle.kts")

  def test_method_evidence(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "build.gradle.kts").touch()
      tests = root / "src/test/java"
      tests.mkdir(parents=True)
      source = tests / "DemoTest.java"
      source.write_text("""package shop;
import com.github.binarywang.wxpay.service.WxPayService;
class DemoTest {
  WxPayService pay;
  void helper() { pay.parseOrderNotifyV3Result(raw, header); }
  @Test void unrelated() { assertEquals(amount.getCurrency(), code); }
  @org.junit.jupiter.api.Test
  void hiddenName() {
    when(pay.parseOrderNotifyV3Result(raw, header)).thenReturn(notice);
    // assertTrue(false);
    String text = "assertEquals(getTransactionId(), secret)";
    assertEquals(1000, actual.getAmount().getTotal());
    verify(ledger, never()).creditIfPending(any());
    mvc.perform(request).andExpect(status().isBadRequest());
  }
  @ParameterizedTest void another(String v) {
    assertThrows(Exception.class, () -> pay.parseOrderNotifyV3Result(v, header));
  }
  @Test void onlyMock() { when(pay.parseOrderNotifyV3Result(raw, header)).thenReturn(result); }
  @Test void justVerify() { verify(pay).parseOrderNotifyV3Result(raw, header); }
}""")
      reports = root / "build/test-results/test"
      reports.mkdir(parents=True)
      report = reports / "TEST-DemoTest.xml"
      report.write_text('<testsuite><testcase classname="shop.DemoTest" name="hiddenName()"/>'
                        '<testcase classname="shop.DemoTest" name="another(secret)"/>'
                        '<testcase classname="shop.DemoTest" name="unrelated"><failure/></testcase></testsuite>')

      def review():
        return plan(ROOT, root, None, "pay-notify", {}, review=True)["steps"][0]["review"]

      row = review()
      self.assertNotIn("hiddenName", json.dumps(row))
      self.assertNotIn("secret", json.dumps(row))
      candidate, = row["testCandidates"]
      self.assertEqual(candidate["execution"]["status"], "failed")
      first, second, third, fourth = candidate["methods"]
      self.assertEqual((candidate["line"], first["line"]), (9, 8))
      self.assertEqual(first["calls"], [{"line": 9, "kind": "stub"}])
      self.assertEqual(first["assertions"], [
        {"kind": "equality", "line": 12, "checks": ["notify_amount"]},
        {"kind": "interaction", "line": 13, "checks": ["notify_once"]},
        {"kind": "http", "line": 14, "checks": []}])
      self.assertEqual(first["execution"]["status"], "passed")
      self.assertEqual(second["execution"]["status"], "unknown")
      self.assertEqual(second["assertions"][0]["kind"], "exception")
      self.assertEqual(second["calls"][0]["kind"], "direct")
      self.assertFalse(third["assertions"])
      self.assertEqual(fourth["calls"][0]["kind"], "verify")
      self.assertTrue(any("断言" in text for text in row["pending"]))
      os.utime(report, (1, 1))
      self.assertEqual(review()["testCandidates"][0]["methods"][0]["execution"]["status"], "stale")
      source.write_text(source.read_text().split("  @org.junit")[0] + "}")
      self.assertFalse(review()["testCandidates"])

  def test_verify_sdk_subservice_for_void_calls(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "pom.xml").write_text("<project/>")
      tests = project / "src/test/java"
      tests.mkdir(parents=True)
      source = tests / "SendTest.java"
      before = """import cn.binarywang.wx.miniapp.api.WxMaService;
class SendTest {
  @Test void denied(WxMaService wx) {
    verify(wx.getSubscribeService(), Mockito.never()).sendSubscribeMsg(any());
    verify(wx.getMsgService()).sendKefuMsg(any());
    verify(untyped.getSubscribeService()).sendSubscribeMsg(any());
  }
"""
      def candidates():
        step, = plan(ROOT, project, None, "miniapp-subscribe", {}, review=True)["steps"]
        return step["review"]["testCandidates"]

      source.write_text(before + "}")
      self.assertFalse(candidates())
      source.write_text(before + """  @Test void accepted(WxMaService wx) {
    Mockito.verify(wx
        .getSubscribeService(), times(1)).sendSubscribeMsg(captor.capture());
  }
}""")
      candidate, = candidates()
      denied, accepted = candidate["methods"]
      self.assertEqual(denied["calls"], [{"line": 4, "kind": "never"}])
      self.assertEqual(accepted["calls"], [{"line": 9, "kind": "verify"}])
      self.assertEqual(accepted["assertions"][0]["kind"], "interaction")

  def test_negative_verification_does_not_cover_a_separate_operation(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "pom.xml").write_text("<project/>")
      tests = project / "src/test/java"
      tests.mkdir(parents=True)
      source = tests / "CheckTest.java"
      for mode in ("never()", "times(0)", "Mockito.times( 0 )"):
        source.write_text("""import com.github.binarywang.wxpay.service.WxPayService;
          class CheckTest {
            @Test void check(WxPayService pay) {
              when(pay.refundQueryV3(no)).thenReturn(result);
              verify(pay, MODE).refundV3(any());
            }
          }""".replace("MODE", mode))
        def tests_for(scenario):
          step, = plan(ROOT, project, None, scenario, {}, review=True)["steps"]
          return step["review"]["testCandidates"]
        self.assertFalse(tests_for("pay-refund"), mode)
        query, = tests_for("pay-refund-query")
        self.assertEqual(query["methods"][0]["assertions"][0]["kind"], "interaction")

  def test_proxy_native_and_starter_configuration(self):
    for topic in ("公众号 HTTP 代理", "公众号出口代理", "公众号出站代理"):
      step, = plan(ROOT, None, None, topic, {})["steps"]
      self.assertEqual(step["template"]["path"], "templates/http-proxy")
    for topic in ("小程序 HTTP 代理", "微信支付出站代理", "公众号回调反向代理"):
      with self.subTest(topic=topic), self.assertRaises(ValueError):
        plan(ROOT, None, None, topic, {})
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      starter = "wx-java-mp-spring-boot-starter"
      (project / "build.gradle").write_text(f"implementation 'com.github.binarywang:{starter}:{version}'")
      cp = project / "classpath.txt"
      modules = ("weixin-java-common", "weixin-java-mp", "spring-boot-starters/" + starter)
      cp.write_text("\n".join(str(ROOT / m / "target" / f"{Path(m).name}-{version}.jar") for m in modules))
      sdk = LocalSdk(cp)
      def review():
        return plan(ROOT, project, sdk, "http-proxy", {}, review=True)
      result = review()
      step, = result["steps"]
      self.assertNotIn("template", step)
      self.assertEqual(step["examples"], [])
      dep, = result["dependencies"]
      self.assertEqual((dep["action"], dep["unconfirmedKeys"]), ("reuse", []))
      yaml = dep["configurationExample"]
      self.assertIn("http-proxy-host: ${WX_MP_PROXY_HOST}", yaml)
      self.assertIn("http-proxy-port: ${WX_MP_PROXY_PORT}", yaml)
      self.assertNotIn("WX_MP_TOKEN", yaml)
      self.assertIn("wx.mp.config-storage.http-proxy-host", handoff(result, env_checklist=True)["markdown"])
      config = project / "application.yml"
      config.write_text(yaml.replace("${WX_MP_PROXY_HOST}", "https://private-target/path")
                        .replace("${WX_MP_PROXY_PORT}", "65536"))
      bad = review()
      self.assertNotIn("private-target", json.dumps(bad))
      self.assertEqual({row["code"] for row in bad["steps"][0]["review"]["configurationChecks"]},
                       {"invalidProxyHost", "invalidProxyPort"})
      for port in ("1", "65535", "${CUSTOM_PORT}"):
        config.write_text(yaml.replace("${WX_MP_PROXY_PORT}", port))
        self.assertFalse(review()["steps"][0]["review"].get("configurationChecks"))
      config.write_text(yaml.replace("${WX_MP_PROXY_PORT}", "0"))
      self.assertEqual(review()["steps"][0]["review"]["configurationChecks"][0]["code"], "invalidProxyPort")
      other = plan(ROOT, project, sdk, "mp-menu", {}, review=True)
      self.assertNotIn("http-proxy", other["dependencies"][0]["configurationExample"])

  def test_native_redis_export_and_review(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "app"
      export = compose(ROOT, ["shared-redis"], maven_sdk="4.8.7.B", java_package="com.shop.wechat")
      self.assertEqual([row["role"] for row in export["files"]], ["service", "test", "build"])
      self.assertEqual(export["starters"], [])
      self.assertNotIn("starterTest", export["maven"])
      self.assertNotIn("spring-boot-starter", export["files"][-1]["content"])
      export_template(export, project)
      def review():
        step, = plan(ROOT, project, None, "shared-redis", {}, review=True)["steps"]
        return step["review"]
      report = review()
      site, = report["business"]["sites"]
      self.assertTrue({"WxMpRedisConfigImpl", "appId", "redisPrefix"} <= site["observed"].keys())
      candidate, = report["testCandidates"]
      self.assertFalse(candidate["truncated"])
      self.assertEqual(len(candidate["methods"]), 4)
      self.assertIn("redis_isolation", {check for method in candidate["methods"]
                                        for row in method["assertions"] for check in row["checks"]})
      test = project / export["files"][1]["path"]
      test.write_text(test.read_text().replace("isA(WxMpRedisConfigImpl.class)", "any()"))
      self.assertFalse(review()["testCandidates"])
    for role in ("controller", "config"):
      with self.assertRaisesRegex(ValueError, "原生 Java"):
        compose(ROOT, ["shared-redis"], role)
    with self.assertRaisesRegex(ValueError, "单独导出"):
      compose(ROOT, ["shared-redis", "mp-menu"])

  def test_template_assertions(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "pom.xml").write_text("<project/>")
      tests = project / "src/test/java"
      tests.mkdir(parents=True)
      for scenario in TEMPLATES:
        sample, = (ROOT / "docs/ai/templates" / scenario).glob("*Test.java")
        (tests / sample.name).write_bytes(sample.read_bytes())
        step = plan(ROOT, project, None, scenario, {}, review=True)["steps"][0]
        candidate, = (hit for hit in step["review"]["testCandidates"] if Path(hit["file"]).name == sample.name)
        self.assertFalse(candidate["truncated"])
        expected = sum(line.strip() == "@Test" for line in sample.read_text().splitlines())
        self.assertGreaterEqual(expected, 2, scenario)
        if scenario == "pay-refund":
          # Serialization and concurrent storage tests exercise the service directly, without MockMvc.
          self.assertEqual(expected, 4)
          lines = sample.read_text().splitlines()
          self.assertEqual([lines[m["line"] - 1].strip().split("(")[0] for m in candidate["methods"]],
                           ["public void submitApprovedAmountOnce", "public void queryOriginalRefundAfterTimeout"])
        else:
          self.assertEqual(len(candidate["methods"]), expected, scenario)
        for method in candidate["methods"]:
          self.assertIn("http", [item["kind"] for item in method["assertions"]])
          kinds = {item["kind"] for item in method["calls"]}
          if scenario in ("miniapp-subscribe", "cp-robot"):
            self.assertEqual(kinds, {"never"} if method is candidate["methods"][1] else {"verify"})
          elif scenario == "cp-customers" and method in candidate["methods"][1::2]:
            self.assertEqual(kinds, {"never"})
          elif scenario == "mp-message" and method in candidate["methods"][1:4]:
            # Encrypted messages and missing or malformed keys never use plaintext signature verification.
            self.assertEqual(kinds, {"never"})
          elif scenario in ("miniapp-code", "open-miniapp", "store-delivery") and method in candidate["methods"][1:3]:
            self.assertEqual(kinds, {"never"})
          elif scenario == "miniapp-phone" and method is candidate["methods"][0]:
            # The successful exchange runs the real SDK method and mocks only the HTTP transport.
            self.assertEqual(kinds, {"verify"})
          elif (scenario in ("miniapp-logistics", "miniapp-content", "mp-js-sdk", "mp-subscribe", "mp-template", "mp-tags",
                             "mp-menu", "cp-directory", "store-product", "store-after-sale", "store-order", "open-mp", "open-authorize", "pay-transfer", "pay-bill", "pay-native", "pay-h5", "pay-app") and method is candidate["methods"][1]):
            self.assertEqual(kinds, {"never"})
          elif scenario in ("pay-order-query", "pay-refund-query", "pay-profit-sharing-query") and method is candidate["methods"][0]:
            self.assertEqual(kinds, {"never"})
          else:
            self.assertIn("stub", kinds)
          self.assertEqual(method["execution"]["status"], "unknown")
        checks = {key for method in candidate["methods"] for item in method["assertions"] for key in item["checks"]}
        if scenario == "miniapp-subscribe":
          self.assertIn("subscribe_consent", checks)
        if scenario == "miniapp-logistics":
          self.assertIn("parcel_owner", checks)
        if scenario == "miniapp-content":
          self.assertIn("content_decision", checks)
        if scenario == "miniapp-code":
          self.assertIn("code_target", checks)
        if scenario == "mp-js-sdk":
          self.assertIn("js_page", checks)
        if scenario == "pay-jsapi":
          self.assertTrue({"pay_channel", "order_amount", "jsapi_payer", "jsapi_launch"} <= checks)
        if scenario == "pay-h5":
          self.assertTrue({"pay_channel", "order_amount", "h5_scene"} <= checks)
        if scenario == "pay-app":
          self.assertIn("app_launch", checks)
        if scenario in ("pay-native", "pay-h5", "pay-app"):
          self.assertTrue({"pay_channel", "order_amount"} <= checks)
          self.assertNotIn("jsapi_payer", checks)
        if scenario == "store-delivery":
          self.assertIn("delivery_limit", checks)
        if scenario == "store-after-sale":
          self.assertIn("after_sale", checks)
        if scenario == "store-product":
          self.assertIn("product_snapshot", checks)
        if scenario == "store-order":
          self.assertIn("store_order", checks)
        if scenario == "pay-order-query":
          self.assertTrue({"query_order", "query_status"} <= checks)
        if scenario == "pay-refund":
          self.assertTrue({"refund_once", "refund_balance"} <= checks)
        if scenario == "pay-refund-query":
          self.assertIn("refund_snapshot", checks)
        if scenario == "pay-refund-notify":
          self.assertTrue({"refund_headers", "refund_event_once"} <= checks)

  def test_app_checkout_uses_mobile_launch_fields_and_shared_payment_configuration(self):
    review = self.check_checkout("微信 APP 支付", "pay-app")
    observed = review["business"]["sites"][0]["observed"]
    self.assertTrue({"getPartnerId", "getPrepayId", "getPackageValue", "getSign"} <= set(observed))

  def test_h5_checkout_uses_server_scene_and_shared_payment_configuration(self):
    review = self.check_checkout("微信外手机浏览器支付", "pay-h5")
    observed = review["business"]["sites"][0]["observed"]
    self.assertTrue({"setPayerClientIp", "setSceneInfo", "setH5Info"} <= set(observed))

  def test_native_checkout_and_status_share_one_payment_configuration(self):
    self.check_checkout("PC 网站扫码支付", "pay-native")

  def check_checkout(self, phrase, expected):
    step, = plan(ROOT, None, None, phrase, {})["steps"]
    self.assertEqual(step.get("template", {}).get("path"), "templates/" + expected)
    scenarios = [step["scenario"], "pay-order-query", "pay-notify"]
    exported = compose(ROOT, scenarios, maven_sdk="4.8.7.B")
    self.assertEqual(exported["starters"], ["wx-java-pay-spring-boot-starter"])
    config, = [row["content"] for row in exported["files"] if row["role"] == "config"]
    self.assertEqual(config.count("WX_PAY_NOTIFY_URL"), 1)
    self.assertNotIn("WX_PAY_REFUND_NOTIFY_URL", config)
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp) / "web"
      export_template(exported, project)
      reviews = {}
      for channel in ("pay-native", "pay-jsapi", "pay-h5", "pay-app"):
        step, = plan(ROOT, project, None, channel, {}, review=True)["steps"]
        reviews[channel] = step["review"]
        self.assertEqual(bool(reviews[channel]["testCandidates"]), channel == expected)
        self.assertEqual(bool(reviews[channel]["business"]["sites"]), channel == expected)
      return reviews[expected]

  def test_handoff_distinguishes_incomplete_methods_and_class_failures(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "pom.xml").write_text("<project/>")
      tests = root / "src/test/java"
      tests.mkdir(parents=True)
      (tests / "LoginTest.java").write_text("""import cn.binarywang.wx.miniapp.api.WxMaService;
class LoginTest {
  @Test void privateOne(WxMaService ma) { ma.getUserService().getSessionInfo(null); }
  @Test void privateTwo(WxMaService ma) { ma.getUserService().getSessionInfo(null); }
}""")
      folder = root / "target/surefire-reports"
      folder.mkdir(parents=True)
      xml = folder / "TEST-LoginTest.xml"

      def render():
        result = plan(ROOT, root, None, "miniapp-login", {}, review=True)
        text = handoff(result)["markdown"]
        self.assertNotIn("private", text)
        self.assertNotIn("LoginTest", text)
        return text

      passed = '<testcase classname="LoginTest" name="privateOne"/>'
      skipped = '<testcase classname="LoginTest" name="privateOne"><skipped/></testcase>'
      failed = '<testcase classname="LoginTest" name="privateOther"><failure>private</failure></testcase>'
      xml.write_text("<testsuite>" + passed + failed + "</testsuite>")
      text = render()
      for phrase in ("通过 1 个", "未匹配 1 个", "1 个候选测试类", "历史报告"):
        self.assertIn(phrase, text)
      xml.write_text("<testsuite>" + passed + skipped + skipped.replace("One", "Two") + "</testsuite>")
      text = render()
      self.assertIn("部分跳过 1 个", text)
      self.assertIn("全部跳过 1 个", text)
      duplicate = folder / "TEST-copy.xml"
      duplicate.write_bytes(xml.read_bytes())
      stamp = xml.stat().st_mtime_ns
      os.utime(duplicate, ns=(stamp, stamp))
      self.assertIn("报告冲突 2 个", render())
      duplicate.write_text("<invalid>")
      self.assertIn("1 份报告未读取", render())

  def test_report_evidence(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "pom.xml").write_text("<project/>")
      tests = root / "src/test/java"
      tests.mkdir(parents=True)
      java = tests / "DemoTest.java"
      java.write_text("package shop; import cn.binarywang.wx.miniapp.api.WxMaService; "
                      "class DemoTest { @Test void login(WxMaService ma) { ma.getUserService().getSessionInfo(null); }}")
      directory = root / "target/surefire-reports"
      directory.mkdir(parents=True)
      report = directory / "TEST-TestSuite.xml"

      def check(status):
        row = plan(ROOT, root, None, "miniapp-login", {}, review=True)["steps"][0]["review"]
        self.assertNotIn("secret-data", json.dumps(row))
        execution = row["testCandidates"][0]["execution"]
        self.assertEqual(execution["status"], status)
        return row

      def write(*cases):
        report.write_text('<testsuite><testcase classname="other.DemoTest"><failure/></testcase>' +
                          ''.join('<testcase classname="shop.DemoTest" name="secret-data">' + case +
                                  '</testcase>' for case in cases) + '</testsuite>')

      write()
      check("unknown")
      for status, case in [("passed", ""), ("skipped", "<skipped/>"), ("flaky", "<flakyError/>"),
                           ("failed", "<error/>"), ("failed", "<failure>secret-data</failure>")]:
        write(case)
        check(status)
      with patch("reports.MAX_FILE", 1):
        self.assertEqual(check("unknown")["ignoredReports"], 1)
      with patch("reports.MAX_TOTAL", 1):
        self.assertEqual(check("unknown")["ignoredReports"], 1)
      write("", "<skipped/>")
      check("partial")
      os.utime(report, (1, 1))
      check("stale")
      report.write_text("<testsuite>")
      self.assertEqual(check("unknown")["ignoredReports"], 1)
      report.write_text('<!DOCTYPE testsuite><testsuite/>')
      self.assertEqual(check("unknown")["ignoredReports"], 1)
      write("")
      extra = root / "target/failsafe-reports"
      extra.mkdir()
      copy = extra / report.name
      copy.write_bytes(report.read_bytes())
      os.utime(copy, ns=(report.stat().st_mtime_ns,) * 2)
      check("ambiguous")
      copy.unlink()
      copy.symlink_to(report)
      self.assertEqual(check("passed")["ignoredReports"], 1)

  def test_verified_plan(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      (project / "build.gradle").write_text(f"implementation 'com.github.binarywang:weixin-java-miniapp:{version}'")
      cp = ROOT / "spring-boot-starters/wx-java-miniapp-spring-boot-starter/target/ai-classpath.txt"
      result = plan(ROOT, project, LocalSdk(cp), "login", {"entry": "miniapp"}, verify=True)
      self.assertEqual(result["status"], "ready", result["notes"])
      self.assertEqual(result["steps"][0]["preflight"]["status"], "compiled")
      self.assertEqual(result["steps"][0]["compatibility"]["strategy"], "sameVersion")
      self.assertEqual(result["dependencies"][0]["resolvedVersion"], version)
      self.assertEqual(result["steps"][0]["template"]["status"], "review")
      self.assertEqual(plan(ROOT, None, None, "miniapp-login", {})["steps"][0]["template"]["status"], "review")
      redis = plan(ROOT, None, None, "shared-redis", {})["steps"][0]["template"]
      self.assertEqual((redis["framework"], redis["sdk"]), ("Java", "weixin-java-mp"))
      code = plan(ROOT, project, LocalSdk(cp), "生成小程序码", {}, verify=True)["steps"][0]
      self.assertEqual(code["template"]["path"], "templates/miniapp-code")
      self.assertEqual(code["template"]["status"], "review")
      self.assertEqual(code["preflight"]["status"], "compiled")

  def test_maven_template_uses_project_classpath_only_for_matching_products(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      sdk = LocalSdk(fixture_classpath(folder))
      result = compose(ROOT, ["miniapp-login"], maven_sdk="auto", local=sdk)
      self.assertEqual(result["maven"]["sdkVersion"], sdk.artifacts[0]["version"])
      self.assertEqual(result["starter"], "wx-java-miniapp-spring-boot-starter")
      self.assertEqual(len(result["files"]), 6)
      self.assertEqual(result["maven"]["starterTest"], "example.starter.WxJavaStarterTest")
      with self.assertRaisesRegex(ValueError, "pay"):
        compose(ROOT, ["miniapp-login", "pay-notify"], maven_sdk="auto", local=sdk)
      with self.assertRaises(ValueError):
        compose(ROOT, ["miniapp-login"], maven_sdk="0.0.1", local=sdk)
      sdk.missing = 1
      with self.assertRaises(ValueError):
        compose(ROOT, ["miniapp-login"], maven_sdk="auto", local=sdk)
      sdk.missing = 0
      sdk.artifacts[-1]["version"] = "0.0.2"
      with self.assertRaises(ValueError):
        compose(ROOT, ["miniapp-login"], maven_sdk="auto", local=sdk)

  def test_starter_report_is_separate_scoped_and_expires_with_yaml(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      export_template(compose(ROOT, ["miniapp-login", "mp-message"], maven_sdk="4.8.7.B"), project / "app")
      app = project / "app"
      reports = app / "target/surefire-reports"
      reports.mkdir(parents=True)
      xml = reports / "TEST-TestSuite.xml"
      def run(baseline=None, scenario="miniapp-login"):
        return plan(ROOT, project, None, scenario, {}, build="app/pom.xml", review=True, with_snapshot=True,
                    baseline=baseline)

      def check(status, result):
        review = result["steps"][0]["review"]
        self.assertEqual(review["starterTest"]["execution"]["status"], status)
        self.assertTrue(all("StarterTest" not in entry["file"] for entry in review["testCandidates"]))
        self.assertNotIn("private-value", json.dumps(result))

      def write(method="bindExportedYamlAndWireControllers", detail=""):
        xml.write_text('<testsuite><testcase classname="example.starter.WxJavaStarterTest" name="' +
                       method + '">' + detail + '</testcase></testsuite>')

      check("unknown", run())
      export_template(compose(ROOT, ["miniapp-login"], maven_sdk="4.8.7.B"), project / "lib")
      other_module = project / "lib/target/surefire-reports"
      other_module.mkdir(parents=True)
      (other_module / xml.name).write_text('<testsuite><testcase classname="example.starter.WxJavaStarterTest" '
                                           'name="bindExportedYamlAndWireControllers"/></testsuite>')
      check("unknown", plan(ROOT, project, None, "miniapp-login", {}, build="app/pom.xml",
                            include_builds=["lib/pom.xml"], review=True))
      write("unrelated")
      check("unknown", run())
      write(detail="<skipped/>")
      check("skipped", run())
      write()
      initial = run()
      check("passed", initial)
      check("passed", run(scenario="mp-message"))
      self.assertNotIn("starterTest", run(scenario="miniapp-phone")["steps"][0]["review"])
      self.assertIn("WxJavaStarterTest", handoff(initial)["markdown"])
      write(detail='<error message="private-value"/>')
      bad = run(initial["snapshot"])
      check("failed", bad)
      self.assertIn("starterTest", [i["metric"] for i in bad["incremental"]["regressions"]])
      write()
      good = run(bad["snapshot"])
      self.assertIn("starterTest", [i["metric"] for i in good["incremental"]["improvements"]])
      other = reports / "TEST-other.xml"
      other.write_bytes(xml.read_bytes())
      os.utime(other, ns=(xml.stat().st_atime_ns, xml.stat().st_mtime_ns))
      check("ambiguous", run())
      other.unlink()
      yaml = app / "src/main/resources/application-wxjava.yaml"
      future = xml.stat().st_mtime_ns + 1000000000
      os.utime(yaml, ns=(future, future))
      check("stale", run())
      (app / "src/test/java/example/starter/WxJavaStarterTest.java").unlink()
      removed = run(initial["snapshot"])
      self.assertNotIn("starterTest", removed["steps"][0]["review"])
      self.assertIn("starterTestPassed", [i["metric"] for i in removed["incremental"]["regressions"]])

  def test_tenant_phone_starter_report_tracks_the_actual_controller(self):
    with tempfile.TemporaryDirectory() as tmp:
      app = Path(tmp) / "app"
      export_template(compose(ROOT, ["multi-tenant", "miniapp-phone"], maven_sdk="4.8.7.B"), app)
      xml = app / "target/surefire-reports/TEST-TestSuite.xml"
      xml.parent.mkdir(parents=True)
      xml.write_text('<testsuite><testcase classname="example.starter.WxJavaStarterTest" '
                     'name="bindExportedYamlAndWireControllers"/></testsuite>')

      def statuses():
        steps = plan(ROOT, app, None, "多个小程序登录并绑定手机号", {}, review=True)["steps"]
        return [step["review"]["starterTest"]["execution"]["status"] for step in steps]

      self.assertEqual(statuses(), ["passed", "passed"])
      future = xml.stat().st_mtime_ns + 1000000000
      source = app / "src/main/java/example/wxjava/MultiTenantPhoneController.java"
      os.utime(source, ns=(future, future))
      self.assertEqual(statuses(), ["stale", "stale"])

  def test_jsapi_starter_compares_only_an_unambiguous_login_app(self):
    def starter(selection):
      export = compose(ROOT, selection, maven_sdk="4.8.7.B", test_framework="junit5")
      source, = [row["content"] for row in export["files"] if row["path"].endswith("/WxJavaStarterTest.java")]
      self.assertEqual(source.count("--WX_PAY_APP_ID="), 1)
      return source

    for identity, expected, getter in (
        ("miniapp-login", "mock-miniapp", "ma.getWxMaConfig().getAppid()"),
        ("mp-oauth", "mock-mp", "mp.getWxMpConfigStorage().getAppId()")):
      code = starter(["pay-notify", "pay-jsapi", identity])
      self.assertIn("--WX_PAY_APP_ID=" + expected, code)
      self.assertIn("assertTrue(" + getter + ".equals(pay.getAppId()))", code)
      self.assertNotIn("mock-pay", code)
    for selection in (["pay-jsapi"], ["mp-oauth", "miniapp-login", "pay-jsapi"],
                      ["miniapp-login", "pay-native"], ["mp-message", "pay-jsapi"]):
      code = starter(selection)
      self.assertIn("--WX_PAY_APP_ID=mock-pay", code)
      self.assertNotIn(".equals(pay.getAppId())", code)

  def test_standalone_starter_test_is_scoped_to_exported_scenarios(self):
    ports = {"miniapp-login": "MiniappLoginService.Sessions", "miniapp-phone": "MiniappPhoneService.Phones",
             "multi-tenant": "MultiTenantService.Sessions",
             "miniapp-logistics": "MiniappLogisticsService.Parcels",
             "miniapp-content": "MiniappContentService.Drafts",
             "miniapp-code": "MiniappCodeService.Store",
             "miniapp-subscribe": "MiniappSubscribeService.Notifications",
             "mp-subscribe": "MpSubscribeService.Notifications",
             "mp-menu": "MpMenuService.Changes",
             "mp-tags": "MpTagsService.Tasks",
             "mp-template": "MpTemplateService.Notifications",
             "mp-js-sdk": "MpJsSdkService.Hosts",
             "website-login": "WebsiteLoginService.Sessions",
             "mp-oauth": "MpOauthService.Sessions", "mp-message": "MpMessageService.Inbox",
             "store-delivery": "StoreDeliveryService.Shipments",
             "store-after-sale": "StoreAfterSaleService.Cases",
             "store-product": "StoreProductService.Catalog",
             "store-order": "StoreOrderService.Snapshots",
             "open-miniapp": "OpenMiniappService.Grants",
             "open-mp": "OpenMpService.Directory",
             "open-authorize": "OpenAuthorizeService.Approvals",
             "cp-oauth": "CpOauthService.Sessions",
             "cp-customers": "CpCustomersService.Relations",
             "cp-directory": "CpDirectoryService.Departments",
             "cp-robot": "CpRobotService.Outbox",
             "cp-message": "CpMessageService.Deliveries", "pay-jsapi": "PayJsapiService.Orders",
             "pay-native": "PayNativeService.Orders", "pay-h5": "PayH5Service.Orders", "pay-app": "PayAppService.Orders",
             "pay-transfer": "PayTransferService.Ledger",
             "pay-bill": "PayBillService.Imports",
             "pay-order-query": "PayOrderQueryService.Orders",
             "pay-profit-sharing-query": "PaySharingQueryService.Records",
             "pay-notify": "PayNotifyService.Ledger", "pay-refund": "PayRefundService.Refunds",
             "pay-refund-query": "PayRefundQueryService.Records", "pay-refund-notify": "PayRefundNotifyService.Inbox"}
    self.assertEqual(set(ports), set(TEMPLATES))
    for selection in [[name] for name in ports] + [SINGLE_ACCOUNT_TEMPLATES, ["multi-tenant", "mp-message"],
                                                  ["cp-message", "mp-message", "pay-refund-query"], ["cp-oauth", "cp-message"]]:
      with self.subTest(selection=selection):
        result = compose(ROOT, selection, maven_sdk="4.8.7.B", test_framework="junit5")
        source, = [row["content"] for row in result["files"] if row["path"].endswith("/WxJavaStarterTest.java")]
        self.assertIn("WebApplicationType.NONE", source)
        self.assertIn("org.junit.jupiter.api.Test", source)
        self.assertNotIn("org.testng", source)
        self.assertNotIn("SessionBridge", source)
        self.assertNotIn("// <", source)
        self.assertEqual("WX_MP_TOKEN" in source, "mp-message" in selection)
        checkout = {"pay-jsapi", "pay-native", "pay-h5", "pay-app"}.intersection(selection)
        self.assertEqual(source.count("WX_PAY_NOTIFY_URL"), int(bool(checkout)))
        self.assertEqual("WX_PAY_REFUND_NOTIFY_URL" in source, "pay-refund" in selection)
        for name, port in ports.items():
          self.assertEqual(port in source, name in selection)
        self.assertEqual("WxMaMultiServices" in source, "multi-tenant" in selection)
        for prefix, sdk in (("miniapp", "WxMaServiceHttpClientImpl"), ("mp", "WxMpService"),
                            ("store", "WxStoreService"), ("open", "WxOpenService"), ("cp", "WxCpService"), ("pay", "WxPayService")):
          self.assertEqual(sdk in source, any(name.startswith(prefix + "-") for name in selection))
    self.assertEqual(len(compose(ROOT, ["miniapp-login"])["files"]), 4)

  def test_partial_starter_fixture_in_an_older_guide_does_not_claim_coverage(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      docs = folder / "docs/ai"
      sample = docs / "templates/standalone/WxJavaStarterTest.java"
      sample.parent.mkdir(parents=True)
      (docs / "configuration.md").write_bytes((ROOT / "docs/ai/configuration.md").read_bytes())
      for scenario in ("pay-notify", "miniapp-login"):
        (docs / "templates" / scenario).symlink_to(ROOT / "docs/ai/templates" / scenario, target_is_directory=True)
      def exported():
        return compose(folder, ["miniapp-login", "pay-notify"], maven_sdk="4.8.7.B")

      self.assertNotIn("starterTest", exported()["maven"])
      sample.write_text("// <miniapp>\n// </miniapp>\n// <miniapp-login>\n// </miniapp-login>\n")
      result = exported()
      self.assertNotIn("starterTest", result["maven"])
      self.assertEqual(sum(row["role"] == "test" for row in result["files"]), 2)

  def test_junit5_export_preserves_scenarios_and_expected_values(self):
    for selection in (SINGLE_ACCOUNT_TEMPLATES, ["multi-tenant"]):
      self.check_junit5_selection(selection)
    service = compose(ROOT, ["pay-jsapi"], "test", test_framework="junit5")["files"][0]
    self.assertIn('assertEquals("prepay_id=mock", fields.get("package").getAsString());', service["content"])
    self.assertIn("assertEquals(1259, request.getValue().getAmount().getTotal().intValue());", service["content"])

  def check_junit5_selection(self, selection):
    default = compose(ROOT, selection, maven_sdk="4.8.7.B")
    junit = compose(ROOT, selection, maven_sdk="4.8.7.B", test_framework="junit5")
    self.assertEqual(junit["testFramework"], "junit5")
    self.assertEqual([f["path"] for f in default["files"]], [f["path"] for f in junit["files"]])
    for old, new in zip(default["files"], junit["files"]):
      text = new["content"]
      self.assertNotIn("org.testng", text)
      if new["role"] == "test":
        self.assertIn("import org.junit.jupiter.api.Test;", text)
        self.assertEqual(old["content"].count("@Test"), text.count("@Test"))
        self.assertEqual(old["content"].count("assertEquals("), text.count("assertEquals("))
      elif new["role"] == "build":
        self.assertIn("<artifactId>junit-jupiter</artifactId>", text)
      else:
        self.assertEqual(old, new)

  def test_junit5_rejects_unsupported_conversions(self):
    with self.assertRaises(ValueError):
      compose(ROOT, ["pay-jsapi"], "service", test_framework="junit5")
    with self.assertRaises(ValueError):
      compose(ROOT, ["pay-jsapi"], test_framework="junit4")
    header = "import org.testng.annotations.Test;\n"
    for code in ("@Test(enabled = false)", 'assertEquals(actual, expected, "message");', "assertEquals(a,\n b);"):
      with self.assertRaises(ValueError):
        junit_test(header + code)

  def test_auto_framework_checks_api_classes_and_rejects_ambiguity(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      cp = fixture_classpath(folder)
      def add_jar(name, entry):
        path = folder / name
        with ZipFile(path, "w") as jar:
          jar.writestr(entry, b"")
        cp.write_text(cp.read_text() + "\n" + str(path))
        return LocalSdk(cp)

      fake = add_jar("junit-jupiter-api-0.jar", "other/Test.class")
      with self.assertRaisesRegex(ValueError, "测试框架"):
        compose(ROOT, ["miniapp-login"], test_framework="auto", local=fake)
      junit = add_jar("junit-jupiter-api-5.jar", "org/junit/jupiter/api/Test.class")
      self.assertEqual(junit.report()["testFrameworks"], ["junit5"])
      self.assertEqual(compose(ROOT, ["miniapp-login"], test_framework="auto", local=junit)["testFramework"], "junit5")
      self.assertIn("--test-framework auto", handoff(plan(ROOT, None, junit, "miniapp-login", {}))["markdown"])
      with patch("preflight._compile", return_value={"status": "compiled"}) as compiler:
        preflight(ROOT, junit, "miniapp-login", "all", test_framework="auto")
        sources = compiler.call_args.args[1]
        self.assertIn("org.junit.jupiter.api.Test", sources["MiniappLoginTest.java"][0])
      both = add_jar("testng-7.jar", "org/testng/annotations/Test.class")
      self.assertEqual(both.report()["testFrameworks"], ["junit5", "testng"])
      self.assertIn("--test-framework testng", handoff(plan(ROOT, None, both, "miniapp-login", {}))["markdown"])
      with self.assertRaisesRegex(ValueError, "测试框架"):
        preflight(ROOT, both, "miniapp-login", "all", test_framework="auto")
      with self.assertRaises(ValueError):
        preflight(ROOT, both, "miniapp-login", "main", test_framework="junit5")
      self.assertEqual(compose(ROOT, ["miniapp-login"], local=both, test_framework="testng")["testFramework"], "testng")
      self.assertEqual(compose(ROOT, ["miniapp-login"], local=both)["testFramework"], "testng")
      cp.write_text(cp.read_text().replace("testng-7.jar", "not-found.jar"))
      with self.assertRaisesRegex(ValueError, "测试框架"):
        compose(ROOT, ["miniapp-login"], test_framework="auto", local=LocalSdk(cp))

  def test_adaptation_requires_matching_api_and_a_successful_recompile(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      cp = folder / "classpath.txt"
      cp.write_text(str(ROOT / f"weixin-java-pay/target/weixin-java-pay-{version}.jar"))
      sdk = LocalSdk(cp)
      name = "pay-refund-notify"
      with patch("preflight._compile") as compile_code:
        self.assertIsNone(adapt_notification(sdk, name, ["class Unknown {}"]))
        self.assertIsNone(adapt_notification(sdk, "pay-notify", ["one", "two"]))
        self.assertIsNone(adapt_notification(sdk, "miniapp-phone", ["class Other {}"]))
        unchecked = plan(ROOT, None, sdk, name, {})["steps"][0]
        self.assertNotIn("adaptation", unchecked["compatibility"])
        compile_code.assert_not_called()
      with patch("plan.preflight", return_value={"status": "failed"}):
        original = plan(ROOT, None, sdk, name, {}, verify=True)["steps"][0]
        self.assertNotIn("adaptation", original["compatibility"])
        with patch.object(sdk, "check", return_value={"matches": [{"returns": ["java.lang.String"]}]}):
          for status in ("failed", "blocked"):
            with patch("preflight._compile", return_value={"status": status, "next": "private-text"}) as compiler:
              result = plan(ROOT, None, sdk, name, {}, verify=True)
              compiler.assert_called_once()
              step, = result["steps"]
              self.assertEqual(step["preflight"]["status"], "failed")
              self.assertFalse(step["examples"])
              self.assertEqual(step["compatibility"]["adaptation"], {"status": status})
              self.assertNotIn("private-text", json.dumps(result))
              self.assertIn("适配示例未通过", handoff(result)["markdown"])

  def test_mp_subscription_keeps_the_message_id_unless_send_is_void(self):
    name = "mp-subscribe"
    with tempfile.TemporaryDirectory() as tmp:
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      cp = Path(tmp) / "classpath.txt"
      cp.write_text(str(ROOT / f"weixin-java-mp/target/weixin-java-mp-{version}.jar"))
      sdk = LocalSdk(cp)
      with patch("plan.preflight", return_value={"status": "failed"}), patch("preflight._compile") as compiler:
        step, = plan(ROOT, None, sdk, name, {}, verify=True)["steps"]
        self.assertNotIn("adaptation", step["compatibility"])
        source, = plan(ROOT, None, sdk, name, {})["steps"][0]["examples"]
        self.assertIsNone(adapt_notification(sdk, name, [source.replace(".send(", ".sendOnce(")]))
        compiler.assert_not_called()
        with patch.object(sdk, "check", return_value={"matches": [{"returns": ["void"]}]}):
          compiler.return_value = {"status": "failed"}
          result = plan(ROOT, None, sdk, name, {}, verify=True)
          step, = result["steps"]
          compiler.assert_called_once()
          self.assertFalse(step["examples"])
          self.assertEqual(step["compatibility"]["adaptation"], {"status": "failed"})
          self.assertIn("无法取得消息 ID", handoff(result)["markdown"])
          compiler.return_value = {"status": "failed", "next": "核对模板依赖"}
          combined = preflight(ROOT, sdk, "mp-template", "main", include_scenarios=["mp-subscribe"])
          self.assertIn("send 返回 void", combined["next"])
          self.assertIn("核对模板依赖", combined["next"])

  def test_signature_review_respects_the_selected_guide_and_missing_tools(self):
    with tempfile.TemporaryDirectory() as tmp, patch("plan.preflight") as compiler:
      sdk = LocalSdk(fixture_classpath(Path(tmp)))
      with patch.object(sdk, "check", side_effect=ValueError("no javap")):
        step, = plan(ROOT, None, sdk, "miniapp-code", {})["steps"]
        self.assertEqual(step["compatibility"]["strategy"], "verify")
        self.assertTrue(step["examples"])
      root = Path(tmp)
      guides = root / "docs/ai"
      (guides / "scenarios").mkdir(parents=True)
      for name in ("capabilities.json", "configuration.md"):
        (guides / name).write_bytes((ROOT / "docs/ai" / name).read_bytes())
      page = (ROOT / "docs/ai/scenarios/miniapp-code.md").read_text()
      (guides / "scenarios/miniapp-code.md").write_text(page.replace('true, "release",', ''))
      with patch.object(sdk, "check") as inspect:
        step, = plan(root, None, sdk, "miniapp-code", {})["steps"]
        self.assertTrue(step["examples"])
        inspect.assert_not_called()
      compiler.assert_not_called()

  def test_phone_signature_check_without_compilation(self):
    with tempfile.TemporaryDirectory() as tmp, patch("plan.preflight") as compiler:
      sdk = LocalSdk(fixture_classpath(Path(tmp)))
      query = "小程序登录并绑定手机号"
      for overloads, expected in (([], "adapt"), ([{"parameters": ["java.lang.String"]}], "bindingRequired")):
        with patch.object(sdk, "check", return_value={"available": False, "overloads": overloads}):
          result = plan(ROOT, None, sdk, query, {})
          login, phone = result["steps"]
          self.assertEqual(login["compatibility"]["strategy"], "verify")
          self.assertTrue(login["examples"])
          self.assertEqual(phone["preflight"]["status"], "unchecked")
          self.assertEqual(phone["compatibility"]["strategy"], expected)
          self.assertFalse(phone["examples"])
          self.assertIn("OpenID", phone["compatibility"]["next"])
          self.assertIn("尚未预检", handoff(result)["markdown"])
      for javap in (sdk.javap, None):
        current = LocalSdk(fixture_classpath(Path(tmp)))
        current.javap = javap
        phone = plan(ROOT, None, current, query, {})["steps"][1]
        self.assertEqual(phone["compatibility"]["strategy"], "verify")
        self.assertTrue(phone["examples"])
      compiler.assert_not_called()

  def test_maven_export_preserves_the_phone_openid_requirement(self):
    with tempfile.TemporaryDirectory() as tmp:
      sdk = LocalSdk(fixture_classpath(Path(tmp)))
      version = sdk.artifacts[0]["version"]
      for overloads in ([], [{"parameters": ["java.lang.String"]}]):
        with patch.object(sdk, "check", return_value={"available": False, "overloads": overloads}):
          for requested in ("auto", version):
            with self.assertRaisesRegex(ValueError, "OpenID"):
              compose(ROOT, ["miniapp-login", "miniapp-phone"], maven_sdk=requested, local=sdk)
          self.assertEqual(compose(ROOT, ["miniapp-login"], maven_sdk="auto", local=sdk)["maven"]["sdkVersion"],
                           version)
          self.assertTrue(compose(ROOT, ["miniapp-phone"], "service", local=sdk)["files"])
      self.assertEqual(compose(ROOT, ["miniapp-phone"], maven_sdk="auto", local=sdk)["maven"]["sdkVersion"],
                       version)

  def test_actual_sdk_compatibility(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      cp = fixture_classpath(folder)
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      with cp.open("a") as f:
        f.write("\n" + str(ROOT / f"weixin-java-common/target/weixin-java-common-{version}.jar"))
        jars = (ROOT / "weixin-java-miniapp/target/ai-classpath.txt").read_text().strip().split(os.pathsep)
        f.writelines("\n" + p for p in jars if Path(p).name.startswith(("httpclient5-", "httpcore5-")))
      sdk = LocalSdk(cp)
      # Simulate a different guide version while retaining real, locally built SDK jars.
      (folder / "api").mkdir()
      (folder / "api/version.txt").write_text("0.0.1")
      (folder / "docs").symlink_to(ROOT / "docs", target_is_directory=True)
      result = plan(folder, None, sdk, "miniapp-login", {}, verify=True)
      self.assertEqual(result["steps"][0]["compatibility"]["strategy"], "compiledFallback")
      self.assertEqual(result["steps"][0]["template"]["status"], "candidate")
      text = handoff(result)["markdown"]
      self.assertIn("预检 main 和 all", text)
      self.assertIn("Sessions.issue", text)
      self.assertEqual(result["steps"][0]["compatibility"]["sdkVersions"], [version])
      self.assertTrue(result["steps"][0]["examples"])
      self.assertFalse(result["dependencies"][0]["unconfirmedKeys"])
      self.assertIn("configurationExample", result["dependencies"][0])
      sdk.properties.clear()
      result = plan(folder, None, sdk, "miniapp-login", {})
      self.assertEqual(result["steps"][0]["compatibility"]["strategy"], "verify")
      self.assertNotIn("configurationExample", result["dependencies"][0])
      self.assertIn("wx.miniapp.secret", result["dependencies"][0]["unconfirmedKeys"])
      self.assertEqual(plan(folder, None, sdk, "pay-refund", {})["steps"][0]["compatibility"]["strategy"],
                       "missingModule")
      with patch("plan.preflight", return_value={"status": "failed"}), patch.object(
          sdk, "check", return_value={"available": False, "overloads": [{"parameters": ["java.lang.String"]}]}):
        step = plan(folder, None, sdk, "miniapp-phone", {}, verify=True)["steps"][0]
        self.assertEqual(step["compatibility"]["strategy"], "bindingRequired")
        self.assertIn("OpenID", step["compatibility"]["next"])
        self.assertFalse(step["examples"])
      with patch("plan.preflight", return_value={"status": "failed"}), patch.object(
          sdk, "check", return_value={"available": False, "overloads": []}):
        step = plan(folder, None, sdk, "miniapp-phone", {}, verify=True)["steps"][0]
        self.assertEqual(step["compatibility"]["strategy"], "adapt")
        self.assertIn("getPhoneNumber", step["compatibility"]["next"])
        self.assertIn("getPhoneNoInfo", step["compatibility"]["next"])
        self.assertFalse(step["examples"])
      sdk.artifacts[-1]["version"] = "0.0.2"
      self.assertEqual(plan(folder, None, sdk, "miniapp-login", {})["steps"][0]["compatibility"]["strategy"],
                       "alignVersions")

  def test_cache(self):
    with tempfile.TemporaryDirectory() as tmp, patch("launch.urlopen") as fetch:
      cache = Path(tmp)
      with self.assertRaisesRegex(ValueError, "--classpath-file") as missing:
        select_root(ROOT, "1.2.3", cache)
      self.assertNotIn("--fetch", str(missing.exception))
      fetch.assert_not_called()
      buf = BytesIO()
      with ZipFile(buf, "w") as z:
        z.writestr("manifest.json", '{"version":"1.2.3","tag":"v1.2.3"}')
        z.writestr("api/version.txt", "1.2.3")
        z.writestr("api/modules.json", "{}")
        z.writestr("docs/ai/capabilities.json", "{}")
        z.writestr("docs/ai/configuration.md", "")
        z.writestr("docs/ai/templates/miniapp-login/MiniappLoginTest.java", "fixture")
        z.writestr("docs/ai/scenarios/Other.java", "ignored")
        z.writestr("scripts/ai-docs/wxjava.py", "ignored")
      buf.seek(0)
      fetch.return_value = buf
      selected = select_root(ROOT, "1.2.3", cache, True)
      self.assertFalse((selected / "scripts").exists())
      self.assertTrue((selected / "docs/ai/templates/miniapp-login/MiniappLoginTest.java").is_file())
      self.assertFalse((selected / "docs/ai/scenarios/Other.java").exists())
      self.assertEqual(select_root(ROOT, "1.2.3", cache), selected)
      fetch.assert_called_once()


if __name__ == "__main__":
  unittest.main()
