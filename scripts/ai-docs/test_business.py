"""Exercise business review against the real guides and isolated application fixtures."""
import json
from pathlib import Path
import tempfile
import unittest

from bundle import ROOT
from business import RULES
from plan import plan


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

  def test_real_guides(self):
    self.assertEqual(len(RULES), 12)
    for name in RULES:
      with self.subTest(name=name):
        step = plan(ROOT, self.root, None, name, {})["steps"][0]
        self.assertNotIn("review", step)
        source = "\n".join(step["examples"])
        self.java.write_text(source, encoding="utf-8")
        business = self.review(name)["business"]
        self.assertEqual(len(business["sites"]), 1)
        site = business["sites"][0]
        self.assertIn(business["anchor"], source.splitlines()[site["line"] - 1])
        for check in business["checks"]:
          self.assertTrue(check["id"] and check["verify"] and check["regression"])
        if name in ("multi-tenant", "multi-account"):
          holder = "WxMaConfigHolder" if name == "multi-tenant" else "WxMpConfigStorageHolder"
          self.assertEqual(site["observed"]["cleanupInFinally"], site["observed"][holder + ".remove"])
          self.assertLess(site["observed"]["finally"], site["observed"][holder + ".remove"])
        if name == "pay-notify":
          self.assertIn("setSerial", site["observed"])
          self.assertNotIn("getTotal", site["observed"])
    self.assertNotIn("business", self.review("cp-robot"))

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
    native = review["business"]["sites"]
    self.assertEqual([row["line"] for row in native], [6, 7])
    self.assertEqual(native[0]["observed"], {"TradeTypeEnum.NATIVE": 6})
    self.assertNotIn("TradeTypeEnum.NATIVE", native[1]["observed"])
    self.assertEqual(len(self.review("pay-jsapi")["business"]["sites"]), 1)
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
