package example;

import com.github.binarywang.wxpay.bean.transfer.TransferBillsResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.TransferServiceImpl;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class MerchantTransferAcceptance {
  private static final String URL = "https://example.org/v3/fund-app/mch-transfer/transfer-bills";
  private static final String ID = "A0123456789012345678901234567890";
  private static final PayoutLedger.Order ORDER = new PayoutLedger.Order(ID, "recipient", 123, "1000", "活动", "奖励");
  private final WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
  private final WxPayException timeout = new WxPayException("mock");
  private final PayoutLedger ledger;
  private int posts;
  private int queries;
  private boolean fail;
  private String submission = "{\"out_bill_no\":\"" + ID + "\",\"state\":\"WAIT_USER_CONFIRM\",\"package_info\":\"mock\"}";
  private String response;
  private Runnable during = () -> { };

  private MerchantTransferAcceptance(PayoutLedger.Order order) throws WxPayException {
    ledger = new PayoutLedger("merchant", "app", "local", order);
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    when(pay.getConfig().getAppId()).thenReturn("app");
    when(pay.getPayBaseUrl()).thenReturn("https://example.org");
    when(pay.getTransferService()).thenReturn(new TransferServiceImpl(pay));
    when(pay.postV3WithWechatpaySerial(anyString(), anyString())).thenAnswer(call -> {
      assertTrue(ledger.claimed);
      assertEquals(++posts, 1);
      assertEquals((String) call.getArgument(0), URL);
      JsonObject body = new Gson().fromJson((String) call.getArgument(1), JsonObject.class);
      assertEquals(body.get("appid").getAsString(), "app");
      assertEquals(body.get("out_bill_no").getAsString(), order.outBillNo);
      assertEquals(body.get("openid").getAsString(), order.openid);
      assertEquals(body.get("transfer_amount").getAsInt(), order.cents);
      assertEquals(body.get("transfer_scene_id").getAsString(), order.scene);
      assertEquals(body.get("transfer_remark").getAsString(), order.reason);
      JsonArray reports = body.getAsJsonArray("transfer_scene_report_infos");
      assertEquals(reports.size(), 2);
      assertEquals(reports.get(0).getAsJsonObject().get("info_type").getAsString(), "活动名称");
      assertEquals(reports.get(0).getAsJsonObject().get("info_content").getAsString(), order.campaign);
      assertEquals(reports.get(1).getAsJsonObject().get("info_type").getAsString(), "奖励说明");
      assertEquals(reports.get(1).getAsJsonObject().get("info_content").getAsString(), order.reason);
      if (fail) {
        throw timeout;
      }
      return submission;
    });
    when(pay.getV3(anyString())).thenAnswer(call -> {
      queries++;
      assertEquals((String) call.getArgument(0), URL + "/out-bill-no/" + order.outBillNo);
      if (fail) {
        throw timeout;
      }
      during.run();
      return response;
    });
  }

  private TransferBillsResult submit() throws WxPayException {
    return MerchantTransferAdapter.submit(pay, ledger, "local");
  }

  private boolean reconcile() throws WxPayException {
    return MerchantTransferAdapter.reconcile(pay, ledger, "local");
  }

  private void deny(String merchant, String app, String local) throws WxPayException {
    when(pay.getConfig().getMchId()).thenReturn(merchant);
    when(pay.getConfig().getAppId()).thenReturn(app);
    assertNull(MerchantTransferAdapter.submit(pay, ledger, local));
    ledger.claimed = true;
    assertFalse(MerchantTransferAdapter.reconcile(pay, ledger, local));
    assertEquals(ledger.claims + ledger.writes + posts + queries, 0);
    verify(pay, never()).getTransferService();
  }

  private static void invalid(String no, String user, int cents, String scene, String campaign, String reason)
      throws WxPayException {
    new MerchantTransferAcceptance(new PayoutLedger.Order(no, user, cents, scene, campaign, reason))
        .deny("merchant", "app", "local");
  }

  private static JsonObject success() {
    JsonObject result = new JsonObject();
    result.addProperty("mch_id", "merchant");
    result.addProperty("appid", "app");
    result.addProperty("out_bill_no", ID);
    result.addProperty("openid", "recipient");
    result.addProperty("transfer_amount", 123);
    result.addProperty("transfer_bill_no", "wx123");
    result.addProperty("state", "SUCCESS");
    return result;
  }

  private void reject(String json) throws WxPayException {
    int before = queries;
    response = json;
    assertFalse(reconcile());
    assertEquals(queries, before + 1);
    assertEquals(ledger.writes, 0);
  }

  public static void main(String[] args) throws Exception {
    MerchantTransferAcceptance denied = new MerchantTransferAcceptance(ORDER);
    denied.ledger.approved = false;
    denied.deny("merchant", "app", "local");
    new MerchantTransferAcceptance(ORDER).deny("other", "app", "local");
    new MerchantTransferAcceptance(ORDER).deny("merchant", "other", "local");
    new MerchantTransferAcceptance(ORDER).deny("merchant", "app", "other");
    for (String bad : new String[]{null, " ", ID + "1", "a/b"}) {
      invalid(bad, "user", 1, "1000", "event", "reason");
    }
    invalid(ID, " ", 1, "1000", "event", "reason");
    invalid(ID, "user", 0, "1000", "event", "reason");
    invalid(ID, "user", -1, "1000", "event", "reason");
    invalid(ID, "user", 1, null, "event", "reason");
    invalid(ID, "user", 1, "1000", "", "reason");
    invalid(ID, "user", 1, "1000", "event", " ");
    MerchantTransferAcceptance second = new MerchantTransferAcceptance(
        new PayoutLedger.Order("b2", "second", 1, "1000", "another", "gift"));
    second.submission = second.submission.replace(ID, "b2");
    assertNotNull(second.submit());
    second.response = success().toString().replace(ID, "b2").replace("recipient", "second")
        .replace("123", "1");
    assertTrue(second.reconcile());
    assertEquals(second.ledger.paidBill, "wx1");
    MerchantTransferAcceptance live = new MerchantTransferAcceptance(ORDER);
    assertFalse(live.reconcile());
    assertEquals(live.queries, 0);
    TransferBillsResult result = live.submit();
    assertEquals(result.getPackageInfo(), "mock");
    assertEquals(result.getState(), "WAIT_USER_CONFIRM");
    assertNull(live.submit());
    assertEquals(live.posts, 1);
    assertEquals(live.queries + live.ledger.writes, 0);
    live.reject("null");
    for (String field : new String[]{"mch_id", "appid", "out_bill_no", "openid", "transfer_amount",
        "transfer_bill_no", "state"}) {
      JsonObject bad = success();
      bad.remove(field);
      live.reject(bad.toString());
      bad.addProperty(field, "transfer_bill_no".equals(field) ? " " : "other");
      live.reject(bad.toString());
    }
    for (String state : new String[]{"WAIT_USER_CONFIRM", "FAIL", "CANCELLED", "PROCESSING", "success"}) {
      JsonObject pending = success();
      pending.addProperty("state", state);
      live.reject(pending.toString());
    }
    for (String amount : new String[]{"124", "1.23", "0123", "123.0"}) {
      JsonObject wrong = success();
      wrong.addProperty("transfer_amount", amount);
      live.reject(wrong.toString());
    }
    live.response = success().toString();
    assertTrue(live.reconcile());
    int before = live.queries;
    assertFalse(live.reconcile());
    assertEquals(live.queries, before);
    assertEquals(live.ledger.paidBill, "wx123");
    assertEquals(live.ledger.writes, 1);
    MerchantTransferAcceptance race = new MerchantTransferAcceptance(ORDER);
    race.submission = live.response;
    assertNotNull(race.submit());
    assertEquals(race.ledger.writes, 0);
    race.response = live.response;
    race.during = () -> race.ledger.paidBill = "concurrent";
    assertFalse(race.reconcile());
    assertEquals(race.ledger.paidBill, "concurrent");
    for (String bad : new String[]{"null", "{}", "{\"out_bill_no\":\"other\"}"}) {
      MerchantTransferAcceptance mismatch = new MerchantTransferAcceptance(ORDER);
      mismatch.submission = bad;
      assertNull(mismatch.submit());
      assertNull(mismatch.submit());
      assertEquals(mismatch.posts, 1);
    }
    MerchantTransferAcceptance failed = new MerchantTransferAcceptance(ORDER);
    failed.fail = true;
    assertSame(expectThrows(WxPayException.class, failed::submit), failed.timeout);
    assertNull(failed.submit());
    assertSame(expectThrows(WxPayException.class, failed::reconcile), failed.timeout);
    assertEquals(failed.queries, 1);
    failed.fail = false;
    failed.response = live.response;
    assertTrue(failed.reconcile());
    assertEquals(failed.posts, 1);
  }
}
