"""Exercise the actual MCP transport, including the packaged server."""
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from zipfile import ZipFile

if sys.version_info >= (3, 11):
  import tomllib
else:
  import tomli as tomllib

from mcp import ClientSession, StdioServerParameters
from mcp.client.stdio import stdio_client

from bundle import ROOT, bundle
from test_compiled_injection import compile_fixture
from test_integration import fixture_classpath


class ServerTests(unittest.IsolatedAsyncioTestCase):
  async def connect(self, server, *options):
    command = sys.executable if server else os.environ["WXJAVA_MCP_COMMAND"]
    args = ["-B", str(server)] if server else []
    params = StdioServerParameters(command=command, args=[*args, *map(str, options)])
    async with stdio_client(params) as streams:
      async with ClientSession(*streams) as session:
        await session.initialize()
        if options:
          await self.check_tools(session)
          project = Path(options[options.index("--project") + 1])
          app = project / "src/main/java/com/shop/App.java"
          app.parent.mkdir(parents=True, exist_ok=True)
          app.write_text("package com.shop; @org.springframework.boot.autoconfigure.SpringBootApplication class App {}")
          try:
            result = await self.call(session, "plan_integration", topic="miniapp-login", answers={})
            package = result["steps"][0]["template"]["javaPackage"]
            self.assertEqual(package, "com.shop.wechat")
            export = await self.call(session, "get_example", scenario="miniapp-login", template="service",
                                     java_package=package)
            self.assertIn("package com.shop.wechat;", export["files"][0]["content"])
            handler = app.with_name("UserAuth.java")
            handler.write_text('package com.shop; import org.springframework.web.bind.annotation.*; '
                               '@RestController @RequestMapping("/wechat/miniapp") class UserAuth { '
                               'static final String LOGIN = "/" + "login"; '
                               '@PostMapping(LOGIN) public void login() {} }')
            try:
              existing = await self.call(session, "plan_integration", topic="miniapp-login", answers={})
              route, = existing["steps"][0]["template"]["routeChecks"]
              location = {"file": "src/main/java/com/shop/UserAuth.java", "line": 1}
              self.assertEqual(route["matches"], [{**location, "constantSources": [location]}])
            finally:
              handler.unlink()
            service = project / export["files"][0]["path"]
            service.parent.mkdir(parents=True, exist_ok=True)
            service.write_text(export["files"][0]["content"])
            try:
              existing = await self.call(session, "plan_integration", topic="miniapp-login", answers={})
              check, = existing["steps"][0]["template"]["mergeChecks"]
              self.assertEqual(check["matches"], [{"file": export["files"][0]["path"], "kind": "targetPath"}])
            finally:
              service.unlink()
          finally:
            app.unlink()
          properties = project / "gradle.properties"
          report = project / "build/test-results/test/TEST-LoginTest.xml"
          cutoff = report.stat().st_mtime_ns // 1000000
          stale = await self.call(session, "plan_integration", topic="miniapp-login", answers={}, review=True,
                                  reports_after_ms=cutoff, with_snapshot=True)
          self.assertEqual(stale["reportsAfterMs"], cutoff)
          self.assertTrue(stale["snapshot"]["scope"]["reportsAfterRunStart"])
          self.assertEqual(stale["steps"][0]["review"]["testCandidates"][0]["execution"]["status"], "stale")
          later = report.stat().st_mtime_ns + 1000000000
          properties.write_text("wxVersion=private-build-value")
          try:
            os.utime(properties, ns=(later, later))
            updated = await self.call(session, "plan_integration", topic="miniapp-login", answers={}, review=True)
            candidate, = updated["steps"][0]["review"]["testCandidates"]
            self.assertEqual(candidate["execution"]["status"], "stale")
            self.assertNotIn("private-build-value", json.dumps(updated))
          finally:
            properties.unlink()
          with tempfile.TemporaryDirectory(dir=project) as tmp:
            service = Path(tmp) / "MpSubscribeService.java"
            source = (ROOT / "docs/ai/templates/mp-subscribe" / service.name).read_text()
            service.write_text(source.replace("claimIfPending", "findById"))
            args = dict(topic="公众号订阅通知", answers={}, review=True, with_snapshot=True)
            before = await self.call(session, "plan_integration", **args)
            self.assertEqual(before["snapshot"]["scenarios"]["mp-subscribe"]["gaps"]["notificationClaim"], 1)
            service.write_text(source)
            fixed = await self.call(session, "plan_integration", baseline=before["snapshot"], **args)
            self.assertEqual([row["metric"] for row in fixed["incremental"]["improvements"]], ["notificationClaim"])
            site, = fixed["steps"][0]["review"]["business"]["sites"]
            self.assertEqual(site["notificationClaim"], "before")
            self.assertEqual(site["messageIdUse"], "assigned")
            service.write_text(source.replace("messageId = wx.", "messageId = null; wx."))
            lost = await self.call(session, "plan_integration", baseline=fixed["snapshot"], **args)
            self.assertEqual([row["metric"] for row in lost["incremental"]["regressions"]], ["messageIdUse"])
          flow = await self.call(session, "plan_integration", topic="处理支付回调后发送小程序订阅消息",
                                 answers={}, review=True)
          missing = flow["steps"][0]["review"]["flowTest"]
          self.assertEqual((missing["fixture"], missing["execution"]["status"]), ("missing", "unknown"))
          for topic, scenario, stem, prefix, field, wrong, getter in (
              ("微信 APP 支付", "pay-app", "PayApp", "appLaunch", "prepayid", "prepayId", "getPrepayId"),
              ("公众号支付", "pay-jsapi", "PayJsapi", "jsapiLaunch", "timeStamp", "timestamp", "getTimeStamp")):
            with tempfile.TemporaryDirectory(dir=project) as tmp:
              service = Path(tmp) / (stem + "Service.java")
              source = (ROOT / "docs/ai/templates" / scenario / service.name).read_text()
              service.write_text(source.replace(f'"{field}"', f'"{wrong}"'))
              checkout = await self.call(session, "plan_integration", topic=topic, answers={}, review=True)
              review = checkout["steps"][0]["review"]
              self.assertEqual(review[prefix + "Warnings"], 1)
              issue, = review["business"]["sites"][0][prefix + "Issues"]
              self.assertEqual(issue["field"], field)
              self.assertEqual(issue["getter"], getter)
              service.write_text(source.replace(f'fields.put("{field}", result.{getter}());', ''))
              incomplete = await self.call(session, "plan_integration", topic=topic, answers={}, review=True)
              site, = incomplete["steps"][0]["review"]["business"]["sites"]
              missing, = site[prefix + "Issues"]
              self.assertEqual((missing["code"], missing["field"], missing["getter"]), ("missing", field, getter))
              service.write_text(source)
              fixed = await self.call(session, "plan_integration", topic=topic, answers={}, review=True)
              self.assertNotIn(prefix + "Warnings", fixed["steps"][0]["review"])
          with tempfile.TemporaryDirectory(dir=project) as tmp:
            lib = Path(tmp)
            coords = "<groupId>example</groupId><artifactId>parent</artifactId><version>${revision}</version>"
            sdk = "<groupId>com.github.binarywang</groupId><artifactId>weixin-java-miniapp</artifactId>"
            (lib / "base").mkdir()
            (lib / "base/pom.xml").write_text(f"""<project>{coords}<packaging>pom</packaging>
              <properties><revision>1.2.3</revision></properties>
              <dependencyManagement><dependencies><dependency>{sdk}<version>4.1.0</version></dependency>
              </dependencies></dependencyManagement></project>""")
            (lib / "pom.xml").write_text(f"""<project><parent>{coords}<relativePath>base</relativePath></parent>
              <dependencies><dependency>{sdk}</dependency></dependencies></project>""")
            (lib / "OtherLogin.java").write_text(
              'import cn.binarywang.wx.miniapp.api.WxMaService; class OtherLogin {'
              'void lookup(WxMaService ma) { ma.getUserService().getSessionInfo(null); }}')
            extra = lib.name + "/pom.xml"
            (lib / "application.properties").write_text("wx.miniapp.config-storage.http-client-type=OkHttp\n"
                                                        "wx.miniapp.appid=do-not-return")
            merged = await self.call(session, "plan_integration", topic="miniapp-login", answers={},
                                     build="build.gradle", include_builds=[extra], review=True)
            self.assertEqual(merged["includedProjects"][0]["build"], extra)
            self.assertEqual(merged["includedProjects"][0]["dependencies"][0]["version"], "4.1.0")
            self.assertEqual(merged["includedProjects"][0]["mavenParents"], [lib.name + "/base/pom.xml"])
            self.assertNotEqual(merged["dependencies"][0]["resolvedVersion"], "4.1.0")
            self.assertEqual(merged["dependencies"][0]["httpClient"]["source"], "starterDefault")
            check, = merged["steps"][0]["review"]["configurationChecks"]
            self.assertEqual((check["code"], check["key"], check["line"]), ("includedOnly", "wx.miniapp.appid", 2))
            self.assertNotIn("do-not-return", json.dumps(merged))
            sites = merged["steps"][0]["review"]["business"]["sites"]
            self.assertIn(lib.name + "/OtherLogin.java", [site["file"] for site in sites])
          with tempfile.TemporaryDirectory(dir=project) as tmp:
            shop = Path(tmp)
            (shop / "settings.gradle").touch()
            (shop / "gradle").mkdir()
            (shop / "gradle/libs.versions.toml").write_text(
              '[libraries]\nwx-pay = "com.github.binarywang:weixin-java-pay:4.8.0"\n'
              'unrelated = "example:do-not-return:1.2.3"')
            (shop / "build.gradle").write_text("""plugins {
              id 'org.springframework.boot' version '3.2.5' apply false
            }
            dependencies {
              constraints { implementation("com.github.binarywang:weixin-java-cp:4.1.0") }
              compileOnly("com.github.binarywang:weixin-java-mp:4.8.0")
              implementation(libs.wx.pay)
              runtimeOnly("com.github.binarywang:weixin-java-pay:4.1.0")
            }""")
            catalog = await self.call(session, "diagnose_project")
            module, = [p for p in catalog["projects"] if p["build"] == shop.name + "/build.gradle"]
            self.assertEqual(module["dependencies"], [{"artifact": "weixin-java-mp", "version": "4.8.0"},
                                                       {"artifact": "weixin-java-pay", "version": "4.8.0"}])
            self.assertEqual(module["frameworks"], {})
            self.assertEqual({(f["code"], f["detail"]) for f in module["findings"]},
                             {("gradle_constraint_only", "weixin-java-cp"), ("compile_only_dependency", "weixin-java-mp"),
                              ("runtime_version_mismatch", "weixin-java-pay")})
            self.assertNotIn("do-not-return", json.dumps(catalog))
        else:
          await self.check_defaults(session)

  async def call(self, session, tool, **params):
    result = await session.call_tool(tool, params)
    self.assertFalse(result.isError, result.content)
    return json.loads(result.content[0].text)

  async def check_defaults(self, session):
    phone = await self.call(session, "get_example", scenario="miniapp-phone", miniapp_mode="multi",
                            template="all", maven_sdk="4.8.7.B")
    self.assertEqual(phone["starter"], "wx-java-miniapp-multi-spring-boot-starter")
    self.assertEqual(len(phone["files"]), 6)
    self.assertFalse(any("Login" in row["path"] or "MultiTenantService" in row["content"] for row in phone["files"]))
    self.assertTrue((await session.call_tool("get_example", {
      "scenario": "miniapp-phone", "miniapp_mode": "multi"})).isError)
    rejected = await session.call_tool("get_example", {"scenario": "multi-tenant", "include_scenarios": ["miniapp-phone"],
                                                       "template": "all", "maven_sdk": "4.8.0"})
    self.assertTrue(rejected.isError)
    self.assertIn("OpenID", rejected.content[0].text)
    advice = await self.call(session, "troubleshoot_error", product="miniapp", code="40029")
    self.assertIn("手机号", advice["action"])
    listing = await session.list_tools()
    self.assertEqual({tool.name for tool in listing.tools}, {
      "troubleshoot_error", "search_capability", "search_api", "get_method", "get_bean", "get_example",
      "get_configuration", "compare_versions", "diagnose_project", "guide_integration",
      "resolve_project_dependencies", "inspect_local_sdk", "check_method_available",
      "find_compatible_api", "check_configuration_keys", "preflight_scenario", "plan_integration"})
    self.assertTrue(all(tool.annotations.readOnlyHint for tool in listing.tools))
    for tool, args in [("preflight_scenario", {"scenario": "miniapp-login"}), ("diagnose_project", {}), ("compare_versions", {"service": "WxMaService"}),
                       ("get_example", {"scenario": "../configuration"}),
                       ("get_bean", {"name": "../beans"}), ("search_api", {"query": "list", "limit": 51})]:
      self.assertTrue((await session.call_tool(tool, args)).isError)
    self.assertIn("question", await self.call(session, "search_capability", query="微信收款"))
    messaging = await self.call(session, "plan_integration", topic="messaging", answers={"recipient": "subscriber"})
    self.assertEqual(messaging["steps"][0]["template"]["path"], "templates/miniapp-subscribe")
    member = await self.call(session, "search_capability", query="接收支付回调后发送企微应用消息")
    combined = await self.call(session, "plan_integration", topic=member["topic"], answers=member["answers"])
    self.assertEqual(combined["steps"][0]["template"]["scenarios"], ["pay-notify", "cp-message"])
    for request, scenario in (("已有支付回调，只发企业微信应用消息", "cp-message"),
                              ("退款回调后不发送公众号订阅通知", "pay-refund-notify")):
      partial = await self.call(session, "plan_integration", topic=request, answers={})
      self.assertEqual([step["scenario"] for step in partial["steps"]], [scenario])
    pending = "已有退款回调，只发订阅消息"
    question = await self.call(session, "plan_integration", topic=pending, answers={}, handoff=True)
    self.assertEqual(question["answers"], {"recipient": "existing-event", "source": "refunded"})
    self.assertEqual(set(question["choices"]), {"miniapp-subscribe", "mp-subscribe"})
    resumed = await self.call(session, "plan_integration", topic=pending, answers={question["id"]: "mp-subscribe"})
    self.assertEqual([step["scenario"] for step in resumed["steps"]], ["mp-subscribe"])
    self.assertIn("ABNORMAL", " ".join(resumed["notes"]))
    reuse = await self.call(session, "search_capability", query="已有退款回调，只发公众号模板消息")
    self.assertEqual(reuse["answers"], dict(recipient="existing-event", source="refunded", delivery="mp-template"))
    decision = await self.call(session, "guide_integration", topic=reuse["topic"], answers=reuse["answers"])
    self.assertEqual(decision["scenarios"], ["mp-template"])
    checklist = await self.call(session, "plan_integration", topic=reuse["topic"], answers=reuse["answers"], handoff=True)
    self.assertIn("ABNORMAL", checklist["markdown"])
    self.assertIn("回退时只暂停新增的发送任务", checklist["markdown"])
    phrase = "处理退款回调后推送公众号订阅通知"
    flow = await self.call(session, "search_capability", query=phrase)
    expected = ["pay-refund-notify", "mp-subscribe"]
    self.assertEqual([row["id"] for row in flow["matches"]], expected)
    selection = await self.call(session, "guide_integration", topic=flow["topic"], answers=flow["answers"])
    self.assertEqual(selection["scenarios"], expected)
    combined = await self.call(session, "plan_integration", topic=phrase, answers={})
    self.assertEqual(combined["steps"][0]["template"]["scenarios"], expected)
    incomplete = "接收退款成功通知后给用户发订阅通知"
    question = await self.call(session, "plan_integration", topic=incomplete, answers={})
    self.assertEqual(question["answers"], {"recipient": "payment-event", "event": "refunded"})
    resumed = await self.call(session, "plan_integration", topic=incomplete, answers={question["id"]: "mp-subscribe"})
    pair = resumed["steps"][0]["template"]["scenarios"]
    self.assertEqual(pair, expected)
    export = await self.call(session, "get_example", scenario=pair[0], include_scenarios=pair[1:],
                             template="all", maven_sdk="4.8.7.B")
    self.assertEqual(export["scenarios"], expected)
    self.assertTrue(any(row["path"].endswith("/RefundMpSubscribeTest.java") for row in export["files"]))
    receive = await self.call(session, "plan_integration", topic="只接支付和退款回调", answers={})
    pair = receive["steps"][0]["template"]["scenarios"]
    self.assertEqual(pair, ["pay-notify", "pay-refund-notify"])
    checked = await self.call(session, "plan_integration", topic="微信支付和退款的异步回调，验签后处理", answers={})
    self.assertEqual(checked["steps"][0]["template"]["scenarios"], pair)
    export = await self.call(session, "get_example", scenario=pair[0], include_scenarios=pair[1:],
                             template="all", maven_sdk="4.8.7.B")
    self.assertEqual(export["scenarios"], pair)
    self.assertTrue(any(row["path"].endswith("/PaymentEventIsolationTest.java") for row in export["files"]))
    dual = await self.call(session, "plan_integration", topic="支付和退款回调后发订阅消息",
                           answers={"delivery": "mp-subscribe"})
    self.assertEqual(dual["steps"][0]["template"]["scenarios"], ["pay-notify", "pay-refund-notify", "mp-subscribe"])
    official = await self.call(session, "get_example", scenario="pay-notify", template="test",
                               include_scenarios=["pay-refund-notify", "mp-template", "mp-subscribe"],
                               java_package="com.shop.wechat", test_framework="junit5")
    isolation, = (row for row in official["files"] if row["path"].endswith("/PaymentEventIsolationTest.java"))
    self.assertEqual(isolation["content"].count("@Test"), 4)
    self.assertIn("org.junit.jupiter.api.Test", isolation["content"])
    for prefix in ("Paid", "Refund"):
      for channel in ("Template", "Subscribe"):
        path = f"src/test/java/com/shop/wechat/{prefix}Mp{channel}Test.java"
        flow, = (row for row in official["files"] if row["path"] == path)
        self.assertIn("org.junit.jupiter.api.Test", flow["content"])
    request = "处理退款回调后发企微通知"
    question = await self.call(session, "plan_integration", topic=request, answers={})
    robot = await self.call(session, "plan_integration", topic=request, answers={question["id"]: "cp-robot"})
    self.assertEqual(robot["steps"][0]["template"]["scenarios"], ["pay-refund-notify", "cp-robot"])
    flows = await self.call(session, "get_example", scenario="pay-notify", template="test",
                            include_scenarios=["pay-refund-notify", "miniapp-subscribe", "cp-message", "cp-robot"],
                            test_framework="junit5")
    for name in ("PaidMiniappMessageTest.java", "RefundMiniappMessageTest.java",
                 "PaidCpMessageTest.java", "RefundCpMessageTest.java",
                 "PaidCpRobotTest.java", "RefundCpRobotTest.java"):
      combined_test, = (row for row in flows["files"] if row["path"].endswith(name))
      self.assertIn("org.junit.jupiter.api.Test", combined_test["content"])
    moved = await self.call(session, "get_example", scenario="pay-notify", template="test",
                            include_scenarios=["miniapp-subscribe"], java_package="com.shop.wechat")
    self.assertEqual(moved["javaPackage"], "com.shop.wechat")
    self.assertTrue(all(row["path"].startswith("src/test/java/com/shop/wechat/") for row in moved["files"]))
    self.assertTrue((await session.call_tool("get_example", {
      "scenario": "pay-notify", "template": "service", "java_package": "com..shop"})).isError)
    notice = await self.call(session, "get_example", scenario="miniapp-subscribe", template="service")
    self.assertIn("getSubscribeService().sendSubscribeMsg", notice["files"][0]["content"])
    template = await self.call(session, "get_example", scenario="mp-template", template="service")
    self.assertIn("getTemplateMsgService().sendTemplateMsg", template["files"][0]["content"])
    standalone = await self.call(session, "get_example", scenario="pay-jsapi", template="all",
                                 include_scenarios=["pay-notify"], maven_sdk="4.8.7.B", test_framework="junit5")
    self.assertEqual(standalone["testFramework"], "junit5")
    self.assertIn("junit-jupiter", standalone["files"][-1]["content"])
    self.assertEqual(sum("org.junit.jupiter.api.Test" in row["content"] for row in standalone["files"]), 4)
    self.assertEqual(standalone["maven"]["starterTest"], "example.starter.WxJavaStarterTest")
    startup, = [row for row in standalone["files"] if row["path"].endswith("/WxJavaStarterTest.java")]
    self.assertIn("WxPayService.class", startup["content"])
    self.assertIn("pay.getNotifyUrl()", startup["content"])
    self.assertNotIn("WX_PAY_REFUND_NOTIFY_URL", startup["content"])
    self.assertEqual(standalone["files"][-1]["content"].count("wx-java-pay-spring-boot-starter"), 1)
    self.assertEqual(standalone["maven"]["java17"], "mvn -Pboot3 test")
    phrase = "公众号网页授权后下单支付"
    hint = await self.call(session, "search_capability", query=phrase)
    self.assertEqual(hint["channelHint"], "wechat")
    refund = await self.call(session, "plan_integration", topic=phrase, answers={"merchant": "direct"})
    self.assertEqual(refund["id"], "refund")
    checkout_plan = await self.call(session, "plan_integration", topic=phrase,
                                    answers=dict(refund["answers"], refund="no", sharing="no"))
    selected = checkout_plan["steps"][0]["template"]["scenarios"]
    self.assertEqual(selected, ["mp-oauth", "pay-jsapi", "pay-notify"])
    complete = phrase + "，境内普通商户 V3，不需要退款，不分账"
    intent = await self.call(session, "search_capability", query=complete)
    self.assertEqual([row["id"] for row in intent["matches"]], selected)
    self.assertEqual(await self.call(session, "plan_integration", topic=complete, answers={}), checkout_plan)
    web = "微信内 H5 网页获取 OpenID 后发起支付"
    web_intent = await self.call(session, "search_capability", query=web)
    self.assertEqual(web_intent["channelHint"], "wechat")
    web_plan = await self.call(session, "plan_integration", topic=web + "，普通商户 V3，只收款", answers={})
    self.assertEqual(web_plan, checkout_plan)
    bound = "已有公众号 OpenID，只接 JSAPI 下单和支付通知"
    existing = await self.call(session, "search_capability", query=bound)
    self.assertEqual(existing["channelHint"], "jsapi-bound")
    pay_only = await self.call(session, "plan_integration", topic=bound + "，普通商户 V3，只收款", answers={})
    pair = pay_only["steps"][0]["template"]["scenarios"]
    self.assertEqual(pair, ["pay-jsapi", "pay-notify"])
    exported = await self.call(session, "get_example", scenario=pair[0], include_scenarios=pair[1:],
                               template="all", maven_sdk="4.8.7.B")
    self.assertEqual(len(exported["starters"]), 1)
    self.assertEqual([Path(row["path"]).name for row in exported["files"] if row["path"].endswith("CheckoutTest.java")],
                     ["BoundCheckoutTest.java"])
    checkout_tests = await self.call(session, "get_example", scenario=selected[0], template="test",
                                     include_scenarios=selected[1:], test_framework="junit5")
    flow_test, = [row for row in checkout_tests["files"] if row["path"].endswith("/MpCheckoutTest.java")]
    self.assertEqual(flow_test["content"].count("@Test"), 4)
    self.assertIn("org.junit.jupiter.api.Test", flow_test["content"])
    native = await self.call(session, "plan_integration", topic="PC 网站扫码支付", answers={})
    checkout, = native["steps"]
    self.assertEqual(checkout["template"]["path"], "templates/pay-native")
    flow = await self.call(session, "search_capability", query="PC 网站扫码支付，出码、查单和通知")
    expected = ["pay-native", "pay-order-query", "pay-notify"]
    self.assertEqual([row["id"] for row in flow["matches"]], expected)
    planned = await self.call(session, "plan_integration", topic=flow["topic"], answers=flow["answers"])
    selection = planned["steps"][0]["template"]["scenarios"]
    self.assertEqual(selection, expected)
    native = await self.call(session, "get_example", scenario=selection[0], template="all",
                             include_scenarios=selection[1:], maven_sdk="4.8.7.B")
    files = {Path(item["path"]).name: item["content"] for item in native["files"]}
    self.assertIn("TradeTypeEnum.NATIVE", files["PayNativeService.java"])
    full = await self.call(session, "plan_integration", topic="payment", answers=dict(flow["answers"], refund="full"))
    request = "PC 网站扫码支付，出码、查单和通知，申请退款、查询退款和退款通知，普通商户 V3"
    pending = await self.call(session, "plan_integration", topic=request, answers={})
    self.assertEqual(pending["id"], "sharing")
    self.assertEqual(await self.call(session, "plan_integration", topic=request,
                                     answers=dict(pending["answers"], sharing="no")), full)
    combined = full["steps"][0]["template"]["scenarios"]
    self.assertEqual(combined, expected + ["pay-refund", "pay-refund-query", "pay-refund-notify"])
    exported = await self.call(session, "get_example", scenario=combined[0], include_scenarios=combined[1:],
                               template="all", maven_sdk="4.8.7.B")
    paths = {Path(row["path"]).name for row in exported["files"]}
    self.assertTrue({"PayRefundController.java", "PaymentStatusTest.java", "PaymentEventIsolationTest.java",
                     "RefundStatusTest.java", "RefundRecoveryTest.java"} <= paths)
    self.assertNotIn("PayJsapiController.java", files)
    self.assertIn("PayNativeController.class", files["WxJavaStarterTest.java"])
    self.assertIn("WX_PAY_NOTIFY_URL", files["application-wxjava.yaml"])
    self.assertEqual(files["pom.xml"].count("wx-java-pay-spring-boot-starter"), 1)
    self.assertTrue((await session.call_tool("get_example", {
      "scenario": "pay-jsapi", "template": "all", "maven_sdk": "auto"})).isError)
    self.assertTrue((await session.call_tool("get_example", {
      "scenario": "pay-jsapi", "template": "test", "test_framework": "auto"})).isError)
    natural = await self.call(session, "plan_integration", topic="小程序手机号授权", answers={})
    self.assertEqual(natural["topic"], "miniapp-phone")
    for phrase, expected in (("小程序登录后暂不绑定手机号", ["miniapp-login"]),
                             ("已实现小程序登录，只需绑定手机号", ["miniapp-phone"]),
                             ("小程序登录成功后绑定手机号", ["miniapp-login", "miniapp-phone"])):
      planned = await self.call(session, "plan_integration", topic=phrase, answers={})
      self.assertEqual([step["scenario"] for step in planned["steps"]], expected)
    accounts = await self.call(session, "search_capability", query="多账号切换")
    self.assertEqual(accounts["topic"], "account-mode")
    tenant = await self.call(session, "plan_integration", topic="多个小程序登录", answers={})
    self.assertEqual(tenant["steps"][0]["scenario"], "multi-tenant")
    self.assertEqual(tenant["dependencies"][0]["artifact"], "wx-java-miniapp-multi-spring-boot-starter")
    self.assertEqual(tenant["steps"][0]["template"]["path"], "templates/multi-tenant")
    exported = await self.call(session, "get_example", scenario="multi-tenant", template="all",
                               maven_sdk="4.8.7.B", test_framework="junit5")
    self.assertEqual(exported["starter"], "wx-java-miniapp-multi-spring-boot-starter")
    self.assertIn("verifiedTenant", exported["files"][0]["content"])
    self.assertTrue((await session.call_tool("get_example", {
      "scenario": "multi-tenant", "include_scenarios": ["miniapp-login"], "template": "all"})).isError)
    query = "多租户小程序手机号一键登录"
    question = await self.call(session, "plan_integration", topic=query, answers={})
    self.assertEqual(set(question["choices"]), {"multi-tenant-phone", "multi-tenant-phone-only"})
    resumed = await self.call(session, "plan_integration", topic=query,
                              answers={question["id"]: "multi-tenant-phone-only"})
    phone, = resumed["steps"]
    self.assertEqual(phone["scenario"], "miniapp-phone")
    self.assertEqual(phone["template"]["miniappMode"], "multi")
    identity = await self.call(session, "search_capability", query="小程序一键登录并绑定手机号")
    self.assertEqual([item["id"] for item in identity["matches"]], ["miniapp-login", "miniapp-phone"])
    combined = await self.call(session, "plan_integration", topic=identity["topic"], answers=identity["answers"])
    self.assertEqual([s["scenario"] for s in combined["steps"]], ["miniapp-login", "miniapp-phone"])
    self.assertEqual(len(combined["dependencies"]), 1)
    pair = combined["steps"][0]["template"]["scenarios"]
    self.assertEqual(pair, ["miniapp-login", "miniapp-phone"])
    tests = await self.call(session, "get_example", scenario=pair[0], include_scenarios=pair[1:], template="test")
    self.assertTrue(any(row["path"].endswith("/MiniappLoginPhoneTest.java") for row in tests["files"]))
    existing = await self.call(session, "search_capability", query="多租户小程序登录已接好，只绑手机号")
    self.assertEqual([item["id"] for item in existing["matches"]], ["miniapp-phone"])
    reuse = await self.call(session, "plan_integration", topic=existing["topic"], answers=existing["answers"])
    step, = reuse["steps"]
    template = step["template"]
    phone = await self.call(session, "get_example", scenario=template["scenarios"][0], template="all",
                            miniapp_mode=template["miniappMode"])
    self.assertEqual(phone["starter"], "wx-java-miniapp-multi-spring-boot-starter")
    self.assertEqual(len(phone["files"]), 4)
    multiple = await self.call(session, "search_capability", query="多个小程序登录并绑定手机号")
    self.assertEqual([item["id"] for item in multiple["matches"]], ["multi-tenant", "miniapp-phone"])
    self.assertEqual(multiple["answers"], {"entry": "multi-tenant-phone"})
    plan = await self.call(session, "plan_integration", topic=multiple["topic"], answers=multiple["answers"])
    self.assertEqual([s["scenario"] for s in plan["steps"]], ["multi-tenant", "miniapp-phone"])
    dependency, = plan["dependencies"]
    self.assertEqual(dependency["artifact"], "wx-java-miniapp-multi-spring-boot-starter")
    self.assertEqual(plan["steps"][1]["template"]["status"], "review")
    pair = plan["steps"][1]["template"]["scenarios"]
    self.assertEqual(pair, ["multi-tenant", "miniapp-phone"])
    self.assertEqual(plan["steps"][0]["template"]["scenarios"], pair)
    export = await self.call(session, "get_example", scenario=pair[0], include_scenarios=pair[1:], template="all")
    self.assertEqual(export["starters"], [dependency["artifact"]])
    self.assertTrue(any("verifiedIdentity" in f["content"] for f in export["files"] if f["role"] == "controller"))
    self.assertFalse(any("MiniappPhoneService" in f["content"] for f in export["files"]))
    self.assertTrue(any(f["path"].endswith("/MultiTenantLoginPhoneTest.java") for f in export["files"]))
    cp = await self.call(session, "search_capability", query="企业微信网页授权后发送应用消息")
    self.assertEqual([item["id"] for item in cp["matches"]], ["cp-oauth", "cp-message"])
    combined = await self.call(session, "plan_integration", topic=cp["topic"], answers=cp["answers"])
    pair = combined["steps"][0]["template"]["scenarios"]
    tests = await self.call(session, "get_example", scenario=pair[0], include_scenarios=pair[1:], template="test")
    self.assertTrue(any(row["path"].endswith("/CpOauthMessageTest.java") for row in tests["files"]))
    scope = await self.call(session, "search_capability", query="snsapi_base")
    self.assertEqual(set(scope["candidates"]), {"mp-oauth", "cp-oauth"})
    for phrase, expected in (("微信内 H5 登录", "mp-oauth"), ("企业微信内 H5 登录 snsapi_base", "cp-oauth")):
      login = await self.call(session, "plan_integration", topic=phrase, answers={})
      self.assertEqual([s["scenario"] for s in login["steps"]], [expected])
      self.assertEqual(login["steps"][0]["template"]["path"], "templates/" + expected)
    proxy = await self.call(session, "get_example", scenario="http-proxy", template="all")
    self.assertEqual(proxy["sdks"], ["weixin-java-mp"])
    self.assertIn("setHttpProxyHost", proxy["files"][0]["content"])
    self.assertIn("ApacheSimpleGetRequestExecutor", proxy["files"][1]["content"])
    redis = await self.call(session, "get_example", scenario="shared-redis", template="all", test_framework="junit5")
    self.assertEqual(redis["framework"], "Java")
    self.assertEqual([item["role"] for item in redis["files"]], ["service", "test"])
    self.assertIn("org.junit.jupiter.api.Test", redis["files"][1]["content"])
    product = await self.call(session, "plan_integration", topic="小店 SKU 比价", answers={})
    self.assertEqual(product["steps"][0]["template"]["path"], "templates/store-product")
    combined_store = await self.call(session, "get_example", scenario="store-product",
                                     include_scenarios=["store-order", "store-delivery", "store-after-sale"], template="all")
    self.assertEqual(combined_store["starters"], ["wx-java-store-spring-boot-starter"])
    self.assertEqual(sum(row["role"] == "config" for row in combined_store["files"]), 1)
    order = await self.call(session, "plan_integration", topic="查询小店订单", answers={})
    self.assertEqual(order["steps"][0]["template"]["path"], "templates/store-order")
    config = await self.call(session, "get_example", scenario="store-order", template="config")
    self.assertIn("http-client-type: HttpClient", config["files"][0]["content"])
    delegated = await self.call(session, "plan_integration", topic="第三方平台授权后代公众号读取菜单", answers={})
    sequence = delegated["steps"][0]["template"]["scenarios"]
    self.assertEqual(sequence, ["open-authorize", "open-mp"])
    views = await self.call(session, "get_example", scenario=sequence[0], include_scenarios=sequence[1:], template="all")
    self.assertEqual(views["starters"], ["wx-java-open-spring-boot-starter"])
    self.assertEqual(sum(f["role"] == "config" for f in views["files"]), 1)
    code = await self.call(session, "plan_integration", topic="第三方平台授权后代小程序生成码", answers={})
    self.assertEqual(code["steps"][1]["template"]["scenarios"], ["open-authorize", "open-miniapp"])
    legacy = await session.call_tool("get_example", {"scenario": "open-miniapp", "template": "all", "maven_sdk": "4.1.0"})
    self.assertTrue(legacy.isError)
    self.assertIn("checkPath", legacy.content[0].text)
    platform = await self.call(session, "plan_integration", topic="第三方平台授权回调", answers={})
    self.assertEqual(platform["steps"][0]["template"]["path"], "templates/open-authorize")
    sample = await self.call(session, "get_example", scenario="open-authorize", template="all", maven_sdk="4.8.7.B")
    self.assertTrue(any("auth_code" in f["content"] for f in sample["files"] if f["role"] == "controller"))
    self.assertTrue(any("WX_OPEN_APP_ID" in f["content"] for f in sample["files"] if f["role"] == "config"))
    website = await self.call(session, "plan_integration", topic="PC 网站微信扫码登录", answers={})
    self.assertEqual(website["steps"][0]["scenario"], "website-login")
    self.assertNotIn("configurationExample", website["dependencies"][0])
    qr = await self.call(session, "get_example", scenario="website-login")
    self.assertIn("buildQrConnectUrl", qr["guide"])
    app = await self.call(session, "plan_integration", topic="Android 微信登录", answers={})
    self.assertFalse(app["scenarios"])
    self.assertIn("移动应用", " ".join(app["notes"]))
    mobile = await self.call(session, "plan_integration", topic="微信 APP 支付", answers={})
    step, = mobile["steps"]
    self.assertEqual(step["template"]["path"], "templates/pay-app")
    mobile = await self.call(session, "plan_integration", topic="微信 APP 支付，下单、查单和通知", answers={})
    selection = mobile["steps"][0]["template"]["scenarios"]
    self.assertEqual(selection, ["pay-app", "pay-order-query", "pay-notify"])
    checkout = await self.call(session, "get_example", scenario=selection[0], template="all",
                               include_scenarios=selection[1:], maven_sdk="4.8.7.B")
    files = {Path(row["path"]).name: row["content"] for row in checkout["files"]}
    self.assertIn("TradeTypeEnum.APP", files["PayAppService.java"])
    self.assertIn("PayAppController.class", files["WxJavaStarterTest.java"])
    self.assertNotIn("PayJsapiService.java", files)
    self.assertEqual(checkout["starters"], ["wx-java-pay-spring-boot-starter"])
    cp_login = await self.call(session, "get_example", scenario="cp-oauth", template="all")
    self.assertEqual(cp_login["starter"], "wx-java-cp-spring-boot-starter")
    self.assertIn("CpOauthService.java", {Path(row["path"]).name for row in cp_login["files"]})
    for phrase, expected in (("微信内 H5 支付", "pay-jsapi"), ("微信外浏览器支付", "pay-h5")):
      payment = await self.call(session, "plan_integration", topic=phrase, answers={})
      self.assertEqual([s["scenario"] for s in payment["steps"]], [expected])
      self.assertEqual(payment["steps"][0]["template"]["path"], "templates/" + expected)
      flow = await self.call(session, "search_capability", query=phrase + "，下单、查单和通知")
      selection = [expected, "pay-order-query", "pay-notify"]
      self.assertEqual([row["id"] for row in flow["matches"]], selection)
      planned = await self.call(session, "plan_integration", topic=flow["topic"], answers=flow["answers"])
      scenarios = planned["steps"][0]["template"]["scenarios"]
      self.assertEqual(scenarios, selection)
      checkout = await self.call(session, "get_example", scenario=scenarios[0], template="all",
                                 include_scenarios=scenarios[1:], maven_sdk="4.8.7.B")
      files = {Path(row["path"]).name: row["content"] for row in checkout["files"]}
      self.assertNotIn("PayNativeController", files["WxJavaStarterTest.java"])
      if expected == "pay-h5":
        self.assertIn("verifiedPayerIp", files["PayH5Controller.java"])
        self.assertIn("TradeTypeEnum.H5", files["PayH5Service.java"])
        self.assertIn("PayH5Controller.class", files["WxJavaStarterTest.java"])
      else:
        self.assertIn("TradeTypeEnum.JSAPI", files["PayJsapiService.java"])
        self.assertNotIn("PayH5Service.java", files)
    lookup = await self.call(session, "plan_integration", topic="只查小程序支付状态", answers={})
    self.assertEqual(lookup["topic"], "pay-order-query")
    self.assertIn("pay.queryOrderV3(null, orderNo)", lookup["steps"][0]["examples"][0])
    existing = await self.call(session, "search_capability", query="已有扫码支付，只接查单和通知")
    pair = ["pay-order-query", "pay-notify"]
    self.assertEqual([row["id"] for row in existing["matches"]], pair)
    for phrase in ("已完成 Native 下单，查单和通知", "已有 JSAPI 下单，只接查单和通知",
                   "已有扫码支付，只接查单和通知，不需要退款和分账"):
      reuse = await self.call(session, "plan_integration", topic=phrase, answers={})
      self.assertEqual([s["scenario"] for s in reuse["steps"]], pair)
      self.assertEqual(reuse["steps"][0]["template"]["scenarios"], pair)
    lookup = await self.call(session, "plan_integration", topic=existing["topic"], answers=existing["answers"])
    self.assertEqual([step["scenario"] for step in lookup["steps"]], pair)
    selection = lookup["steps"][0]["template"]["scenarios"]
    followups = await self.call(session, "get_example", scenario=selection[0], include_scenarios=selection[1:],
                                template="all", maven_sdk="4.8.7.B")
    self.assertEqual(followups["scenarios"], pair)
    flow, = [row for row in followups["files"] if row["path"].endswith("/PaymentStatusTest.java")]
    self.assertEqual(flow["content"].count("@Test"), 4)
    self.assertEqual(followups["starters"], ["wx-java-pay-spring-boot-starter"])
    main = "".join(row["content"] for row in followups["files"] if row["path"].startswith("src/main/"))
    self.assertNotIn("createOrderV3", main)
    self.assertNotIn("WX_PAY_NOTIFY_URL", main)
    query_test, = [row for row in followups["files"] if row["path"].endswith("/PayOrderQueryTest.java")]
    self.assertIn("verify(pay, never()).createOrderV3", query_test["content"])
    intent = await self.call(session, "search_capability", query="退款查询和回调")
    self.assertEqual(intent["answers"], {"merchant": "direct-refund-followup"})
    new_refund = await self.call(session, "plan_integration", topic="申请退款后查询退款状态", answers={})
    self.assertEqual(new_refund["steps"][0]["template"]["scenarios"], ["pay-refund", "pay-refund-query"])
    prior = await self.call(session, "search_capability", query="申请退款已实现，现在只接查询和回调")
    self.assertEqual(prior["answers"], intent["answers"])
    timeout = await self.call(session, "plan_integration", topic="退款申请超时了，怎么查询结果", answers={})
    self.assertEqual([step["scenario"] for step in timeout["steps"]], ["pay-refund-query"])
    pair = ["pay-refund-query", "pay-refund-notify"]
    self.assertEqual([row["id"] for row in intent["matches"]], pair)
    followup = await self.call(session, "plan_integration", topic=intent["topic"], answers=intent["answers"])
    self.assertEqual(followup["steps"][0]["template"]["scenarios"], pair)
    refund_tests = await self.call(session, "get_example", scenario=pair[0], include_scenarios=pair[1:],
                                   template="test", test_framework="junit5")
    status_test, = [row for row in refund_tests["files"] if row["path"].endswith("/RefundStatusTest.java")]
    self.assertEqual(status_test["content"].count("@Test"), 4)
    self.assertIn("org.junit.jupiter.api.Test", status_test["content"])
    refund = await self.call(session, "plan_integration", topic="按商户订单号查询退款", answers={})
    self.assertIn("out_refund_no", refund["question"])
    self.assertEqual(list(refund["choices"]), ["pay-refund-query"])
    self.assertNotIn("steps", refund)
    for phrase in ("微信退款", "微信小店退款回调", "跨境支付退款查询"):
      question = await self.call(session, "plan_integration", topic=phrase, answers={})
      self.assertEqual(question["status"], "question")
      self.assertNotIn("steps", question)
    for phrase, scenario, method in (("小程序支付订单查询", "pay-order-query", "queryOrderV3"),
                                     ("已有 Native 扫码支付，只查订单状态", "pay-order-query", "queryOrderV3"),
                                     ("扫码支付已经下单，只接收回调", "pay-notify", "parseOrderNotifyV3Result"),
                                     ("微信内 H5 支付回调", "pay-notify", "parseOrderNotifyV3Result"),
                                     ("小程序支付下单超时，只查支付结果", "pay-order-query", "queryOrderV3"),
                                     ("小程序支付成功回调", "pay-notify", "parseOrderNotifyV3Result"),
                                     ("微信支付完成后发小程序订阅消息", "miniapp-subscribe", "sendSubscribeMsg"),
                                     ("退款成功后给用户发小程序订阅消息", "miniapp-subscribe", "sendSubscribeMsg"),
                                     ("小程序支付退款通知", "pay-refund-notify", "parseRefundNotifyV3Result"),
                                     ("收到微信退款的回调", "pay-refund-notify", "parseRefundNotifyV3Result"),
                                     ("微信支付查询分账结果", "pay-profit-sharing-query", "profitSharingQueryV3"),
                                     ("小程序支付退款查询", "pay-refund-query", "refundQueryV3"),
                                     ("微信支付退款单查询", "pay-refund-query", "refundQueryV3")):
      matched = await self.call(session, "search_capability", query=phrase)
      self.assertEqual([r["id"] for r in matched["matches"]], [scenario])
      result = await self.call(session, "plan_integration", topic=phrase, answers={})
      self.assertEqual(result["topic"], scenario)
      service = await self.call(session, "get_example", scenario=scenario, template="service")
      self.assertIn("." + method + "(", service["files"][0]["content"])
      self.assertNotIn(".refundV3(", service["files"][0]["content"])
      self.assertNotIn(".createOrderV3(", service["files"][0]["content"])
      config = await self.call(session, "get_example", scenario=scenario, template="config")
      yaml = config["files"][0]["content"]
      self.assertNotIn("WX_PAY_NOTIFY_URL", yaml)
      self.assertEqual("WX_PAY_REFUND_NOTIFY_URL" in yaml, scenario == "pay-refund-notify")

  async def check_tools(self, session):
    prompt = await self.call(session, "search_capability", query="订阅消息")
    self.assertEqual(set(prompt["candidates"]), {"miniapp-subscribe", "mp-subscribe"})
    mp = await self.call(session, "plan_integration", topic="公众号订阅通知", answers={})
    self.assertEqual(mp["topic"], "mp-subscribe")
    self.assertEqual(mp["steps"][0]["template"]["path"], "templates/mp-subscribe")
    subscription = await self.call(session, "get_example", scenario="mp-subscribe", template="service")
    self.assertIn("getSubscribeMsgService().send(", subscription["files"][0]["content"])
    self.assertIn("getSubscribeMsgService().send(", mp["steps"][0]["examples"][0])
    result = await self.call(session, "search_capability", query="小程序登录")
    example = await self.call(session, "get_example", scenario=result["matches"][0]["id"])
    self.assertIn("getSessionInfo", example["guide"])
    template = await self.call(session, "get_example", scenario="miniapp-login", template="all")
    self.assertEqual({row["role"] for row in template["files"]}, {"controller", "service", "test", "config"})
    self.assertEqual(template["starter"], "wx-java-miniapp-spring-boot-starter")
    standalone = await self.call(session, "get_example", scenario="miniapp-login", template="all", maven_sdk="auto")
    self.assertEqual(standalone["files"][-1]["path"], "pom.xml")
    self.assertEqual(standalone["maven"]["starterTest"], "example.starter.WxJavaStarterTest")
    startup, = [row for row in standalone["files"] if row["path"].endswith("/WxJavaStarterTest.java")]
    self.assertIn("WxMaServiceHttpClientImpl", startup["content"])
    self.assertNotIn("WxMpService", startup["content"])
    self.assertEqual(standalone["maven"]["sdkVersion"], (ROOT / "target/ai-reference/version.txt").read_text().strip())
    self.assertIn("wx-java-miniapp-spring-boot-starter", standalone["files"][-1]["content"])
    secure = await self.call(session, "plan_integration", topic="公众号安全模式回调", answers={})
    intent = await self.call(session, "search_capability", query="公众号安全模式回调")
    self.assertEqual(secure, await self.call(session, "plan_integration", topic=intent["topic"],
                                             answers=intent["answers"]))
    inbound = await self.call(session, "plan_integration", topic="公众号安全模式接收文本消息并自动回复", answers={})
    self.assertEqual(inbound, secure)
    self.assertFalse(secure["steps"][0]["examples"])
    self.assertIn("requireEncryption", secure["steps"][0]["template"]["integration"])
    encrypted = await self.call(session, "get_example", scenario="mp-message", template="all",
                                mp_encrypted=secure["steps"][0]["template"]["mpEncrypted"])
    self.assertTrue(encrypted["mpEncrypted"])
    config, = [f for f in encrypted["files"] if f["role"] == "config"]
    self.assertIn("aes-key: ${WX_MP_AES_KEY}", config["content"])
    self.assertTrue((await session.call_tool("get_example", {"scenario": "mp-oauth", "template": "all",
                                                             "mp_encrypted": True})).isError)
    welcome = await self.call(session, "plan_integration", topic="公众号关注后自动回复", answers={})
    self.assertIn("welcomeOnce", welcome["steps"][0]["template"]["integration"])
    request = "给公众号粉丝发送消息"
    question = await self.call(session, "plan_integration", topic=request, answers={})
    self.assertEqual(set(question["choices"]), {"push", "subscribe"})
    push = await self.call(session, "plan_integration", topic=request, answers={question["id"]: "subscribe"})
    self.assertEqual(push["steps"][0]["scenario"], "mp-subscribe")
    single = await self.call(session, "get_example", scenario="mp-message", template="controller")
    self.assertEqual(len(single["files"]), 1)
    self.assertIn("@RestController", single["files"][0]["content"])
    self.assertTrue((await session.call_tool("get_example", {"scenario": "mp-message", "template": "../"})).isError)
    config = await self.call(session, "get_configuration", module="ma")
    self.assertIn("miniapp-multi", config["artifact"])
    self.assertIn("WX_NORTH_APP_ID", config["configuration"])
    hits = await self.call(session, "search_api", module="miniapp", query="getPhoneNumber", limit=1)
    self.assertEqual(len(hits["items"]), 1)
    hit = hits["items"][0]
    method = await self.call(session, "get_method", service=hit["service"], method=hit["method"])
    self.assertEqual(sorted(len(m["parameters"]) for m in method["methods"]), [1, 2])
    bean = await self.call(session, "get_bean", name="WxMaJscode2SessionResult")
    self.assertTrue(any("session_key" in field.get("SerializedName", "") for field in bean["fields"]))
    self.assertIn("getSessionKey", [m["name"] for m in bean["accessors"]])
    merchant = await self.call(session, "get_bean", name="WxPayConfig", accessor="getMchId")
    self.assertEqual(merchant["accessors"], [{"name": "getMchId", "parameters": [], "returnType": "java.lang.String"}])
    self.assertNotIn("fields", merchant)
    self.assertTrue((await session.call_tool("get_bean", {"name": "WxPayConfig", "accessor": "getMchid"})).isError)
    amount = await self.call(session, "get_bean", name="WxPayUnifiedOrderV3Request.Amount")
    self.assertIn("total", [field["name"] for field in amount["fields"]])
    comparison = await self.call(session, "compare_versions", service="WxMaUserService", method="getPhoneNumber")
    self.assertEqual(comparison["from"], "fixture")
    self.assertEqual(comparison["total"], 1)
    self.assertIsNone(comparison["items"][0]["before"])
    plan = await self.call(session, "plan_integration", topic="miniapp-login", answers={})
    self.assertEqual(plan["project"]["build"], "build.gradle")
    client = plan["dependencies"][0]["httpClient"]
    self.assertEqual(client["status"], "missingClasses")
    self.assertIn("org.apache.hc.core5.http.HttpEntity", client["missingClasses"])
    self.assertIn("getSessionInfo", plan["steps"][0]["examples"][0])
    self.assertEqual(plan["steps"][0]["preflight"]["status"], "unchecked")
    self.assertEqual(plan["steps"][0]["reuseEvidence"][0]["kind"], "call")
    self.assertNotIn("review", plan["steps"][0])
    review = await self.call(session, "plan_integration", topic="miniapp-login", answers={}, review=True,
                             with_snapshot=True)
    repeat = await self.call(session, "plan_integration", topic="miniapp-login", answers={}, review=True,
                             baseline=review["snapshot"])
    self.assertFalse(repeat["incremental"]["regressions"])
    self.assertFalse(repeat["incremental"]["improvements"])
    delivery = await self.call(session, "plan_integration", topic="miniapp-login", answers={}, handoff=True)
    self.assertIn("miniapp-login", delivery["markdown"])
    self.assertIn("wx.miniapp.config-storage.http-client-type", delivery["markdown"])
    self.assertNotIn("steps", delivery)
    self.assertNotIn("do-not-return", json.dumps(delivery))
    self.assertNotIn("WX_MA_SECRET", delivery["markdown"])
    checklist = await self.call(session, "plan_integration", topic="miniapp-login", answers={},
                                handoff=True, env_checklist=True)
    self.assertIn("`wx.miniapp.secret` | `WX_MA_SECRET`", checklist["markdown"])
    self.assertNotIn("do-not-return", json.dumps(checklist))
    website = await self.call(session, "plan_integration", topic="网站扫码登录", answers={},
                              handoff=True, env_checklist=True)
    self.assertIn("`wx.website.secret` | `WX_WEBSITE_SECRET`", website["markdown"])
    self.assertNotRegex(website["markdown"], "WX_MP_|do-not-return")
    self.assertTrue((await session.call_tool("plan_integration", {
      "topic": "miniapp-login", "answers": {}, "env_checklist": True})).isError)
    self.assertEqual(review["steps"][0]["review"]["dependency"], "resolved")
    business = review["steps"][0]["review"]["business"]
    self.assertEqual(business["checks"][0]["id"], "app_identity")
    self.assertEqual(business["sites"][0]["file"], "Gateway.java")
    self.assertEqual(business["sites"][0]["observed"], {})
    self.assertEqual(business["sites"][0]["injection"]["annotations"], {"Resource": 3})
    self.assertEqual(business["sites"][0]["factories"][0]["file"], "MiniConfig.java")
    generated = business["sites"][1]["injection"]
    self.assertEqual(generated["kind"], "lombokConstructor")
    self.assertEqual(generated["fieldAnnotations"], {"Qualifier": 4})
    self.assertNotIn("parameterAnnotations", generated)
    self.assertEqual(generated["configFiles"], ["lombok.config"])
    self.assertEqual(generated["compiled"], {
      "status": "present", "file": "build/classes/java/main/OtherGateway.class",
      "parameterIndex": 0, "annotations": ["Qualifier"],
    })
    compared = await self.call(session, "plan_integration", topic="miniapp-login", answers={},
                               review=True, compare_qualifiers=True)
    self.assertNotIn("do-not-return", json.dumps(compared))
    self.assertNotIn("internal-binding", json.dumps(compared))
    self.assertNotIn("injectionChecks", review["steps"][0]["review"])
    checks = compared["steps"][0]["review"]["injectionChecks"]
    pointer = "/business/traces/paths/0/calls/1/injection"
    groups = {row["group"]: row for row in checks if row["at"] == pointer}
    self.assertEqual(set(groups), {"factories", "implementations"})
    self.assertEqual(groups["factories"]["nameMatches"], [0])
    self.assertEqual(groups["factories"]["qualifierMatches"], [])
    self.assertEqual(groups["implementations"]["nameMatches"], [])
    self.assertEqual(groups["implementations"]["qualifierMatches"], [0])
    self.assertTrue(all(row["reason"] == "singleMatch" for row in groups.values()))
    options = dict(topic="miniapp-login", answers={}, review=True, injection_summary=True)
    self.assertTrue((await session.call_tool("plan_integration", options)).isError)
    summary = await self.call(session, "plan_integration", **options, compare_qualifiers=True)
    self.assertNotIn("steps", summary)
    self.assertEqual(summary["coverage"][0]["status"], "listed")
    self.assertEqual(len(summary["injectionChecks"]), len(checks))
    locations = {row["group"]: row["candidates"] for row in summary["injectionChecks"]
                 if row["at"] == "/steps/0/review" + pointer}
    self.assertEqual(locations["factories"][0]["file"], "LoginConfig.java")
    self.assertEqual(locations["implementations"][0]["file"], "Binding.java")
    self.assertNotIn("do-not-return", json.dumps(summary))
    self.assertNotIn("internal-binding", json.dumps(summary))
    refs = {row["detailRef"] for row in summary["injectionChecks"] if row["at"] == "/steps/0/review" + pointer}
    self.assertEqual(len(refs), 1)
    detail_options = dict(topic="miniapp-login", answers={}, review=True, compare_qualifiers=True,
                          injection_detail=refs.pop())
    selected = await self.call(session, "plan_integration", **detail_options)
    detail = selected["injectionDetail"]
    self.assertEqual({row["group"] for row in detail["checks"]}, set(groups))
    self.assertEqual(detail["site"]["file"], "Gateway.java")
    self.assertEqual(detail["context"]["implementation"]["file"], "Binding.java")
    self.assertEqual(detail["context"]["factories"][0]["classAnnotations"], {"Profile": 2})
    self.assertNotIn("OtherGateway.java", json.dumps(selected))
    self.assertNotIn("do-not-return", json.dumps(selected))
    self.assertNotIn("internal-binding", json.dumps(selected))
    self.assertTrue((await session.call_tool("plan_integration", {**detail_options, "injection_summary": True})).isError)
    compared_business = compared["steps"][0]["review"]["business"]
    sites = compared_business["sites"]
    self.assertNotIn("compiled", business["sites"][0]["injection"])
    resource = sites[0]["injection"]["compiled"]
    self.assertEqual(resource["valueStatus"], "literal")
    self.assertEqual(resource["annotations"], ["Resource"])
    self.assertEqual(resource["factoryComparisons"][0]["beanName"], "same")
    hop = compared_business["traces"]["paths"][0]["calls"][1]
    self.assertEqual(detail["injection"], hop["injection"])
    constructor = hop["injection"]["compiled"]
    self.assertEqual(constructor["parameterIndex"], 0)
    self.assertEqual(constructor["factoryComparisons"], [
      {"factoryIndex": 0, "status": "compared", "file": "build/classes/java/main/LoginConfig.class",
       "beanName": "same"},
    ])
    self.assertEqual(constructor["implementationComparisons"], [
      {"candidateIndex": 0, "status": "compared", "file": "build/classes/java/main/Binding.class",
       "componentName": "different", "qualifier": "same"},
    ])
    checked = sites[1]["injection"]["compiled"]
    self.assertEqual(checked["valueComparison"], "same")
    self.assertEqual(checked["factoryComparisons"], [
      {"factoryIndex": 0, "status": "compared", "file": "build/classes/java/main/MiniConfig.class",
       "beanName": "same"},
    ])
    path = business["traces"]["paths"][0]
    self.assertEqual(path["direction"], "callee")
    self.assertIn("identityPair", path["observed"])
    self.assertEqual(path["calls"][1]["interface"]["file"], "Accounts.java")
    self.assertEqual(path["calls"][1]["implementation"]["file"], "Binding.java")
    self.assertEqual(path["calls"][1]["injection"]["parameterAnnotations"], {"Qualifier": 5})
    factory = path["calls"][1]["factories"][0]
    self.assertEqual(factory["file"], "LoginConfig.java")
    self.assertEqual(factory["classAnnotations"], {"Profile": 2})
    self.assertEqual(factory["methodAnnotations"], {"Bean": 3})
    candidate = review["steps"][0]["review"]["testCandidates"][0]
    self.assertEqual(candidate["execution"]["status"], "passed")
    self.assertEqual(candidate["methods"][0]["execution"]["status"], "unknown")
    self.assertEqual(candidate["methods"][0]["calls"][0]["kind"], "direct")
    self.assertNotIn("do-not-return", json.dumps(review))
    self.assertNotIn("do-not-return", json.dumps(plan))
    first = await self.call(session, "guide_integration", topic="payment", answers={"merchant": "direct"})
    self.assertEqual(first["id"], "channel")
    artifacts = await self.call(session, "resolve_project_dependencies")
    self.assertEqual(len(artifacts["dependencies"]), 2)
    incomplete = await self.call(session, "preflight_scenario", scenario="miniapp-login")
    self.assertEqual(incomplete["status"], "failed")
    self.assertTrue(incomplete["diagnostics"])
    application = await self.call(session, "preflight_scenario", scenario="miniapp-login", template="main")
    self.assertEqual(application["status"], "failed")
    self.assertIn("file", application["diagnostics"][0])
    tests = await self.call(session, "preflight_scenario", scenario="miniapp-login", template="all",
                            test_framework="junit5", include_scenarios=["pay-jsapi"], java_package="com.shop.wechat")
    self.assertEqual(tests["javaPackage"], "com.shop.wechat")
    self.assertEqual(tests["scenarios"], ["miniapp-login", "pay-jsapi"])
    self.assertEqual(tests["status"], "failed")
    self.assertTrue((await session.call_tool("preflight_scenario", {
      "scenario": "miniapp-login", "include_scenarios": ["pay-jsapi"]})).isError)
    self.assertEqual(tests["testFramework"], "junit5")
    self.assertIn("JUnit 5", tests["next"])
    refund = await self.call(session, "get_example", scenario="pay-refund", template="service")
    self.assertIn("refundQueryV3", refund["files"][0]["content"])
    payment = await self.call(session, "get_example", scenario="pay-jsapi", template="config",
                              include_scenarios=["pay-notify", "pay-refund", "mp-oauth"])
    self.assertEqual(payment["files"][0]["content"].count("  pay:\n"), 1)
    self.assertNotIn("WX_MP_TOKEN", payment["files"][0]["content"])
    self.assertEqual(len(payment["starters"]), 2)
    service = "WxMaUserService"
    local = await self.call(session, "inspect_local_sdk", service=service)
    self.assertTrue(local["total"])
    available = await self.call(session, "check_method_available", service=service,
                                method="getPhoneNumber", parameter_types=["java.lang.String", "java.lang.String"])
    self.assertTrue(available["available"])
    candidates = await self.call(session, "find_compatible_api", service=service, keyword="Phone")
    self.assertGreaterEqual(candidates["total"], 2)
    metadata = await self.call(session, "check_configuration_keys", keys=["wx.miniapp.secret"])
    self.assertTrue(metadata["keys"][0]["sources"])
    report = await self.call(session, "diagnose_project")
    self.assertEqual(report["projects"][0]["modules"], {"miniapp": ["single"]})
    self.assertNotIn("do-not-return", json.dumps(report))

  async def test_checkout_defaults(self):
    await self.connect(ROOT / "scripts/ai-docs/wxjava_mcp.py")

  async def test_client_config_business_checks(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "mcp-config"]
    plain = subprocess.check_output(command)
    for topic, expected in (("小程序登录后绑定手机号", "miniapp-login, miniapp-phone"),
                            ("微信支付 V3 退款查询", "pay-refund-query")):
      with self.subTest(topic=topic):
        result = subprocess.run([*command, "--check", topic], capture_output=True, timeout=35)
        self.assertEqual(result.returncode, 0, result.stderr.decode())
        self.assertEqual(result.stdout, plain)
        self.assertTrue(result.stderr.decode().strip().endswith(expected))
    for topic, hint in (("企业微信发消息", "群机器人"), ("没有匹配的意图", "未匹配"), ("  ", "不能为空")):
      with self.subTest(topic=topic):
        result = subprocess.run([*command, "--check", topic], capture_output=True, timeout=35)
        self.assertEqual(result.returncode, 2)
        self.assertFalse(result.stdout)
        self.assertIn(hint, result.stderr.decode())

  async def test_client_config(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "mcp-config"]
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp, "商城 demo")
      project.mkdir()
      config = json.loads(subprocess.check_output(command, cwd=tmp))["mcpServers"]["wxjava"]
      self.assertEqual(config["command"], sys.executable)
      self.assertEqual(config["args"], ["-B", str(ROOT / "scripts/ai-docs/wxjava_mcp.py")])
      checked = subprocess.run([*command, "--format", "codex", "--project", project.name, "--check"],
                               cwd=tmp, capture_output=True, check=True, timeout=35)
      self.assertIn("miniapp-login", checked.stderr.decode())
      codex = tomllib.loads(checked.stdout.decode())["mcp_servers"]["wxjava"]
      self.assertEqual(codex["args"], [*config["args"], "--project", str(project.resolve())])
      self.assertFalse(list(project.iterdir()))
      invalid = subprocess.run([*command, "--project", command[2]], capture_output=True)
      self.assertEqual(invalid.returncode, 2)
      self.assertFalse(invalid.stdout)
      self.assertIn("--project", invalid.stderr.decode())
      (project / "pom.xml").write_text("<project><modelVersion>4.0.0</modelVersion></project>")
      async with stdio_client(StdioServerParameters(**codex)) as streams:
        async with ClientSession(*streams) as session:
          await session.initialize()
          result = await self.call(session, "plan_integration", topic="小程序登录", answers={})
          self.assertEqual([step["scenario"] for step in result["steps"]], ["miniapp-login"])

  async def check_tenant_guides(self, folder):
    version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
    jars = [ROOT / name / "target" / f"{name}-{version}.jar" for name in ("weixin-java-common", "weixin-java-miniapp")]
    cp = folder / "tenant-classpath.txt"
    plugin = "wx-java-miniapp-multi-solon-plugin"
    for solon in (False, True):
      if solon:
        jars.append(ROOT / "solon-plugins" / plugin / "target" / f"{plugin}-{version}.jar")
      mp = "wx-java-mp-multi-solon-plugin" if solon else "wx-java-mp-multi-spring-boot-starter"
      parent = "solon-plugins" if solon else "spring-boot-starters"
      extra = [ROOT / "weixin-java-mp/target" / f"weixin-java-mp-{version}.jar",
               ROOT / parent / mp / "target" / f"{mp}-{version}.jar"]
      cp.write_text("\n".join(map(str, jars + extra)))
      args = ["-B", str(folder / "scripts/ai-docs/wxjava_mcp.py"), "--classpath-file", str(cp)]
      async with stdio_client(StdioServerParameters(command=sys.executable, args=args)) as streams:
        async with ClientSession(*streams) as session:
          await session.initialize()
          guide = await self.call(session, "get_example", scenario="multi-tenant")
          plan = await self.call(session, "plan_integration", topic="multi-tenant", answers={})
          self.assertIn(plan["steps"][0]["examples"][0], guide["guide"])
          self.assertIn("下方示例使用 Solon" if solon else "下方示例使用原生 SDK", guide["guide"])
          report = await self.call(session, "preflight_scenario", scenario="multi-tenant")
          self.assertEqual(report["status"], "compiled")
          guide = await self.call(session, "get_example", scenario="multi-account")
          plan = await self.call(session, "plan_integration", topic="公众号多账号", answers={})
          self.assertEqual(plan["dependencies"][0]["artifact"], mp)
          self.assertEqual(plan["steps"][0]["template"]["registry"], mp)
          self.assertIn(plan["steps"][0]["examples"][0], guide["guide"])
          self.assertIn("services.getWxMpService(account)", guide["guide"])
          exported = await self.call(session, "get_example", scenario="multi-account", template="all")
          self.assertEqual(exported["registry"], mp)
          self.assertIn("services.getWxMpService(account)", exported["files"][0]["content"])
          self.assertIn("WxMpMultiServices", exported["files"][1]["content"])
          for options in ({}, {"template": "main"}):
            report = await self.call(session, "preflight_scenario", scenario="multi-account", **options)
            self.assertEqual(report["status"], "compiled")

  async def test_bundle(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      with ZipFile(bundle(directory=folder)) as archive:
        archive.extractall(folder)
      cli = folder / "scripts/ai-docs/wxjava.py"
      check = [sys.executable, "-B", str(cli), "mcp-config", "--check"]
      raw = subprocess.check_output(check, timeout=35)
      server = json.loads(raw)["mcpServers"]["wxjava"]
      self.assertEqual(server["args"], ["-B", str(cli.with_name("wxjava_mcp.py").resolve())])
      await self.check_tenant_guides(folder)
      old = folder / "old"
      module = "weixin-java-miniapp"
      service = "cn.binarywang.wx.miniapp.api.WxMaUserService"
      (old / module).mkdir(parents=True)
      (old / "version.txt").write_text("fixture")
      (old / "modules.json").write_text(json.dumps({module: {service: "fixture.java"}}))
      path = Path(module, service + ".json")
      data = json.loads((folder / "api" / path).read_text(encoding="utf-8"))
      data["methods"] = [row for row in data["methods"]
                         if row["name"] != "getPhoneNumber" or len(row["parameters"]) == 1]
      (old / path).write_text(json.dumps(data))
      project = folder / "app"
      project.mkdir()
      (project / "build.gradle").write_text("implementation 'com.github.binarywang:wx-java-miniapp-spring-boot-starter:1.0'")
      (project / "application.properties").write_text("wx.miniapp.secret=do-not-return")
      (project / "lombok.config").write_text(
        "# do-not-return\nconfig.stopBubbling = true\n"
        "lombok.copyableAnnotations += org.springframework.beans.factory.annotation.Qualifier\n")
      (project / "OtherGateway.java").write_text(
        'import cn.binarywang.wx.miniapp.api.WxMaService;\n'
        '@org.springframework.stereotype.Service\n'
        '@lombok.RequiredArgsConstructor class OtherGateway {\n'
        '@org.springframework.beans.factory.annotation.Qualifier("do-not-return") private final WxMaService client;\n'
        'void run() throws Exception {client.getUserService().getSessionInfo("do-not-return");}}')
      (project / "Gateway.java").write_text(
        'import cn.binarywang.wx.miniapp.api.WxMaService;\n'
        '@org.springframework.stereotype.Service class Gateway {\n'
        '@javax.annotation.Resource(name="do-not-return") private WxMaService client;\n'
        'private final Accounts accounts;\n'
        'Gateway(@org.springframework.beans.factory.annotation.Qualifier("do-not-return") Accounts a) {this.accounts = a;}\n'
        'void run() throws Exception {client.getUserService().getSessionInfo("do-not-return"); bind();}\n'
        'void bind() {accounts.find();}}')
      (project / "MiniConfig.java").write_text(
        'import cn.binarywang.wx.miniapp.api.WxMaService; class MiniConfig {'
        '@org.springframework.context.annotation.Bean("do-not-return") WxMaService create() {return null;}}')
      (project / "Accounts.java").write_text('interface Accounts { void find(); }')
      (project / "Binding.java").write_text(
        '@org.springframework.stereotype.Service("internal-binding")\n'
        '@org.springframework.beans.factory.annotation.Qualifier("do-not-return")\n'
        'class Binding implements Accounts { String appId, openId; public void find() {lookup(appId, openId);} '
        'void lookup(String app, String user) {} }')
      (project / "LoginConfig.java").write_text(
        'import org.springframework.context.annotation.Profile;\n'
        '@Profile("do-not-return") class LoginConfig {\n'
        '@org.springframework.context.annotation.Bean("do-not-return") Binding create() {return new Binding();}}')
      compile_fixture(project, project / "OtherGateway.java", product="miniapp",
                      extra=[project / (name + ".java") for name in
                             ("MiniConfig", "Gateway", "Accounts", "Binding", "LoginConfig")])
      tests = project / "src/test/java"
      tests.mkdir(parents=True)
      (tests / "LoginTest.java").write_text(
        'import cn.binarywang.wx.miniapp.api.WxMaService; class LoginTest {'
        '@Test void run(WxMaService client) {client.getUserService().getSessionInfo(null);}}')
      reports = project / "build/test-results/test"
      reports.mkdir(parents=True)
      (reports / "TEST-LoginTest.xml").write_text(
        '<testsuite><testcase classname="LoginTest" name="do-not-return"/></testsuite>')
      options = ("--project", project, "--compare", old, "--classpath-file", fixture_classpath(folder))
      await self.connect(folder / "scripts/ai-docs/wxjava_mcp.py", *options)
      if os.getenv("WXJAVA_MCP_COMMAND"):
        await self.connect(None, *options)
      # The server can start even when its guide catalog is missing.
      (folder / "docs/ai/capabilities.json").unlink()
      failed = subprocess.run(check, capture_output=True, timeout=35)
      self.assertEqual(failed.returncode, 2)
      self.assertFalse(failed.stdout)
      self.assertIn("MCP 自检调用 search_capability 失败", failed.stderr.decode())


if __name__ == "__main__":
  unittest.main()
