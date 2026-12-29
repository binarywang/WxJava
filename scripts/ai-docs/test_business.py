"""Exercise business review against the real guides and isolated application fixtures."""
import json
import os
from pathlib import Path
import tempfile
import unittest

from bundle import ROOT
from business import PAY_WRITES, RULES
from completeness import summarize_injections
from handoff import handoff
from plan import plan
from reuse import clean
from templates import compose, export_template


PAY_IMPORT = "import com.github.binarywang.wxpay.service.WxPayService;\n"


class BusinessTests(unittest.TestCase):
  def setUp(self):
    tmp = tempfile.TemporaryDirectory()
    self.addCleanup(tmp.cleanup)
    self.root = Path(tmp.name)
    (self.root / "pom.xml").write_text("<project/>")
    self.java = self.root / "Entry.java"

  def review(self, scenario):
    result = plan(ROOT, self.root, None, scenario, {}, build="pom.xml", review=True)
    self.assertEqual(result["status"], "review")
    return result["steps"][0]["review"]

  def test_secure_mp_callback_review_tracks_each_production_requirement(self):
    project = self.root / "shop"
    export_template(compose(ROOT, ["mp-message"], mp_encrypted=True, maven_sdk="4.8.7.B"), project)

    def review(baseline=None):
      return plan(ROOT, project, None, "公众号安全模式回调", {}, review=True, with_snapshot=True, baseline=baseline)

    original = review()
    requirements = original["steps"][0]["review"]["business"]["mpEncryption"]
    self.assertEqual(set(requirements), {"mpDecrypt", "mpEncryptReply", "mpRequireEncryption", "mpRejectMissingKey"})
    for key, location in requirements.items():
      self.assertGreater(location["line"], 0)
      self.assertTrue((project / location["file"]).is_file())
      self.assertEqual(original["snapshot"]["scenarios"]["mp-message"]["gaps"][key], 0)
    for key, old, new in (
        ("mpDecrypt", "WxMpXmlMessage.fromEncryptedXml(xml, encryption, timestamp, nonce, msgSignature)",
         "WxMpXmlMessage.fromXml(xml)"),
        ("mpEncryptReply", "out.toEncryptedXml(encryption)", "out.toXml()"),
        ("mpRequireEncryption", "return true;", "return false;"),
        ("mpRejectMissingKey", "throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);", "return null;")):
      with self.subTest(key=key):
        path = project / requirements[key]["file"]
        before = path.read_text()
        self.assertIn(old, before)
        path.write_text(before.replace(old, new) + "\n// " + old + "\n")
        broken = review(original["snapshot"])
        self.assertIsNone(broken["steps"][0]["review"]["business"]["mpEncryption"][key])
        self.assertIn(key, [item["metric"] for item in broken["incremental"]["regressions"]])
        self.assertIn(key, handoff(broken)["markdown"])
        path.write_text(before)
        fixed = review(broken["snapshot"])
        self.assertIn(key, [item["metric"] for item in fixed["incremental"]["improvements"]])
    plain = plan(ROOT, project, None, "公众号明文回调", {}, review=True)
    self.assertNotIn("mpEncryption", plain["steps"][0]["review"]["business"])
    with self.assertRaisesRegex(ValueError, "范围不同"):
      plan(ROOT, project, None, "公众号明文回调", {}, review=True, baseline=original["snapshot"])

  def test_secure_mp_review_ignores_lookalikes_and_test_sources(self):
    self.java.write_text("""
      import example.other.WxMpXmlMessage;
      import example.other.WxMpXmlOutMessage;
      class Entry {
        boolean requireEncryption() { return true; }
        void handle(WxMpXmlOutMessage out) {
          String ignored = "private-marker WxMpXmlMessage.fromEncryptedXml()";
          WxMpXmlMessage.fromEncryptedXml(xml, config, time, nonce, signature);
          out.toEncryptedXml(config);
        }
      }
    """)
    tests = self.root / "src/test/java"
    tests.mkdir(parents=True)
    for name in ("MpMessageController", "MpMessageService"):
      target = tests / (name + ".java")
      target.write_bytes((ROOT / "docs/ai/templates/mp-message" / target.name).read_bytes())
    report = self.review("公众号加密回调")
    self.assertFalse(any(report["business"]["mpEncryption"].values()))
    self.assertNotIn("private-marker", json.dumps(report))

  def test_real_guides(self):
    catalog = json.loads((ROOT / "docs/ai/capabilities.json").read_text(encoding="utf-8"))
    self.assertEqual(set(RULES), {row["id"] for row in catalog["capabilities"]})
    for name in RULES:
      with self.subTest(name=name):
        step = plan(ROOT, self.root, None, name, {})["steps"][0]
        self.assertNotIn("review", step)
        source = "\n".join(step["examples"])
        self.java.write_text(source, encoding="utf-8")
        business = self.review(name)["business"]
        if name == "pay-transfer":
          submit, query = business["sites"]
          self.assertEqual(submit["method"], "transferBills")
          self.assertEqual(query["method"], "getBillsByOutBillNo")
          self.assertIn("getBillsByOutBillNo", source.splitlines()[query["line"] - 1])
          self.assertTrue({"getTransferAmount", "getOpenid", "getState"} <= query["observed"].keys())
          self.assertNotIn("getBillsByOutBillNo", submit["observed"])
        else:
          self.assertEqual(len(business["sites"]), 1)
        site = business["sites"][0]
        self.assertIn(business["anchor"], source.splitlines()[site["line"] - 1])
        if name in ("cp-oauth", "mp-oauth", "website-login", "open-authorize"):
          self.assertEqual(site["oauthState"], "before")
          self.assertIn("approvals.consume(" if name == "open-authorize" else "states.consume(", source.splitlines()[site["oauthStateLine"] - 1])
          authorization = business["authorization"]
          entry = {"website-login": "buildQrConnectUrl", "open-authorize": "getPreAuthUrl"}
          self.assertEqual(authorization["method"], entry.get(name, "buildAuthorizationUrl"))
          start, = authorization["sites"]
          self.assertIn(authorization["method"], source.splitlines()[start["line"] - 1])
        else:
          self.assertNotIn("oauthState", site)
          self.assertNotIn("authorization", business)
        for check in business["checks"]:
          self.assertTrue(check["id"] and check["verify"] and check["regression"])
        if name in ("multi-tenant", "multi-account"):
          holder = "WxMaConfigHolder" if name == "multi-tenant" else "WxMpConfigStorageHolder"
          self.assertEqual(site["observed"]["cleanupInFinally"], site["observed"][holder + ".remove"])
          self.assertLess(site["observed"]["finally"], site["observed"][holder + ".remove"])
        if name == "pay-notify":
          self.assertIn("setSerial", site["observed"])
          self.assertNotIn("getTotal", site["observed"])
        if name == "cp-message":
          self.assertIn("toUser", site["observed"])

  def test_open_authorization_requires_entry_and_consumption_before_exchange(self):
    self.java.write_text("""import me.chanjar.weixin.open.api.WxOpenService;
class Entry {
  void callback(WxOpenService open, String state, String code) {
    open.getWxOpenComponentService().getQueryAuth(code);
    approvals.consume(component, session, state);
  }
}""")
    review = self.review("open-authorize")
    self.assertEqual(review["business"]["authorization"]["sites"], [])
    self.assertEqual(review["business"]["sites"][0]["oauthState"], "after")
    self.assertEqual(review["oauthStateWarnings"], 1)

  def test_messaging_rules_do_not_cross_products_or_collect_literals(self):
    self.java.write_text("""import me.chanjar.weixin.cp.api.WxCpService;
class Entry {
  void send(WxCpService cp) {
    // cp.getMessageService().send(null);
    String note = "cp.getGroupRobotService().sendText(secret); putIfAbsent()";
    cp.getGroupRobotService().sendText("private-webhook", "internal", null, null);
  }
  void unrelated() { putIfAbsent(); }
}""")
    self.assertFalse(self.review("cp-message")["business"]["sites"])
    review = self.review("cp-robot")
    site, = review["business"]["sites"]
    self.assertEqual(site["line"], 6)
    self.assertNotIn("conditionalWrite", site["observed"])
    self.assertNotIn("private-webhook", json.dumps(review))

  def test_message_id_use_is_statement_local_and_does_not_expose_expressions(self):
    self.java.write_text("""import me.chanjar.weixin.mp.api.WxMpTemplateMsgService;
class Entry {
  String publish(WxMpTemplateMsgService api) {
    api.sendTemplateMsg(build(secretValue, nested()));
    final String privateId = api
        .sendTemplateMsg(message);
    this.last = /* comment */ api.sendTemplateMsg(message);
    save(api.sendTemplateMsg(message));
    return api.sendTemplateMsg(message);
  }
}""")
    review = self.review("mp-template")
    self.assertEqual([s["messageIdUse"] for s in review["business"]["sites"]],
                     ["standalone", "assigned", "assigned", "unknown", "returned"])
    self.assertEqual(review["messageIdUseWarnings"], 1)
    for value in ("secretValue", "privateId"):
      self.assertNotIn(value, json.dumps(review))

  def test_message_id_use_does_not_guess_complex_or_incomplete_expressions(self):
    self.java.write_text("""import me.chanjar.weixin.mp.api.WxMpService;
class Entry {
  void publish(WxMpService wx) {
    String id = wx.getSubscribeMsgService().send(message).trim();
    wx.getSubscribeMsgService().send(message).isEmpty();
    if (wx.getSubscribeMsgService().send(message) == null) return;
    wx.getSubscribeMsgService().send(build(message);
  }
}""")
    review = self.review("mp-subscribe")
    self.assertEqual([s["messageIdUse"] for s in review["business"]["sites"]], ["unknown"] * 4)
    self.assertNotIn("messageIdUseWarnings", review)

  def test_message_id_review_identifies_a_dropped_return_value(self):
    def run(prefix, baseline=None):
      self.java.write_text("""import me.chanjar.weixin.mp.api.WxMpService;
class Entry {
  void publish(WxMpService wx) { %swx.getTemplateMsgService().sendTemplateMsg(message); }
}""" % prefix)
      return plan(ROOT, self.root, None, "mp-template", {}, review=True, with_snapshot=True, baseline=baseline)

    before = run("")
    self.assertEqual(before["snapshot"]["scenarios"]["mp-template"]["gaps"]["messageIdUse"], 1)
    self.assertIn("按字符串原样保存", handoff(before)["markdown"])
    self.assertTrue(any("messageIdUse" in item for item in before["steps"][0]["review"]["pending"]))
    fixed = run("String messageId = ", before["snapshot"])
    self.assertEqual([i["metric"] for i in fixed["incremental"]["improvements"]], ["messageIdUse"])
    self.assertNotIn("messageIdUseWarnings", fixed["steps"][0]["review"])
    after = run("", fixed["snapshot"])
    self.assertEqual([i["metric"] for i in after["incremental"]["regressions"]], ["messageIdUse"])

  def test_notification_claim_order_is_local_to_each_send(self):
    self.java.write_text("""import me.chanjar.weixin.mp.api.WxMpService;
class Entry {
  void publish(WxMpService wx) {
    wx.getSubscribeMsgService().send(first);
    notifications.claimIfPending(operator,
        appId, privateEventId);
    wx.getSubscribeMsgService().send(second);
    wx.getSubscribeMsgService().send(third);
    queue.reserve(event);
    wx.getSubscribeMsgService().send(fourth);
    wx.getSubscribeMsgService().send(fifth);
  }
  void unrelated(WxMpService wx) {
    // notifications.claimIfPending(operator, app, id);
    String value = "queue.reserve(secret)";
    cache.putIfAbsent(key, value);
    queue.reserve(null);
    stock.reserve(product);
    wx.getSubscribeMsgService().send(last);
  }
}""")
    result = self.review("mp-subscribe")
    sites = result["business"]["sites"]
    self.assertEqual([(s["notificationClaim"], s.get("notificationClaimLine")) for s in sites],
                     [("after", 5), ("before", 5), ("after", 9), ("before", 9), ("unknown", None)])
    self.assertEqual(result["notificationClaimWarnings"], 3)
    self.assertTrue(result["business"]["truncated"])
    self.assertNotIn("privateEventId", json.dumps(result))
    self.java.write_text(self.java.read_text().replace(
        "getSubscribeMsgService().send(", "getTemplateMsgService().sendTemplateMsg(", 5))
    site, = self.review("mp-subscribe")["business"]["sites"]
    self.assertEqual(site["notificationClaim"], "unknown")

  def test_notification_claim_tracks_fixes_and_regressions(self):
    def run(body, baseline=None):
      self.java.write_text("""import me.chanjar.weixin.mp.api.WxMpService;
class Entry {
  void send(WxMpService wx) { %s }
}""" % body)
      return plan(ROOT, self.root, None, "mp-template", {}, review=True, with_snapshot=True, baseline=baseline)

    send = "wx.getTemplateMsgService().sendTemplateMsg(message);"
    claim = "Event event = outbox.claim(operator, appId, eventId);"
    before = run(send)
    self.assertEqual(before["snapshot"]["scenarios"]["mp-template"]["gaps"]["notificationClaim"], 1)
    self.assertIn("原子领取事件", handoff(before)["markdown"])
    self.assertTrue(any("notificationClaim" in hint for hint in before["steps"][0]["review"]["pending"]))
    fixed = run(claim + send, before["snapshot"])
    self.assertEqual([i["metric"] for i in fixed["incremental"]["improvements"]], ["notificationClaim"])
    self.assertNotIn("notificationClaimWarnings", fixed["steps"][0]["review"])
    after = run(send + claim, fixed["snapshot"])
    self.assertEqual([i["metric"] for i in after["incremental"]["regressions"]], ["notificationClaim"])
    self.assertEqual(after["steps"][0]["review"]["business"]["sites"][0]["notificationClaim"], "after")

  def test_notification_templates_reserve_before_delivery(self):
    for scenario in ("mp-template", "mp-subscribe", "miniapp-subscribe"):
      with self.subTest(scenario=scenario):
        service, = (ROOT / "docs/ai/templates" / scenario).glob("*Service.java")
        self.java.write_bytes(service.read_bytes())
        review = self.review(scenario)
        site, = review["business"]["sites"]
        self.assertEqual(site["notificationClaim"], "before")
        self.assertLess(site["notificationClaimLine"], site["line"])
        self.assertNotIn("notificationClaimWarnings", review)
        if scenario == "miniapp-subscribe":
          self.assertNotIn("messageIdUse", site)
        else:
          self.assertEqual(site["messageIdUse"], "assigned")
        self.assertNotIn("messageIdUseWarnings", review)

  def test_direct_pay_subservice_without_wx_prefix(self):
    for scenario, service, method, args in (
        ("pay-profit-sharing-query", "ProfitSharingService", "profitSharingQueryV3", "sharingNo, transactionId"),
        ("pay-transfer", "TransferService", "transferBills", "request")):
      with self.subTest(service=service):
        header = f"import com.github.binarywang.wxpay.service.{service};\n"
        self.java.write_text(header + f"""class Entry {{
  void invoke({service} sdk) {{
    sdk.{method}({args});
  }}
}}""")
        tests = self.root / "src/test/java"
        tests.mkdir(parents=True, exist_ok=True)
        (tests / "EntryTest.java").write_text(header + f"""class EntryTest {{
  @Test void check({service} sdk) {{
    verify(sdk).{method}({args});
  }}
}}""")
        step, = plan(ROOT, self.root, None, scenario, {}, review=True)["steps"]
        hit, = step["reuseEvidence"]
        self.assertEqual((hit["kind"], hit["method"], hit["line"]), ("call", method, 4))
        self.assertEqual([site["line"] for site in step["review"]["business"]["sites"]], [4])
        candidate, = step["review"]["testCandidates"]
        self.assertEqual(candidate["methods"][0]["calls"][0]["kind"], "verify")
        self.java.write_text(self.java.read_text().replace("com.github.binarywang.wxpay.service", "example"))
        self.assertFalse(self.review(scenario)["business"]["sites"])

  def test_typed_message_subservices_stay_separate(self):
    self.java.write_text("""import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpSubscribeMsgService;
import me.chanjar.weixin.cp.api.WxCpMessageService;
class Entry {
  void deliver(WxMpService mp, WxCpMessageService cp) {
    WxMpSubscribeMsgService subs = mp.getSubscribeMsgService();
    subs.send(message);
    cp.send(message);
    subs.sendOnce(other);
    publisher.send(unrelated);
  }
}""")
    tests = self.root / "src/test/java"
    tests.mkdir(parents=True)
    (tests / "EntryTest.java").write_text("""import me.chanjar.weixin.mp.api.WxMpSubscribeMsgService;
import me.chanjar.weixin.cp.api.WxCpMessageService;
class EntryTest {
  @Test void send(WxMpSubscribeMsgService mp, WxCpMessageService cp) {
    verify(mp).send(captor.capture());
    verify(cp, never()).send(any());
  }
}""")
    for scenario, line, service in (("mp-subscribe", 7, "WxMpSubscribeMsgService"), ("cp-message", 8, "WxCpMessageService")):
      step, = plan(ROOT, self.root, None, scenario, {}, review=True)["steps"]
      hit, = step["reuseEvidence"]
      self.assertEqual((hit["kind"], hit["method"], hit["line"]), ("call", "send", line))
      self.assertTrue(hit["type"].endswith("." + service))
      site, = step["review"]["business"]["sites"]
      self.assertEqual(site["line"], line)
      tests = step["review"]["testCandidates"]
      self.assertEqual([item["line"] for item in tests], [5] if scenario == "mp-subscribe" else [])
    for scenario in ("miniapp-subscribe", "mp-template"):
      self.assertFalse(self.review(scenario)["business"]["sites"])

  def test_cp_message_recipient_in_the_template(self):
    source = ROOT / "docs/ai/templates/cp-message/CpMessageService.java"
    self.java.write_bytes(source.read_bytes())
    site, = self.review("cp-message")["business"]["sites"]
    self.assertIn("toUser", site["observed"])
    self.assertIn("getAgentId", site["observed"])

  def test_typed_user_service_matches_only_the_requested_operation(self):
    self.java.write_text("""import cn.binarywang.wx.miniapp.api.WxMaUserService;
class Entry {
  void login(WxMaUserService users) { users.getSessionInfo(code); }
}""")
    self.assertEqual(len(self.review("miniapp-login")["business"]["sites"]), 1)
    self.assertFalse(self.review("miniapp-phone")["business"]["sites"])
    self.java.write_text(self.java.read_text().replace("cn.binarywang.wx.miniapp.api", "example"))
    self.assertFalse(self.review("miniapp-login")["business"]["sites"])

  def test_website_and_mp_share_exchange_but_need_their_own_authorization_entry(self):
    def review(name, baseline=None):
      return plan(ROOT, self.root, None, name, {}, review=True, with_snapshot=True, baseline=baseline)

    self.java.write_text(plan(ROOT, None, None, "mp-oauth", {})["steps"][0]["examples"][0])
    start = self.root / "Start.java"
    start.write_text("""import me.chanjar.weixin.mp.api.WxMpService;
class Start {
  void start(WxMpService website) {
    // website.buildQrConnectUrl(callback, scope, state);
    other.buildQrConnectUrl(callback, scope, state);
    String note = "website.buildQrConnectUrl(private, scope, state)";
  }
}""")
    tests = self.root / "src/test/java"
    tests.mkdir(parents=True)
    (tests / "StartTest.java").write_text(start.read_text().replace("other.", "website."))
    before = review("website-login")
    gaps = before["snapshot"]["scenarios"]["website-login"]["gaps"]
    self.assertEqual((gaps["noSdkSite"], gaps["oauthState"], gaps["missingAuthorizationUrl"]), (0, 0, 1))
    self.assertIn("buildQrConnectUrl", handoff(before)["markdown"])
    self.assertFalse(before["steps"][0]["review"]["business"]["authorization"]["sites"])
    start.write_text(start.read_text().replace("other.", "website."))
    fixed = review("website-login", before["snapshot"])
    self.assertEqual([row["metric"] for row in fixed["incremental"]["improvements"]], ["missingAuthorizationUrl"])
    self.assertEqual(fixed["steps"][0]["review"]["business"]["authorization"]["sites"],
                     [{"file": "Start.java", "line": 5}])
    self.java.write_text(plan(ROOT, None, None, "website-login", {})["steps"][0]["examples"][0])
    self.assertEqual(review("mp-oauth")["snapshot"]["scenarios"]["mp-oauth"]["gaps"]["missingAuthorizationUrl"], 1)
    start.unlink()
    self.java.write_text("class Entry {}")
    removed = review("website-login", fixed["snapshot"])
    self.assertIn("missingAuthorizationUrl", [row["metric"] for row in removed["incremental"]["regressions"]])

  def test_authorization_locations_are_typed_and_bounded_separately(self):
    self.java.write_text("""import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.mp.api.WxMpService;
class Entry {
  void start(WxCpService cp, WxMpService mp) {
    cp.getOauth2Service().buildAuthorizationUrl(callback, state);
""" + "    mp.getOAuth2Service().buildAuthorizationUrl(callback, scope, state);\n" * 6 + "  }\n}\n")
    cp = self.review("cp-oauth")["business"]["authorization"]
    self.assertEqual(cp["sites"], [{"file": "Entry.java", "line": 5}])
    self.assertFalse(cp["truncated"])
    result = plan(ROOT, self.root, None, "mp-oauth", {}, review=True, with_snapshot=True)
    business = result["steps"][0]["review"]["business"]
    self.assertEqual([entry["line"] for entry in business["authorization"]["sites"]], [6, 7, 8, 9, 10])
    self.assertTrue(business["authorization"]["truncated"])
    self.assertFalse(business["sites"])
    gaps = result["snapshot"]["scenarios"]["mp-oauth"]["gaps"]
    self.assertEqual((gaps["noSdkSite"], gaps["truncated"], gaps["missingAuthorizationUrl"]), (1, 1, 0))

  def test_state_consumption_is_relative_to_each_exchange(self):
    self.java.write_text("""import me.chanjar.weixin.cp.api.WxCpService;
class Entry {
  void callback(WxCpService wx, String state) {
    wx.getOauth2Service().getUserInfo(first);
    if (!sessions.consumeState(
        corpId, agentId, browser, state)) return;
    wx.getOauth2Service().getUserInfo(second);
  }
  void other(WxCpService wx, String state) {
    // states.consume(state)
    String ignored = "sessions.consumeState(privateValue, state)";
    if (blank(state) || !verifyState(state)) return;
    sessions.consumeState(unrelated);
    wx.getOauth2Service().getUserInfo(third);
  }
  void nested(WxCpService wx, String state) {
    sessions.consumeState(state, wx.getOauth2Service().getUserInfo(last));
  }
}""")
    review = self.review("cp-oauth")
    sites = review["business"]["sites"]
    self.assertEqual([(s["oauthState"], s.get("oauthStateLine")) for s in sites],
                     [("after", 5), ("before", 5), ("unknown", None), ("unknown", None)])
    self.assertEqual(review["oauthStateWarnings"], 3)
    self.assertNotIn("privateValue", json.dumps(review))

  def test_standalone_state_consumption_does_not_prove_a_successful_check(self):
    for scenario, call in (("website-login", "states.consume(appId, browser, state)"),
                           ("mp-oauth", "this.sessions.consumeState(appId, browser, state)"),
                           ("cp-oauth", "consumeState(corpId, agentId, browser, state)")):
      with self.subTest(scenario=scenario):
        if scenario == "cp-oauth":
          sdk = "me.chanjar.weixin.cp.api.WxCpService"
          exchange = "wx.getOauth2Service().getUserInfo(code)"
        else:
          sdk = "me.chanjar.weixin.mp.api.WxMpService"
          exchange = "wx.getOAuth2Service().getAccessToken(code)"

        def run(code, baseline=None):
          self.java.write_text(f"""import {sdk};
class Entry {{
  Object callback({sdk.split('.')[-1]} wx, String state, String code) throws Exception {{
    {code}
    return {exchange};
  }}
}}""")
          return plan(ROOT, self.root, None, scenario, {}, review=True, with_snapshot=True, baseline=baseline)

        source = f"if (!{call}) return null;"
        checked = run(source)
        unsafe = call + ";"
        result = run(unsafe, checked["snapshot"])
        review = result["steps"][0]["review"]
        site, = review["business"]["sites"]
        self.assertEqual(site["oauthState"], "before")
        self.assertTrue(site.get("oauthStateStandalone"))
        self.assertEqual(review["oauthStateWarnings"], 1)
        self.assertIn("布尔", handoff(result)["markdown"])
        self.assertEqual([r["metric"] for r in result["incremental"]["regressions"]], ["oauthState"])
        fixed = run(source, result["snapshot"])
        self.assertEqual([r["metric"] for r in fixed["incremental"]["improvements"]], ["oauthState"])
        assigned = run(f"boolean ok = {call}; if (!ok) return null;")
        self.assertNotIn("oauthStateWarnings", assigned["steps"][0]["review"])

  def test_state_consumption_review_tracks_fixes_and_regressions(self):
    def run(body, baseline=None):
      self.java.write_text("""import me.chanjar.weixin.mp.api.WxMpService;
class Entry {
  void callback(WxMpService wx, String state) { %s }
}""" % body)
      return plan(ROOT, self.root, None, "mp-oauth", {}, review=True, with_snapshot=True, baseline=baseline)

    exchange = "wx.getOAuth2Service().getAccessToken(code);"
    consume = "if (!states.consume(appId, browser, state)) return;"
    before = run("if (blank(state)) return;" + exchange)
    self.assertEqual(before["snapshot"]["scenarios"]["mp-oauth"]["gaps"]["oauthState"], 1)
    self.assertIn("一次性消费", handoff(before)["markdown"])
    self.assertTrue(any("oauthState" in hint for hint in before["steps"][0]["review"]["pending"]))
    fixed = run(consume + exchange, before["snapshot"])
    self.assertEqual([item["metric"] for item in fixed["incremental"]["improvements"]], ["oauthState"])
    self.assertNotIn("oauthStateWarnings", fixed["steps"][0]["review"])
    after = run(exchange + consume, fixed["snapshot"])
    self.assertEqual([item["metric"] for item in after["incremental"]["regressions"]], ["oauthState"])
    self.assertEqual(after["steps"][0]["review"]["business"]["sites"][0]["oauthState"], "after")

  def test_phone_openid_argument_is_local_to_each_sdk_call(self):
    self.java.write_text("""import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
class Entry {
  void bind(WxMaService wx, WxMaUserService users) {
    String openId = account.lookup(user, app);
    wx.getUserService().getPhoneNumber(select(first, second) /* , openId */);
    users.getPhoneNumber(code, null);
    users.getPhoneNumber(
        select(first, second), account.lookup(user, app));
    users.getPhoneNumber("hidden,argument");
    users.getPhoneNumber(code, "private-value");
    other.getPhoneNumber(code);
  }
}""")
    review = self.review("miniapp-phone")
    sites = review["business"]["sites"]
    self.assertEqual([site["phoneOpenId"] for site in sites], ["omitted", "null", "argument", "omitted", "unknown"])
    self.assertTrue(all(site["observed"]["openId"] == 5 for site in sites))
    self.assertFalse(review["business"]["truncated"])
    self.assertNotIn("private-value", json.dumps(review))
    self.assertNotIn("hidden,argument", json.dumps(review))

  def test_phone_openid_review_tracks_fixes_and_regressions(self):
    def run(arguments, baseline=None):
      self.java.write_text("""import cn.binarywang.wx.miniapp.api.WxMaService;
class Entry {
  void bind(WxMaService wx) { wx.getUserService().getPhoneNumber(%s); }
}""" % arguments)
      return plan(ROOT, self.root, None, "miniapp-phone", {}, review=True, with_snapshot=True, baseline=baseline)

    before = run("code")
    self.assertEqual(before["snapshot"]["scenarios"]["miniapp-phone"]["gaps"]["phoneOpenId"], 1)
    self.assertIn("getPhoneNumber", handoff(before)["markdown"])
    self.assertTrue(any("getPhoneNumber" in hint for hint in before["steps"][0]["review"]["pending"]))
    fixed = run("code, openId", before["snapshot"])
    self.assertEqual([item["metric"] for item in fixed["incremental"]["improvements"]], ["phoneOpenId"])
    self.assertNotIn("getPhoneNumber", handoff(fixed)["markdown"])
    for arguments in ("code, null", 'code, ""', "code, " + "x" * 2050):
      with self.subTest(arguments=arguments[:20]):
        report = run(arguments, fixed["snapshot"])
        self.assertEqual([item["metric"] for item in report["incremental"]["regressions"]], ["phoneOpenId"])

  def test_reuse_binds_same_named_parameters_to_their_methods(self):
    self.java.write_text("""import me.chanjar.weixin.mp.api.WxMpSubscribeMsgService;
import me.chanjar.weixin.cp.api.WxCpMessageService;
class Entry {
  void unrelated(Other sender) { sender.send(message); }
  void subscribe(WxMpSubscribeMsgService sender) {
    sender.send(alert);
  }
  void deliver() {
    WxCpMessageService sender = getSender();
    sender.send(info);
  }
}""")
    for scenario, expected in (("mp-subscribe", 6), ("cp-message", 10)):
      with self.subTest(scenario=scenario):
        step, = plan(ROOT, self.root, None, scenario, {}, review=True)["steps"]
        reuse, = step["reuseEvidence"]
        site, = step["review"]["business"]["sites"]
        self.assertEqual((reuse["kind"], reuse["line"], site["line"]), ("call", expected, expected))
    self.java.write_text(self.java.read_text().replace("sender.send(info);", ""))
    step, = plan(ROOT, self.root, None, "cp-message", {})["steps"]
    self.assertEqual(step["reuseEvidence"][0]["kind"], "declaration")

  def test_message_field_is_not_used_for_a_shadowing_parameter(self):
    self.java.write_text("""import me.chanjar.weixin.mp.api.WxMpSubscribeMsgService;
import me.chanjar.weixin.cp.api.WxCpMessageService;
class Entry {
  private WxMpSubscribeMsgService sender;
  void deliver(WxCpMessageService sender) {
    sender.send(info);
    this.sender.send(alert);
  }
  void other(CustomService sender) { sender.send(other); }
}""")
    for scenario, expected in (("mp-subscribe", 7), ("cp-message", 6)):
      with self.subTest(scenario=scenario):
        step, = plan(ROOT, self.root, None, scenario, {}, review=True)["steps"]
        self.assertEqual([hit["line"] for hit in step["reuseEvidence"]], [expected])
        self.assertEqual([site["line"] for site in step["review"]["business"]["sites"]], [expected])

  def test_store_order_and_after_sale_match_the_whole_chain(self):
    self.java.write_text("""import com.binarywang.wxjava.store.api.WxStoreService;
class Entry {
  void query(WxStoreService store, String afterSaleId) {
    store.getOrderService().get(afterSaleId);
    store.getAfterSaleService().get(afterSaleId);
  }
}""")
    self.assertFalse(self.review("store-order")["business"]["sites"])
    site, = self.review("store-after-sale")["business"]["sites"]
    self.assertEqual(site["line"], 5)
    # Observations use the first occurrence in the method, independently of the matched SDK call.
    self.assertEqual(site["observed"]["afterSaleId"], 4)

  def test_injection_summary_requires_explicit_comparison_and_keeps_questions(self):
    with self.assertRaisesRegex(ValueError, "compare_qualifiers"):
      plan(ROOT, self.root, None, "payment", {}, review=True, injection_summary=True)
    options = dict(review=True, compare_qualifiers=True, injection_summary=True)
    self.assertEqual(plan(ROOT, self.root, None, "payment", {}, **options)["id"], "merchant")
    (self.root / "build.gradle").touch()
    self.assertEqual(plan(ROOT, self.root, None, "pay-refund", {}, **options)["id"], "build")

  def test_injection_detail_requires_a_summary_reference_and_explicit_comparison(self):
    args = (ROOT, self.root, None, "payment", {})
    opts = dict(review=True, compare_qualifiers=True)
    ref = "a" * 24
    with self.assertRaisesRegex(ValueError, "compare_qualifiers"):
      plan(*args, review=True, injection_detail=ref)
    with self.assertRaisesRegex(ValueError, "review"):
      plan(*args, compare_qualifiers=True, injection_detail=ref)
    with self.assertRaisesRegex(ValueError, "同时"):
      plan(*args, **opts, injection_summary=True, injection_detail=ref)
    for invalid in ("", "/steps/0/review/business/sites/0/injection", "../pom.xml", 1):
      with self.assertRaisesRegex(ValueError, "detailRef"):
        plan(*args, **opts, injection_detail=invalid)
    self.assertEqual(plan(*args, **opts, injection_detail=ref)["id"], "merchant")
    with self.assertRaisesRegex(ValueError, "重新获取注入摘要"):
      plan(ROOT, self.root, None, "cp-robot", {}, **opts, injection_detail=ref)

  def test_empty_injection_summary_distinguishes_coverage_and_truncation(self):
    def summary(topic):
      result = plan(ROOT, self.root, None, topic, {}, review=True, compare_qualifiers=True, injection_summary=True)
      self.assertEqual(result["status"], "review")
      self.assertEqual(result["injectionChecks"], [])
      return result

    self.assertEqual(summary("cp-robot")["coverage"][0]["status"], "noSites")
    older = {"scenario": "custom", "review": {}, "preflight": {"status": "unchecked"}}
    self.assertEqual(summarize_injections([older], "custom", "pom.xml", None)["coverage"][0]["status"], "unsupported")
    self.java.write_text(PAY_IMPORT + "class Entry { void run(WxPayService pay) {"
                         + "pay.refundV3(null);" * 6 + "}}")
    (self.root / "Broken.java").write_bytes(b"\xff")
    result = summary("pay-refund")
    self.assertEqual(result["unreadableFiles"], 1)
    self.assertEqual(result["coverage"][0]["status"], "noChecks")
    self.assertTrue(result["coverage"][0]["truncated"])
    (self.root / "pom.xml").unlink()
    with self.assertRaisesRegex(ValueError, "构建文件"):
      summary("pay-refund")

  def test_injected_sdk_fields_and_shadowing(self):
    self.java.write_text(PAY_IMPORT + '''import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
class Entry {
  @Autowired
  @Qualifier("hidden-account")
  private WxPayService pay;
  @jakarta.annotation.Resource(name = "hidden-account")
  WxPayService second;
  void run(WxPayService pay) {
    pay.refundV3(request);
    this.pay.refundV3(request);
    second.refundV3(request);
  }
}''')
    review = self.review("pay-refund")
    local, field, resource = review["business"]["sites"]
    self.assertNotIn("injection", local)
    self.assertEqual(field["injection"], {"kind": "field", "line": 7, "annotations": {"Autowired": 5, "Qualifier": 6}})
    self.assertEqual(resource["injection"], {"kind": "field", "line": 9, "annotations": {"Resource": 8}})
    self.assertNotIn("hidden-account", json.dumps(review))
    self.assertTrue(any("注入" in msg for msg in review["pending"]))

  def test_component_constructor_matches_only_the_assigned_parameter(self):
    self.java.write_text(PAY_IMPORT + '''import org.springframework.beans.factory.annotation.Qualifier;
@org.springframework.stereotype.Service
class Entry {
  private final WxPayService pay;
  Entry(@Qualifier("hidden-other") WxPayService other,
        @Qualifier(value = "hidden-account") WxPayService selected) {
    this.pay = selected;
  }
  void run() { pay.refundV3(request); }
}''')
    site = self.review("pay-refund")["business"]["sites"][0]
    self.assertEqual(site["injection"], {
      "kind": "constructor", "line": 6, "parameterLine": 7, "assignmentLine": 8,
      "parameterAnnotations": {"Qualifier": 7},
    })
    self.assertNotIn("hidden-", json.dumps(site))
    self.java.write_text(self.java.read_text().replace("this.pay = selected;", "this.pay = wrap(selected);"))
    self.assertNotIn("injection", self.review("pay-refund")["business"]["sites"][0])

  def test_lombok_required_fields_and_qualifier_locations(self):
    self.java.write_text(PAY_IMPORT + '''import lombok.RequiredArgsConstructor;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
@org.springframework.stereotype.Service
@RequiredArgsConstructor
public final class Entry {
  private WxPayService mutable;
  @Qualifier(value = "hidden-account")
  private final WxPayService pay;
  @NonNull private WxPayService backup;
  private static final WxPayService global = null;
  private final WxPayService fixed = null;
  void run() {
    pay.refundV3(request);
    backup.refundV3(request);
    mutable.refundV3(request);
    global.refundV3(request);
    fixed.refundV3(request);
  }
}''')
    review = self.review("pay-refund")
    first, second, *ignored = review["business"]["sites"]
    self.assertEqual(first["injection"], {
      "kind": "lombokConstructor", "line": 10, "annotations": {"RequiredArgsConstructor": 6},
      "fieldAnnotations": {"Qualifier": 9}, "compiled": {"status": "notFound"},
    })
    self.assertEqual(second["injection"]["fieldAnnotations"], {"NonNull": 11})
    self.assertFalse(any("injection" in site for site in ignored))
    self.assertTrue(any("lombok.copyableAnnotations" in msg for msg in review["pending"]))
    self.assertNotIn("hidden-account", json.dumps(review))

  def test_lombok_all_args_and_shadowed_fields(self):
    self.java.write_text(PAY_IMPORT + '''@org.springframework.stereotype.Component
@lombok.AllArgsConstructor
class Entry {
  private WxPayService mutable = null;
  private final WxPayService fixed = null;
  private static WxPayService global;
  void run(WxPayService mutable) {
    mutable.refundV3(request);
    this.mutable.refundV3(request);
    fixed.refundV3(request);
    global.refundV3(request);
  }
  @jakarta.inject.Named("hidden-account") private WxPayService other;
  void next() { other.refundV3(request); }
}''')
    local, member, fixed, shared, other = self.review("pay-refund")["business"]["sites"]
    self.assertEqual(member["injection"], {
      "kind": "lombokConstructor", "line": 5, "annotations": {"AllArgsConstructor": 3},
    })
    self.assertEqual(other["injection"]["fieldAnnotations"], {"Named": 14})
    self.assertFalse(any("injection" in site for site in (local, fixed, shared)))

  def test_lombok_requires_an_unambiguous_spring_component(self):
    component = "@org.springframework.stereotype.Service "
    for header, members in (
        ("@lombok.RequiredArgsConstructor", ""),
        ("import other.RequiredArgsConstructor; " + component + "@RequiredArgsConstructor", ""),
        (component + "@lombok.RequiredArgsConstructor @lombok.NoArgsConstructor(force=true)", ""),
        (component + "@lombok.AllArgsConstructor @lombok.RequiredArgsConstructor", ""),
        (component + "@lombok.RequiredArgsConstructor", "Entry() { this.pay = null; }"),
        (component + "@lombok.NoArgsConstructor(force=true)", "Entry(WxPayService svc) { this.pay = svc; }"),
        (component + "/* @lombok.RequiredArgsConstructor */", ""),
    ):
      with self.subTest(header=header):
        self.java.write_text(PAY_IMPORT + header + " class Entry { private final WxPayService pay; " +
                             members + " void run() { pay.refundV3(request); } }")
        self.assertNotIn("injection", self.review("pay-refund")["business"]["sites"][0])

  def test_lombok_config_files_are_scoped_and_age_the_report(self):
    folder = self.root / "src/main/java/shop"
    folder.mkdir(parents=True)
    (folder / "Entry.java").write_text(PAY_IMPORT + """@org.springframework.stereotype.Service
@lombok.RequiredArgsConstructor class Entry {
  private final WxPayService pay;
  void run() { pay.refundV3(request); }
}""")
    config = self.root / "lombok.config"
    config.write_text("# hidden-config")
    (folder / "lombok.config").write_text("lombok.copyableAnnotations += org.springframework.beans.factory.annotation.Qualifier")
    (folder.parent / "lombok.config").symlink_to(config)
    (self.root / "sibling").mkdir()
    (self.root / "sibling/lombok.config").write_text("config.stopBubbling = true")
    tests = self.root / "src/test/java"
    tests.mkdir(parents=True)
    (tests / "PayTest.java").write_text(PAY_IMPORT + "class PayTest { @Test void run(WxPayService pay) { pay.refundV3(req); } }")
    xml = self.root / "target/surefire-reports/TEST-PayTest.xml"
    xml.parent.mkdir(parents=True)
    xml.write_text('<testsuite><testcase classname="PayTest"/></testsuite>')
    review = self.review("pay-refund")
    hint = review["business"]["sites"][0]["injection"]
    self.assertEqual(hint["configFiles"], ["src/main/java/shop/lombok.config", "lombok.config"])
    self.assertNotIn("hidden-config", json.dumps(review))
    self.assertEqual(review["testCandidates"][0]["execution"]["status"], "passed")
    later = xml.stat().st_mtime + 60
    os.utime(config, (later, later))
    self.assertEqual(self.review("pay-refund")["testCandidates"][0]["execution"]["status"], "stale")

  def test_lombok_config_limit_and_module_boundary(self):
    module = self.root / "app"
    folder = module / "src/main/java/example/shop"
    folder.mkdir(parents=True)
    (module / "pom.xml").write_text("<project/>")
    (self.root / "lombok.config").write_text("# outside the selected module")
    (folder / "Entry.java").write_text(PAY_IMPORT + """@org.springframework.stereotype.Service
@lombok.RequiredArgsConstructor class Entry {
  private final WxPayService pay;
  void run() { pay.refundV3(request); }
}""")

    def review():
      result = plan(ROOT, self.root, None, "pay-refund", {}, build="app/pom.xml", review=True)
      return result["steps"][0]["review"]["business"]

    self.assertNotIn("configFiles", review()["sites"][0]["injection"])
    for parent in (folder, *folder.parents):
      (parent / "lombok.config").touch()
      if parent == module:
        break
    business = review()
    configs = business["sites"][0]["injection"]["configFiles"]
    self.assertTrue(business["traces"]["truncated"])
    self.assertEqual(len(configs), 5)
    self.assertEqual(configs[0], "app/src/main/java/example/shop/lombok.config")
    self.assertEqual(configs[-1], "app/src/lombok.config")

  def test_method_assignment_and_direct_factory_parameter(self):
    self.java.write_text(PAY_IMPORT + '''import javax.inject.Inject;
import javax.inject.Named;
class Entry {
  private WxPayService pay;
  @Inject void configure(@Named("hidden-account") WxPayService selected) {
    this.pay = selected;
  }
  void run() { pay.refundV3(request); }
  @org.springframework.context.annotation.Bean
  Object result(WxPayService service) { return service.refundV3(request); }
}''')
    setter, factory = self.review("pay-refund")["business"]["sites"]
    self.assertEqual(setter["injection"], {
      "kind": "method", "line": 6, "annotations": {"Inject": 6},
      "parameterLine": 6, "parameterAnnotations": {"Named": 6}, "assignmentLine": 7,
    })
    self.assertEqual(factory["injection"], {
      "kind": "method", "line": 11, "annotations": {"Bean": 10}, "parameterLine": 11,
    })

  def test_no_guess_for_ambiguous_injection_or_custom_annotations(self):
    self.java.write_text(PAY_IMPORT + '''import other.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
@org.springframework.stereotype.Component
class Entry {
  @Autowired WxPayService custom;
  @Qualifier("hidden-account") WxPayService unmarked;
  WxPayService pay;
  Entry(WxPayService p) { this.pay = p; }
  Entry() {}
  void run() {
    // @org.springframework.beans.factory.annotation.Autowired
    custom.refundV3(request);
    unmarked.refundV3(request);
    pay.refundV3(request);
  }
}''')
    sites = self.review("pay-refund")["business"]["sites"]
    self.assertEqual(len(sites), 3)
    self.assertFalse(any("injection" in site for site in sites))

  def test_sdk_injection_lists_factories_without_selecting_one(self):
    self.java.write_text(PAY_IMPORT + '''class Entry {
  @javax.annotation.Resource(name = "hidden-account") WxPayService pay;
  void accept() { pay.refundV3(request); }
}''')
    config = self.root / "PaymentConfig.java"
    config.write_text(PAY_IMPORT + '''import org.springframework.context.annotation.Bean;
class PaymentConfig {
  @Bean("hidden-account") WxPayService first() { return provider.create(); }
  @Bean WxPayService second() { return provider.create(); }
  @Bean other.WxPayService wrong() { return null; }
}''')
    tests = self.root / "src/test/java"
    tests.mkdir(parents=True)
    (tests / "PayTest.java").write_text(PAY_IMPORT + "class PayTest { @Test void run(WxPayService pay) { pay.refundV3(req); } }")
    reports = self.root / "target/surefire-reports"
    reports.mkdir(parents=True)
    xml = reports / "TEST-PayTest.xml"
    xml.write_text('<testsuite><testcase classname="PayTest"/></testsuite>')
    review = self.review("pay-refund")
    site = review["business"]["sites"][0]
    self.assertEqual(site["factoryCount"], 2)
    self.assertEqual([row["line"] for row in site["factories"]], [4, 5])
    self.assertNotIn("hidden-account", json.dumps(review))
    self.assertEqual(review["testCandidates"][0]["execution"]["status"], "passed")
    later = xml.stat().st_mtime + 60
    os.utime(config, (later, later))
    self.assertEqual(self.review("pay-refund")["testCandidates"][0]["execution"]["status"], "stale")
    config.write_text(PAY_IMPORT + "import org.springframework.context.annotation.Bean; class PaymentConfig {\n" +
                      "".join(f"@Bean WxPayService make{i}() {{ return null; }}\n" for i in range(6)) + "}")
    business = self.review("pay-refund")["business"]
    self.assertEqual(business["sites"][0]["factoryCount"], 6)
    self.assertEqual(len(business["sites"][0]["factories"]), 5)
    self.assertTrue(business["traces"]["truncated"])

  def test_payment_scope(self):
    self.java.write_text(PAY_IMPORT + '''class Entry {
  void accept(@Header("private-value") String raw, WxPayService payments) throws Exception {
    WxPayNotifyV3Result notice = payments.parseOrderNotifyV3Result(raw, header).getResult();
    if (notice.getAmount().getTotal() != order.getTotal()) { return; }
    store.markPaidIfPending(notice.getTransactionId());
    // notice.getTradeState()
    String note = "notice.getCurrency()";
  }
  void unrelated() { order.getMchid(); }
  void other(OtherService payments) { payments.parseOrderNotifyV3Result(raw, header); }
}''')
    review = self.review("pay-notify")
    self.assertNotIn("private-value", json.dumps(review))
    business = review["business"]
    self.assertEqual(business["sites"], [{"file": "Entry.java", "line": 4,
                     "observed": {"getTotal": 5, "totalComparison": 5, "conditionalWrite": 6, "getTransactionId": 6}}])
    ids = {check["id"] for check in business["checks"]}
    self.assertTrue({"notify_order", "notify_amount", "notify_once"} <= ids)
    self.java.write_text(self.java.read_text().replace(
      "if (notice.getAmount().getTotal() != order.getTotal()) { return; }", "audit(notice.getAmount().getTotal());"))
    observed = self.review("pay-notify")["business"]["sites"][0]["observed"]
    self.assertIn("getTotal", observed)
    self.assertNotIn("totalComparison", observed)

  def test_native_tenant_login_review_tracks_the_selected_service(self):
    (self.root / "pom.xml").write_text("""<project><dependencies><dependency>
      <groupId>com.github.binarywang</groupId><artifactId>weixin-java-miniapp</artifactId>
      <version>4.8.7.B</version></dependency></dependencies></project>""")
    example = plan(ROOT, self.root, None, "multi-tenant", {})["steps"][0]["examples"][0]
    self.java.write_text(example)
    review = self.review("multi-tenant")
    business = review["business"]
    self.assertEqual(business["anchor"], "getSessionInfo")
    site, = business["sites"]
    self.assertIn("getSessionInfo", example.splitlines()[site["line"] - 1])
    signals = site["observed"]
    self.assertIn("services.get(tenant)", example.splitlines()[signals["serviceMapLookup"] - 1])
    self.assertIn("cleanupInFinally", signals)
    self.assertIn("identityPair", signals)
    self.assertNotIn("getWxMaService", business["checks"][0]["signals"])
    self.assertFalse(any("未定位专项调用" in note for note in review["pending"]))
    self.assertNotIn("serviceMapLookup", self.review("miniapp-login")["business"]["sites"][0]["observed"])
    tests = self.root / "src/test/java"
    tests.mkdir(parents=True)
    (tests / "TenantTest.java").write_text("""import cn.binarywang.wx.miniapp.api.WxMaUserService;
class TenantTest {
  @Test void login(WxMaUserService users) throws Exception { verify(users).getSessionInfo(anyString()); }
}""")
    test, = self.review("multi-tenant")["testCandidates"]
    self.assertEqual(test["method"], "getSessionInfo")

    for replacement in ("defaultService", "services.get(tenant); ma = defaultService",
                        "services.getOrDefault(tenant, defaultService)",
                        'services.get("private-tenant")', "other.get(tenant)"):
      with self.subTest(replacement=replacement):
        self.java.write_text(example.replace("services.get(tenant)", replacement)
                             .replace("try {", "try { WxMaService otherService = services.get(tenant);"))
        review = self.review("multi-tenant")
        site, = review["business"]["sites"]
        self.assertNotIn("serviceMapLookup", site["observed"])
        self.assertTrue(any("租户映射" in note for note in review["pending"]))
        self.assertNotIn("private-tenant", json.dumps(review))

  def test_tenant_review_reports_per_call_cleanup_and_mapping_regressions(self):
    (self.root / "pom.xml").write_text("""<project><dependencies><dependency>
      <groupId>com.github.binarywang</groupId><artifactId>weixin-java-miniapp</artifactId>
      <version>4.8.7.B</version></dependency></dependencies></project>""")
    source = plan(ROOT, self.root, None, "multi-tenant", {})["steps"][0]["examples"][0]

    def run(code, baseline=None):
      self.java.write_text(code)
      return plan(ROOT, self.root, None, "multi-tenant", {}, review=True, with_snapshot=True, baseline=baseline)

    unsafe = source.replace("services.get(tenant)", "defaultService").replace(
      "WxMaConfigHolder.remove();", "metrics.record();").replace(
      "try {", "try { metrics.start(); } finally { WxMaConfigHolder.remove(); } try {")
    before = run(unsafe)
    gaps = before["snapshot"]["scenarios"]["multi-tenant"]["gaps"]
    self.assertEqual((gaps["tenantLookup"], gaps["tenantCleanup"]), (1, 1))
    self.assertIn("未确认租户映射", handoff(before)["markdown"])
    self.assertIn("未确认对应的 finally", handoff(before)["markdown"])
    fixed = run(source.replace("} finally", "} catch (RuntimeException ex) { throw ex; } finally"),
                before["snapshot"])
    metrics = {"tenantLookup", "tenantCleanup"}
    self.assertEqual({item["metric"] for item in fixed["incremental"]["improvements"]}, metrics)
    self.assertNotIn("未确认对应的 finally", handoff(fixed)["markdown"])
    again = run(unsafe, fixed["snapshot"])
    self.assertEqual({item["metric"] for item in again["incremental"]["regressions"]}, metrics)
    del gaps["tenantCleanup"]
    with self.assertRaisesRegex(ValueError, "验收指标不同"):
      run(source, before["snapshot"])

  def test_only_enclosing_finally_counts_for_each_tenant_call(self):
    self.java.write_text("""import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
class App {
  void login(WxMaMultiServices tenants) {
    tenants.getWxMaService(first);
    try { tenants.getWxMaService(second); }
    finally { WxMaConfigHolder.remove(); }
    tenants.getWxMaService(third);
  }
}""")
    review = self.review("multi-tenant")
    self.assertEqual(review["tenantCleanupWarnings"], 2)
    self.assertEqual([s["observed"].get("cleanupInFinally") for s in review["business"]["sites"]], [None, 6, None])
    self.assertNotIn("tenantLookupWarnings", review)

  def test_solon_tenant_review_keeps_plugin_anchor(self):
    (self.root / "pom.xml").write_text("""<project><dependencies><dependency>
      <groupId>com.github.binarywang</groupId><artifactId>wx-java-miniapp-multi-solon-plugin</artifactId>
      <version>4.8.7.B</version></dependency></dependencies></project>""")
    example = plan(ROOT, self.root, None, "multi-tenant", {})["steps"][0]["examples"][0]
    self.java.write_text(example)
    business = self.review("multi-tenant")["business"]
    self.assertEqual(business["anchor"], "getWxMaService")
    site, = business["sites"]
    self.assertIn("cleanupInFinally", site["observed"])

  def test_identity_pair_and_cleanup(self):
    self.java.write_text("""import cn.binarywang.wx.miniapp.api.WxMaService;
class App {
  void login(WxMaService ma) {
    String openid = ma.getUserService().getSessionInfo(code).getOpenid();
    userStore.bind(appId, openid);
  }
}""")
    observed = self.review("miniapp-login")["business"]["sites"][0]["observed"]
    self.assertEqual(observed["identityPair"], 5)
    self.java.write_text("""import me.chanjar.weixin.mp.api.WxMpService;
class App {
  void run(WxMpService mp) {
    try { mp.switchover(account); } finally { metrics.record(); }
    WxMpConfigStorageHolder.remove();
  }
}""")
    observed = self.review("multi-account")["business"]["sites"][0]["observed"]
    self.assertIn("WxMpConfigStorageHolder.remove", observed)
    self.assertNotIn("cleanupInFinally", observed)

  def test_mp_switch_result_and_cleanup_are_checked_per_call(self):
    source = plan(ROOT, self.root, None, "multi-account", {})["steps"][0]["examples"][0]

    def run(code, baseline=None):
      self.java.write_text(code)
      return plan(ROOT, self.root, None, "multi-account", {}, review=True, with_snapshot=True, baseline=baseline)

    clean = run(source)
    unsafe = source.replace("try {", 'mp.switchover("private-account"); try {')
    result = run(unsafe, clean["snapshot"])
    review = result["steps"][0]["review"]
    first, second = review["business"]["sites"]
    self.assertTrue(first["switchResultIgnored"])
    self.assertNotIn("cleanupInFinally", first["observed"])
    self.assertNotIn("switchResultIgnored", second)
    self.assertIn("cleanupInFinally", second["observed"])
    metrics = {"mpSwitchIgnored", "mpCleanup"}
    self.assertEqual({r["metric"] for r in result["incremental"]["regressions"]}, metrics)
    text = handoff(result)["markdown"]
    self.assertIn("忽略了", text)
    self.assertIn("WxMpConfigStorageHolder", text)
    self.assertNotIn("private-account", text + json.dumps(review))
    fixed = run(source, result["snapshot"])
    self.assertEqual({r["metric"] for r in fixed["incremental"]["improvements"]}, metrics)

  def test_mp_switch_assignment_and_wrong_cleanup_holder(self):
    self.java.write_text("""import me.chanjar.weixin.mp.api.WxMpService;
class Entry {
  boolean select(WxMpService mp) {
    try {
      boolean ok = mp.switchover(account);
      return ok && mp.switchover(other);
    } finally { WxMaConfigHolder.remove(); }
  }
}""")
    review = self.review("multi-account")
    self.assertNotIn("mpSwitchIgnoredWarnings", review)
    self.assertEqual(review["mpCleanupWarnings"], 2)

  def test_department_verification_is_bound_to_the_typed_sdk_call(self):
    tests = self.root / "src/test/java"
    tests.mkdir(parents=True)
    (tests / "EntryTest.java").write_text("""import me.chanjar.weixin.cp.api.WxCpService;
class EntryTest {
  @Test void sync(WxCpService wx) {
    when(wx.getDepartmentService().list(8L)).thenReturn(items);
    verify(other).list(8L); verify(wx.getDepartmentService()).list(8L);
    verify(wx.getDepartmentService(), never()).list(1L);
  }
}""")
    method = self.review("cp-directory")["testCandidates"][0]["methods"][0]
    self.assertEqual([a["checks"] for a in method["assertions"]], [[], ["directory_scope"], []])

  def test_static_trade_import_scopes_payment_calls_and_assertions(self):
    tests = self.root / "src/test/java"
    tests.mkdir(parents=True)
    sdk = "com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum"
    for imported in ("NATIVE", "*"):
      header = PAY_IMPORT + f"import static {sdk}.{imported};\n"
      self.java.write_text(header + """class Entry {
  void create(WxPayService pay) {
    pay.createOrderV3(
        NATIVE, request);
  }
}""")
      (tests / "EntryTest.java").write_text(header + """class EntryTest {
  @Test void checkout(WxPayService pay) {
    verify(pay).createOrderV3(eq(NATIVE), any());
  }
}""")
      for scenario in ("pay-jsapi", "pay-app", "pay-h5"):
        review = self.review(scenario)
        self.assertFalse(review["calls"] or review["business"]["sites"] or review["testCandidates"])
      review = self.review("pay-native")
      self.assertEqual(review["business"]["sites"][0]["observed"], {"TradeTypeEnum.NATIVE": 6})
      method = review["testCandidates"][0]["methods"][0]
      self.assertEqual(method["calls"], [{"kind": "verify", "line": 5}])
      self.assertIn("pay_channel", method["assertions"][0]["checks"])

  def test_unresolved_static_trade_arguments_remain_dynamic(self):
    sdk = "com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum"
    for prefix, parameter in ((f"// import static {sdk}.APP;", ""), ("import static other.TradeTypeEnum.APP;", ""),
                              (f"import static {sdk}.APP;", ", TradeTypeEnum APP")):
      self.java.write_text(PAY_IMPORT + prefix + "\nclass Entry { void create(WxPayService pay" + parameter
                           + ") { pay.createOrderV3(APP, request); } }")
      self.assertFalse(self.review("pay-app")["business"]["sites"][0]["observed"])
      self.assertTrue(self.review("pay-native")["business"]["sites"])

  def test_other_checkout_channels_are_hints_not_implementation_evidence(self):
    self.java.write_text(PAY_IMPORT + """class Entry {
  void create(WxPayService pay) {
    pay.createOrderV3(TradeTypeEnum.H5, request);
    pay.createOrderV3(TradeTypeEnum.PRIVATE_VALUE, request);
  }
}""")
    result = plan(ROOT, self.root, None, "pay-native", {}, review=True)
    review = result["steps"][0]["review"]
    self.assertFalse(review["calls"] or review["business"]["sites"])
    self.assertEqual(review["otherPaymentChannels"], {
        "expected": "NATIVE", "sites": [{"channel": "H5", "file": "Entry.java", "line": 4}], "truncated": False})
    self.assertNotIn("PRIVATE_VALUE", json.dumps(review))
    text = handoff(result)["markdown"]
    self.assertIn("H5", text)
    self.assertIn("NATIVE", text)
    self.assertNotIn("Entry.java", text)
    self.assertNotIn("otherPaymentChannels", self.review("pay-h5"))
    self.assertNotIn("otherPaymentChannels", self.review("pay-order-query"))
    self.java.write_text(PAY_IMPORT + "class Entry { void create(WxPayService pay) {\n"
                         + "pay.createOrderV3(TradeTypeEnum.H5, request);\n" * 8 + "} }")
    other = self.review("pay-app")["otherPaymentChannels"]
    self.assertTrue(other["truncated"])
    self.assertEqual(len(other["sites"]), 5)

  def test_read_only_pay_queries_report_writes_in_the_same_method(self):
    for scenario, query, write in (
        ("pay-order-query", "queryOrderV3(null, no)", "createOrderV3(TradeTypeEnum.JSAPI, request)"),
        ("pay-refund-query", "refundQueryV3(no)", "refundV3(request)"),
        ("pay-profit-sharing-query", "getProfitSharingService().profitSharingQueryV3(no, tx)",
         "getProfitSharingService().profitSharingV3(request)")):
      with self.subTest(scenario=scenario):
        def inspect(body, baseline=None):
          self.java.write_text(PAY_IMPORT + f"""class Entry {{
  void submit(WxPayService pay) {{ pay.refundV3(request); }}
  void read(WxPayService pay) {{
    pay.{query};
    // pay.refundV3(request);
    other.refundV3(request);
    {body}
    pay.{query};
  }}
}}""")
          return plan(ROOT, self.root, None, scenario, {}, review=True, with_snapshot=True, baseline=baseline)

        clean = inspect("")
        self.assertNotIn("queryWrites", clean["steps"][0]["review"])
        broken = inspect("pay." + write + ";", clean["snapshot"])
        hit = broken["steps"][0]["review"]["queryWrites"]
        method = write.rsplit(").", 1)[-1].split("(")[0]
        self.assertEqual(hit, {"count": 1, "truncated": False,
                               "sites": [{"method": method, "file": "Entry.java", "line": 8}]})
        self.assertIn(method, handoff(broken)["markdown"])
        self.assertEqual([r["metric"] for r in broken["incremental"]["regressions"]], ["queryWrites"])
        fixed = inspect("", broken["snapshot"])
        self.assertEqual([r["metric"] for r in fixed["incremental"]["improvements"]], ["queryWrites"])

  def test_read_only_query_write_names_match_sdk(self):
    for service, methods in PAY_WRITES.items():
      path = ROOT / "weixin-java-pay/src/main/java" / (service.replace(".", "/") + ".java")
      source = clean(path.read_text())
      for chain in methods:
        method = chain.split(".")[0]
        self.assertRegex(source, rf"\b{method}\s*\(", chain)

  def test_read_only_query_ignores_other_methods_and_test_code(self):
    project = self.root / "shop"
    scenarios = ["pay-order-query", "pay-refund", "pay-refund-query", "pay-profit-sharing-query"]
    export_template(compose(ROOT, scenarios, maven_sdk="4.8.7.B"), project)
    for scenario in scenarios:
      step, = plan(ROOT, project, None, scenario, {}, review=True)["steps"]
      self.assertTrue(step["review"]["business"]["sites"])
      self.assertNotIn("queryWrites", step["review"])
    tests = project / "src/test/java"
    (tests / "ExtraTest.java").write_text(PAY_IMPORT + """
class ExtraTest {
  @Test void exercise(WxPayService pay) {
    pay.refundQueryV3(no);
    pay.refundV3(request);
  }
}""")
    step, = plan(ROOT, project, None, "pay-refund-query", {}, review=True)["steps"]
    self.assertNotIn("queryWrites", step["review"])

  def test_read_only_query_writes_are_bounded_and_typed(self):
    self.java.write_text(PAY_IMPORT + """
import com.github.binarywang.wxpay.service.ProfitSharingService;
import com.github.binarywang.wxpay.service.TransferService;
class Entry {
  void read(WxPayService pay, ProfitSharingService sharing, TransferService transfer) {
    sharing.profitSharingReturnV3(privateValue);
    sharing.profitSharingUnfreeze(request);
    transfer.transferBills(request);
    pay.getTransferService().transferBills(request);
    pay.queryOrderV3(null, no);
    pay.closeOrderV3(no);
    pay.reverseOrderV3(no);
    pay.getProfitSharingService().profitSharingQueryV3(no, tx);
    pay.getConfig().refundV3(request);
  }
}""")
    hit = self.review("pay-order-query")["queryWrites"]
    self.assertEqual(hit["count"], 6)
    self.assertTrue(hit["truncated"])
    self.assertEqual([site["method"] for site in hit["sites"]], [
        "profitSharingReturnV3", "profitSharingUnfreeze", "transferBills", "transferBills", "closeOrderV3"])
    self.assertNotIn("privateValue", json.dumps(hit))
    self.assertNotIn("queryWrites", self.review("pay-refund"))
    self.assertNotIn("queryWrites", self.review("pay-refund-query"))

  def test_sharing_query_review_compares_each_request_with_its_response(self):
    project = self.root / "shop"
    scenario = "pay-profit-sharing-query"
    export_template(compose(ROOT, [scenario], maven_sdk="4.8.7.B"), project)
    path, = project.rglob("PaySharingQueryService.java")
    source = path.read_text()

    def inspect(baseline=None):
      return plan(ROOT, project, None, "微信支付查询分账结果", {}, review=True, with_snapshot=True, baseline=baseline)

    original = inspect()
    self.assertEqual(original["snapshot"]["scenarios"][scenario]["gaps"]["sharingQuery"], 0)
    for old, new, issue in (
        ("profitSharingQueryV3(local.sharingNo, local.transactionId)", "profitSharingQueryV3(local.transactionId, local.sharingNo)", "reversed"),
        ("profitSharingQueryV3(local.sharingNo, local.transactionId)", "profitSharingQueryV3(local.sharingNo, local.sharingNo)", "duplicate"),
        ("!local.transactionId.equals(result.getTransactionId())", "blank(result.getTransactionId())", "transactionId"),
        ("result.getOutOrderNo()", "result.getOrderId()", "outOrderNo")):
      with self.subTest(issue=issue):
        self.assertIn(old, source)
        path.write_text(source.replace(old, new))
        broken = inspect(original["snapshot"])
        review = broken["steps"][0]["review"]
        self.assertEqual(review["business"]["sites"][0]["sharingQueryIssues"], [issue])
        self.assertEqual(review["sharingQueryWarnings"], 1)
        self.assertEqual([x["metric"] for x in broken["incremental"]["regressions"]], ["sharingQuery"])
        self.assertIn("profitSharingQueryV3", handoff(broken)["markdown"])
        path.write_text(source)
        fixed = inspect(broken["snapshot"])
        self.assertEqual([x["metric"] for x in fixed["incremental"]["improvements"]], ["sharingQuery"])

  def test_sharing_query_review_limits_evidence_to_the_call(self):
    self.java.write_text(PAY_IMPORT + """
class Entry {
  void check(WxPayService pay) {
    Result first = pay.getProfitSharingService().profitSharingQueryV3(a, b);
    // b.equals(first.getTransactionId());
    b.equals(first.getTransactionId());
    if (!a.equals(first.getOutOrderNo())) throw new IllegalArgumentException();
    Result second = pay.getProfitSharingService().profitSharingQueryV3(a, b);
    if (!Objects.equals(second.getTransactionId(), b) || !second.getOutOrderNo().equals(a)) return;
    Result third = pay.getProfitSharingService().profitSharingQueryV3(a, b);
    third = second;
    if (!b.equals(third.getTransactionId()) || !a.equals(third.getOutOrderNo())) return;
    pay.getProfitSharingService().profitSharingQueryV3("private-number", privateTransaction);
    pay.getProfitSharingService().profitSharingQueryV3(request);
  }
}""")
    review = self.review("pay-profit-sharing-query")
    self.assertEqual([s.get("sharingQueryIssues", []) for s in review["business"]["sites"]],
                     [["transactionId"], [], ["outOrderNo", "transactionId"], ["unconfirmed"], ["unconfirmed"]])
    self.assertNotIn("privateTransaction", json.dumps(review))
    self.assertNotIn("private-number", json.dumps(review))

  def test_sharing_query_does_not_credit_reassigned_inputs(self):
    self.java.write_text(PAY_IMPORT + """
class Entry {
  void check(WxPayService pay) {
    Result row = pay.getProfitSharingService().profitSharingQueryV3(record.sharingNo, record.transactionId);
    if (!record.sharingNo.equals(row.getOutOrderNo())) return;
    record = other;
    if (!record.transactionId.equals(row.getTransactionId())) return;
  }
}""")
    site, = self.review("pay-profit-sharing-query")["business"]["sites"]
    self.assertEqual(site["sharingQueryIssues"], ["transactionId"])

  def test_request_callback_source_tracks_each_submission_and_hides_variables(self):
    self.java.write_text(PAY_IMPORT + """
class Entry {
  void submit(WxPayService pay) {
    refund.setNotifyUrl(pay.getConfig().getNotifyUrl());
    pay.refundV3(refund);
    String privateUrl = pay.getConfig().getRefundNotifyUrl();
    order.setNotifyUrl(privateUrl);
    pay.createOrderV3(TradeTypeEnum.NATIVE, order);
    privateUrl = other.getConfig().getRefundNotifyUrl();
    order.setNotifyUrl(privateUrl);
    pay.createOrderV3(TradeTypeEnum.NATIVE, order);
    refund.setNotifyUrl(pay.getConfig().getRefundNotifyUrl());
    pay.refundV3(refund);
    order.setNotifyUrl(pay.getConfig().getRefundNotifyUrl());
    order = new WxPayUnifiedOrderV3Request();
    pay.createOrderV3(TradeTypeEnum.NATIVE, order);
    // order.setNotifyUrl(pay.getConfig().getRefundNotifyUrl());
    order.setNotifyUrl("private-literal");
    pay.createOrderV3(TradeTypeEnum.NATIVE, order);
  }
}""")
    answers = dict(merchant="direct", channel="native", refund="yes", sharing="no")
    result = plan(ROOT, self.root, None, "payment", answers, review=True, with_snapshot=True)
    order, notification, refund = [step["review"] for step in result["steps"]]
    self.assertNotIn("callbackSourceWarnings", notification)
    self.assertEqual((order["callbackSourceWarnings"], refund["callbackSourceWarnings"]), (1, 1))
    sites = order["business"]["sites"]
    self.assertEqual([site["observed"].get("setNotifyUrl") for site in sites], [8, 11, None, 19])
    self.assertEqual(sites[0]["callbackSourceMismatch"], {"line": 8, "getterLine": 7, "getter": "getRefundNotifyUrl"})
    self.assertEqual(refund["business"]["sites"][0]["callbackSourceMismatch"],
                     {"line": 5, "getterLine": 5, "getter": "getNotifyUrl"})
    markdown = handoff(result)["markdown"]
    for getter in ("getNotifyUrl", "getRefundNotifyUrl"):
      self.assertIn("应使用 " + getter, markdown)
    for private in ("privateUrl", "private-literal"):
      self.assertNotIn(private, json.dumps(result) + markdown)

  def test_request_callback_source_follows_config_and_url_copies(self):
    self.java.write_text(PAY_IMPORT + """
class Entry {
  void submit(WxPayService pay, WxPayService other) {
    WxPayConfig privateConfig = pay.getConfig();
    WxPayConfig copy = privateConfig;
    String address = privateConfig
        .getNotifyUrl();
    String privateAlias = address;
    privateConfig = other.getConfig();
    address = privateConfig.getRefundNotifyUrl();
    refund.setNotifyUrl(privateAlias);
    pay.refundV3(refund);
    order.setNotifyUrl(copy.getRefundNotifyUrl());
    pay.createOrderV3(TradeTypeEnum.APP, order);
    order.setNotifyUrl(address);
    pay.createOrderV3(TradeTypeEnum.APP, order);
    privateAlias = custom();
    refund.setNotifyUrl(privateAlias);
    pay.refundV3(refund);
  }
}""")
    refund, changed = self.review("pay-refund")["business"]["sites"]
    self.assertEqual(refund["callbackSourceMismatch"],
                     {"configLine": 5, "getterLine": 8, "line": 12, "getter": "getNotifyUrl"})
    self.assertNotIn("callbackSourceMismatch", changed)
    order, other = self.review("pay-app")["business"]["sites"]
    self.assertEqual(order["callbackSourceMismatch"],
                     {"configLine": 5, "getterLine": 14, "line": 14, "getter": "getRefundNotifyUrl"})
    self.assertNotIn("callbackSourceMismatch", other)
    for private in ("privateAlias", "privateConfig"):
      self.assertNotIn(private, json.dumps([refund, order]))

  def test_request_callback_source_rejects_unrelated_or_replaced_configs(self):
    for source in ("other.getConfig()", "pay.getConfig(merchant)", "pay.getConfig(merchant, app)",
                   'pay.getConfig("private-merchant")', 'pay.getConfig(/* merchant */ "appId")',
                   "selectConfig()", "pay.getConfig(); cfg = other.getConfig()", "pay.getConfig(); cfg = null"):
      with self.subTest(source=source):
        self.java.write_text(PAY_IMPORT + """
class Entry {
  void submit(WxPayService pay, WxPayService other) {
    WxPayConfig cfg = SOURCE;
    request.setNotifyUrl(cfg.getNotifyUrl());
    pay.refundV3(request);
  }
}""".replace("SOURCE", source))
        site, = self.review("pay-refund")["business"]["sites"]
        self.assertNotIn("callbackSourceMismatch", site)

  def test_request_callback_source_regressions_in_generated_orders(self):
    project = self.root / "shop"
    export_template(compose(ROOT, ["pay-jsapi", "pay-native", "pay-app", "pay-h5"], maven_sdk="4.8.7.B"), project)
    for name in ("pay-jsapi", "pay-native", "pay-app", "pay-h5"):
      with self.subTest(name=name):
        def inspect(baseline=None):
          return plan(ROOT, project, None, name, {}, review=True, with_snapshot=True, baseline=baseline)

        initial = inspect()
        site, = initial["steps"][0]["review"]["business"]["sites"]
        path = project / site["file"]
        original = path.read_text()
        path.write_text(original.replace("pay.getConfig().getNotifyUrl()", "pay.getConfig().getRefundNotifyUrl()"))
        broken = inspect(initial["snapshot"])
        self.assertEqual([r["metric"] for r in broken["incremental"]["regressions"]], ["callbackSource"])
        path.write_text(original)
        fixed = inspect(broken["snapshot"])
        self.assertEqual([r["metric"] for r in fixed["incremental"]["improvements"]], ["callbackSource"])

  def test_profit_sharing_payment_review_tracks_checkout_request(self):
    project = self.root / "shop"
    export_template(compose(ROOT, ["pay-jsapi", "pay-native", "pay-app", "pay-h5"], maven_sdk="4.8.7.B"), project)

    def inspect(channel, baseline=None, sharing="yes"):
      answers = dict(merchant="direct", channel=channel, refund="no", sharing=sharing)
      return plan(ROOT, project, None, "payment", answers, review=True, with_snapshot=True, baseline=baseline)

    for channel, scenario in (("miniapp", "pay-jsapi"), ("app", "pay-app"), ("h5", "pay-h5"), ("native", "pay-native")):
      result = inspect(channel)
      step = next(s for s in result["steps"] if s["scenario"] == scenario)
      site, = step["review"]["business"]["sites"]
      self.assertEqual(site["profitSharing"]["status"], "literalTrue")
      self.assertLess(site["profitSharing"]["line"], site["line"])
      self.assertEqual(result["snapshot"]["scenarios"][scenario]["gaps"]["profitSharing"], 0)
    native = inspect("native")
    path = project / native["steps"][0]["review"]["business"]["sites"][0]["file"]
    original = path.read_text()
    broken = original.replace("request.setSettleInfo(settleInfo);", "other.setSettleInfo(settleInfo);")
    self.assertNotEqual(original, broken)
    path.write_text(broken)
    changed = inspect("native", native["snapshot"])
    self.assertEqual([row["metric"] for row in changed["incremental"]["regressions"]], ["profitSharing"])
    self.assertIn("捕获 createOrderV3 第二个参数", handoff(changed)["markdown"])
    plain = inspect("native", sharing="no")
    self.assertNotIn("profitSharing", plain["snapshot"]["scenarios"]["pay-native"]["gaps"])
    self.assertNotIn("profitSharing", plain["steps"][0]["review"]["business"]["sites"][0])
    path.write_text(original)
    fixed = inspect("native", changed["snapshot"])
    self.assertEqual([row["metric"] for row in fixed["incremental"]["improvements"]], ["profitSharing"])

  def test_profit_sharing_payment_review_separates_calls_and_masks_values(self):
    self.java.write_text(PAY_IMPORT + """
class Entry {
  void create(WxPayService pay) {
    // info.setProfitSharing(true);
    request.setSettleInfo(info);
    pay.createOrderV3(TradeTypeEnum.NATIVE, request);
    info.setProfitSharing(Boolean.TRUE);
    pay.createOrderV3(TradeTypeEnum.NATIVE, request);
    info.setProfitSharing(false);
    pay.createOrderV3(TradeTypeEnum.NATIVE, request);
    info.setProfitSharing(PRIVATE_VALUE);
    pay.createOrderV3(TradeTypeEnum.NATIVE, request);
    info.setProfitSharing(true);
    request = new WxPayUnifiedOrderV3Request();
    pay.createOrderV3(TradeTypeEnum.NATIVE, request);
  }
}""")
    answers = dict(merchant="direct", channel="native", refund="no", sharing="yes")
    result = plan(ROOT, self.root, None, "payment", answers, review=True)
    review = result["steps"][0]["review"]
    self.assertEqual([s["profitSharing"]["status"] for s in review["business"]["sites"]],
                     ["unconfirmed", "literalTrue", "disabled", "unconfirmed", "unconfirmed"])
    self.assertEqual(review["profitSharingWarnings"], 4)
    self.assertNotIn("PRIVATE_VALUE", json.dumps(review))
    self.assertIn("setProfitSharing", handoff(result)["markdown"])

  def test_profit_sharing_payment_review_does_not_reuse_stale_markers(self):
    for replacement in ("info = new SettleInfo();", "request.setSettleInfo(other);",
                        "request.setSettleInfo(null);", "info.setProfitSharing(enabled());"):
      with self.subTest(replacement=replacement):
        self.java.write_text(PAY_IMPORT + """
class Entry {
  void create(WxPayService pay) {
    info.setProfitSharing(true);
    request.setSettleInfo(info);
    """ + replacement + """
    pay.createOrderV3(TradeTypeEnum.NATIVE, request);
  }
}""")
        answers = dict(merchant="direct", channel="native", refund="no", sharing="yes")
        result = plan(ROOT, self.root, None, "payment", answers, review=True)
        site, = result["steps"][0]["review"]["business"]["sites"]
        self.assertEqual(site["profitSharing"]["status"], "unconfirmed")

  def test_dynamic_payment_channel_requires_runtime_evidence(self):
    def check(argument, baseline=None):
      self.java.write_text(PAY_IMPORT + """
class Entry {
  void create(WxPayService pay) {
    pay.createOrderV3(TradeTypeEnum.NATIVE, first);
    pay.createOrderV3(""" + argument + """, second);
  }
}""")
      return plan(ROOT, self.root, None, "pay-native", {}, review=True, with_snapshot=True, baseline=baseline)

    before = check("TradeTypeEnum.NATIVE")
    self.assertEqual(before["snapshot"]["scenarios"]["pay-native"]["gaps"]["paymentChannel"], 0)
    changed = check("privateSelection()", before["snapshot"])
    review = changed["steps"][0]["review"]
    self.assertEqual([site["paymentChannel"] for site in review["business"]["sites"]], ["NATIVE", "unknown"])
    self.assertEqual(review["paymentChannelWarnings"], 1)
    self.assertIn("paymentChannel", " ".join(review["pending"]))
    self.assertIn("下单渠道", handoff(changed)["markdown"])
    self.assertNotIn("privateSelection", json.dumps(changed))
    self.assertEqual([row["metric"] for row in changed["incremental"]["regressions"]], ["paymentChannel"])
    fixed = check("TradeTypeEnum.NATIVE", changed["snapshot"])
    self.assertEqual([row["metric"] for row in fixed["incremental"]["improvements"]], ["paymentChannel"])
    self.assertNotIn("paymentChannelWarnings", fixed["steps"][0]["review"])
    query = plan(ROOT, self.root, None, "pay-order-query", {}, review=True, with_snapshot=True)
    self.assertNotIn("paymentChannel", query["snapshot"]["scenarios"]["pay-order-query"]["gaps"])

  def test_app_launch_review_follows_the_returned_map_and_app_result(self):
    def check(mapping, baseline=None):
      self.java.write_text(PAY_IMPORT + """import static com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum.APP;
class Entry {
  Map<String,String> create(WxPayService pay) {
    AppResult result = pay.createOrderV3(APP, request);
    Map<String,String> fields = new HashMap<>();
    audit.put("partnerId", result.getPartnerId());
    fields.put("packageValue", other.getPackageValue());
    fields.put("internal-name", result.getPrepayId());
    fields.put(dynamic, result.getAppid());
    // fields.put("prepayId", result.getPrepayId());
    String ignored = "fields.put(\\"packageValue\\", result.getPackageValue());";
    """ + mapping + """
    return fields;
  }
}""")
      return plan(ROOT, self.root, None, "pay-app", {}, review=True, with_snapshot=True, baseline=baseline)

    correct = 'fields.put("partnerid", result.getPartnerId());'
    before = check(correct)
    self.assertNotIn("appLaunchWarnings", before["steps"][0]["review"])
    changed = check('fields.put("partnerId", result.getPartnerId());\n'
                    '    fields.put("timestamp", result.getNoncestr());', before["snapshot"])
    review = changed["steps"][0]["review"]
    self.assertEqual(review["appLaunchWarnings"], 2)
    self.assertEqual(review["business"]["sites"][0]["appLaunchIssues"], [
      {"field": "partnerid", "getter": "getPartnerId", "line": 13},
      {"field": "timestamp", "getter": "getTimestamp", "line": 14}])
    self.assertNotIn("internal-name", json.dumps(changed))
    self.assertIn("getTimestamp()", handoff(changed)["markdown"])
    self.assertEqual([r["metric"] for r in changed["incremental"]["regressions"]], ["appLaunch"])
    fixed = check(correct + '\n    fields.put("timestamp", result.getTimestamp());', changed["snapshot"])
    self.assertEqual([r["metric"] for r in fixed["incremental"]["improvements"]], ["appLaunch"])

  def test_jsapi_launch_review_distinguishes_app_keys_and_raw_prepay_id(self):
    source = (ROOT / "docs/ai/templates/pay-jsapi/PayJsapiService.java").read_text()

    def review(text, baseline=None):
      self.java.write_text(text)
      return plan(ROOT, self.root, None, "小程序支付下单、查单和通知", {}, review=True,
                  with_snapshot=True, baseline=baseline)

    before = review(source)
    wrong = source.replace('"appId"', '"appid"').replace('"timeStamp"', '"timestamp"')
    wrong = wrong.replace('"nonceStr"', '"noncestr"').replace('"signType"', '"signtype"')
    wrong = wrong.replace('"paySign"', '"sign"').replace('"package", result.getPackageValue()',
                                                         '"package", result.getPrepayId()')
    changed = review(wrong, before["snapshot"])
    step, query, notify = changed["steps"]
    report = step["review"]
    self.assertEqual(report["jsapiLaunchWarnings"], 6)
    self.assertNotIn("appLaunchWarnings", report)
    issues = report["business"]["sites"][0]["jsapiLaunchIssues"]
    self.assertEqual({row["field"]: row["getter"] for row in issues}, {
      "appId": "getAppId", "timeStamp": "getTimeStamp", "nonceStr": "getNonceStr",
      "package": "getPackageValue", "signType": "getSignType", "paySign": "getPaySign"})
    self.assertIn("getPackageValue()", handoff(changed)["markdown"])
    self.assertEqual([r["metric"] for r in changed["incremental"]["regressions"]], ["jsapiLaunch"])
    for other in (query, notify):
      self.assertNotIn("jsapiLaunch", changed["snapshot"]["scenarios"][other["scenario"]]["gaps"])
    fixed = review(source, changed["snapshot"])
    self.assertEqual([r["metric"] for r in fixed["incremental"]["improvements"]], ["jsapiLaunch"])
    for text in (wrong.replace("TradeTypeEnum.JSAPI", "channel"),
                 wrong.replace("return fields;", "return convert(fields);"),
                 wrong.replace("return fields;", "pay.createOrderV3(TradeTypeEnum.APP, request); return fields;")):
      self.assertNotIn("jsapiLaunchWarnings", review(text)["steps"][0]["review"])

  def test_launch_review_finds_omissions_only_in_fully_visible_maps(self):
    for scenario, stem, prefix, key, getter in (
        ("pay-jsapi", "PayJsapi", "jsapiLaunch", "paySign", "getPaySign"),
        ("pay-app", "PayApp", "appLaunch", "prepayid", "getPrepayId")):
      with self.subTest(scenario=scenario):
        source = (ROOT / "docs/ai/templates" / scenario / (stem + "Service.java")).read_text()
        write = f'fields.put("{key}", result.{getter}());'
        missing = source.replace(write, "")
        self.java.write_text(missing)
        report = self.review(scenario)
        self.assertEqual(report[prefix + "Warnings"], 1)
        issue, = report["business"]["sites"][0][prefix + "Issues"]
        self.assertEqual(issue, {"field": key, "getter": getter, "code": "missing",
                                 "line": missing.splitlines().index("    return fields;") + 1})
        for unknown in ('fields.put(dynamic, result.' + getter + '());', 'fill(fields, result);',
                        'fields.putAll(extra);', 'fields.put("private-name", result.' + getter + '());'):
          self.java.write_text(source.replace(write, unknown))
          self.assertNotIn(prefix + "Warnings", self.review(scenario))
        self.java.write_text(missing.replace("new LinkedHashMap<>()", "new HashMap<>(defaults)"))
        self.assertNotIn(prefix + "Warnings", self.review(scenario))

  def test_jsapi_launch_reports_extra_prepay_id_and_missing_signature_separately(self):
    source = (ROOT / "docs/ai/templates/pay-jsapi/PayJsapiService.java").read_text()

    def review(text, baseline=None):
      self.java.write_text(text)
      return plan(ROOT, self.root, None, "pay-jsapi", {}, review=True, with_snapshot=True, baseline=baseline)

    before = review(source)
    bad = source.replace('fields.put("paySign", result.getPaySign());',
                         'fields.put("prepayId", result.getPrepayId());')
    changed = review(bad, before["snapshot"])
    site, = changed["steps"][0]["review"]["business"]["sites"]
    self.assertEqual({i["field"]: i["code"] for i in site["jsapiLaunchIssues"]},
                     {"prepayId": "extra", "paySign": "missing"})
    self.assertEqual(changed["snapshot"]["scenarios"]["pay-jsapi"]["gaps"]["jsapiLaunch"], 2)
    text = handoff(changed)["markdown"]
    self.assertIn("多余", text)
    self.assertIn("getPaySign()", text)
    self.assertNotIn("getPrepayId()", text)
    fixed = review(source, changed["snapshot"])
    self.assertEqual([r["metric"] for r in fixed["incremental"]["improvements"]], ["jsapiLaunch"])

  def test_launch_review_keeps_last_value_and_flags_redundant_alias(self):
    source = (ROOT / "docs/ai/templates/pay-jsapi/PayJsapiService.java").read_text()
    self.java.write_text(source.replace('return fields;', '''
    fields.put("timestamp", result.getTimeStamp());
    fields.put("package", result.getPrepayId());
    fields.put("package", result.getPackageValue());
    return fields;'''))
    issue, = self.review("pay-jsapi")["business"]["sites"][0]["jsapiLaunchIssues"]
    self.assertEqual((issue["field"], issue["code"]), ("timestamp", "extra"))

  def test_payment_channels(self):
    self.java.write_text(PAY_IMPORT + '''class Entry {
  WxPayService pay;
  void create() {
    pay.createOrderV3(TradeTypeEnum.APP, request);
    pay.createOrderV3(TradeTypeEnum.NATIVE, request);
    pay.createOrderV3(channel, request);
  }
}''')
    review = self.review("pay-native")
    self.assertEqual(review["calls"][0]["line"], 6)
    self.assertNotIn("otherPaymentChannels", review)
    native = review["business"]["sites"]
    self.assertEqual([row["line"] for row in native], [6, 7])
    self.assertEqual(native[0]["observed"], {"TradeTypeEnum.NATIVE": 6})
    self.assertNotIn("TradeTypeEnum.NATIVE", native[1]["observed"])
    dynamic = self.review("pay-jsapi")
    self.assertEqual(len(dynamic["business"]["sites"]), 1)
    self.assertNotIn("otherPaymentChannels", dynamic)
    self.java.write_text(self.java.read_text().replace("pay.createOrderV3(channel, request);", ""))
    jsapi = self.review("pay-jsapi")
    self.assertFalse(jsapi["calls"] or jsapi["business"]["sites"])

  def test_missing_scoped_and_bounded(self):
    source = PAY_IMPORT + "class App { void run(WxPayService pay) {pay.refundV3(request);} }"
    for name in ("src/test/java", "target", "child"):
      folder = self.root / name
      folder.mkdir(parents=True)
      (folder / "App.java").write_text(source)
    (self.root / "child/pom.xml").write_text("<project/>")
    self.java.write_text(source.replace("com.github.binarywang.wxpay.service", "other"))
    missing = self.review("pay-refund")["business"]
    self.assertFalse(missing["sites"])
    self.assertTrue(missing["checks"])
    for i in reversed(range(6)):
      (self.root / f"App{i}.java").write_text(source)
    result = self.review("pay-refund")["business"]
    self.assertTrue(result["truncated"])
    self.assertEqual([site["file"] for site in result["sites"]], [f"App{i}.java" for i in range(5)])


if __name__ == "__main__":
  unittest.main()
