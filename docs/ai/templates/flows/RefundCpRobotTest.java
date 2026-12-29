package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.service.WxPayService;
import example.wxjava.CpRobotService.Notice;
import example.wxjava.CpRobotService.Outcome;
import example.wxjava.PayRefundNotifyService.Refund;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpGroupRobotService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.testng.Assert.*;

/** One merchant and one authorized internal group. Persist claims and event keys in production. */
public class RefundCpRobotTest {
  private static final String WEBHOOK = "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=fixture-key";

  private static final class Store implements PayRefundNotifyService.Inbox, CpRobotService.Outbox {
    final Map<String, Refund> refunds = new HashMap<>();
    final Map<String, String> receipts = new HashMap<>();
    final Set<String> tasks = new HashSet<>();
    final Set<String> claims = new HashSet<>();
    final Map<String, Outcome> outcomes = new HashMap<>();
    boolean failCommit;

    @Override
    public synchronized Refund find(String merchant, String refundNo) {
      return "merchant".equals(merchant) ? refunds.get(refundNo) : null;
    }

    @Override
    public synchronized boolean insertIfAbsent(String merchant, Refund refund, String status, String eventId) {
      if (failCommit || find(merchant, refund.refundNo) != refund) {
        return false;
      }
      receipts.putIfAbsent(merchant + "/" + refund.refundNo + "/" + status, eventId);
      return true;
    }

    // Run after acknowledgement. Retain task keys across repeated scans and deliveries.
    synchronized void processReceipts() {
      for (String key : receipts.keySet()) {
        if (key.endsWith("/SUCCESS")) {
          tasks.add(key);
        }
      }
    }

    @Override
    public synchronized Notice claimIfPending(String operator, String corpId, String groupId, String eventId) {
      if (!"worker".equals(operator) || !"corp".equals(corpId) || !"finance".equals(groupId) || !tasks.contains(eventId)
          || claims.contains(eventId)) {
        return null;
      }
      claims.add(eventId);
      return new Notice(eventId, "fixture-key", "退款成功", 64);
    }

    @Override
    public synchronized void record(String claimId, Outcome outcome) {
      if (!claims.contains(claimId) || outcomes.putIfAbsent(claimId, outcome) != null) {
        throw new IllegalStateException("Invalid claim");
      }
    }
  }

  private static final class Flow {
    final Store store = new Store();
    final WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    final WxCpGroupRobotService robot = wx.getGroupRobotService();
    final WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
    final CpRobotService messages = new CpRobotService(wx, store);
    final WxPayRefundNotifyV3Result notice = mock(WxPayRefundNotifyV3Result.class, RETURNS_DEEP_STUBS);
    final MockMvc mvc;

    Flow() throws Exception {
      WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
      when(pay.getConfig().getMchId()).thenReturn("merchant");
      when(pay.parseRefundNotifyV3Result(eq("body"), any(SignatureHeader.class))).thenReturn(notice);
      when(notice.getResult().getMchid()).thenReturn("merchant");
      when(notice.getResult().getOutTradeNo()).thenReturn("order");
      when(notice.getResult().getTransactionId()).thenReturn("tx");
      when(notice.getResult().getAmount().getTotal()).thenReturn(1000);
      config.setCorpId("corp");
      when(wx.getWxCpConfigStorage()).thenReturn(config);
      mvc = MockMvcBuilders.standaloneSetup(new PayRefundNotifyController(
          new PayRefundNotifyService(pay, store))).build();
      store.refunds.put("a", new Refund("a", "id-a", "order", "tx", 1000, 300));
      store.refunds.put("b", new Refund("b", "id-b", "order", "tx", 1000, 200));
      event("a", 300, "SUCCESS");
    }

    void event(String number, int cents, String state) {
      when(notice.getRawData().getId()).thenReturn(number + "-" + state);
      when(notice.getRawData().getEventType()).thenReturn("REFUND." + state);
      when(notice.getResult().getRefundStatus()).thenReturn(state);
      when(notice.getResult().getOutRefundNo()).thenReturn(number);
      when(notice.getResult().getRefundId()).thenReturn("id-" + number);
      when(notice.getResult().getAmount().getRefund()).thenReturn(cents);
    }

    void callback(int expected) throws Exception {
      mvc.perform(post("/wechat/pay/refunds/notify").content("body").contentType("application/json")
          .header("Wechatpay-Timestamp", String.valueOf(Instant.now().getEpochSecond()))
          .header("Wechatpay-Nonce", "nonce").header("Wechatpay-Signature", "mock")
          .header("Wechatpay-Serial", "serial")).andExpect(status().is(expected));
    }
  }

  @Test
  public void deliverEachPartialRefundOnce() throws Exception {
    Flow flow = new Flow();
    flow.callback(204);
    when(flow.notice.getRawData().getId()).thenReturn("redelivery");
    flow.callback(204);
    flow.event("b", 200, "SUCCESS");
    flow.callback(204);
    assertEquals(flow.store.receipts.size(), 2);
    assertTrue(flow.store.tasks.isEmpty());
    verifyNoInteractions(flow.robot);
    flow.store.processReceipts();
    assertEquals(flow.store.tasks.size(), 2);
    for (String task : new String[]{"merchant/a/SUCCESS", "merchant/b/SUCCESS"}) {
      assertTrue(flow.messages.send("other", "finance", task) == Outcome.INVALID);
      assertTrue(flow.messages.send("worker", "other", task) == Outcome.INVALID);
      assertTrue(flow.messages.send("worker", "finance", task) == Outcome.ACCEPTED);
      assertEquals(flow.store.outcomes.get(task), Outcome.ACCEPTED);
      flow.store.processReceipts();
      assertTrue(flow.messages.send("worker", "finance", task) == Outcome.INVALID);
    }
    verify(flow.robot, times(2)).sendText(WEBHOOK, "退款成功", null, null);
    verifyNoMoreInteractions(flow.robot);
  }

  @Test
  public void acknowledgeNonSuccessWithoutSuccessMessage() throws Exception {
    Flow flow = new Flow();
    flow.event("a", 300, "ABNORMAL");
    flow.callback(204);
    flow.event("b", 200, "CLOSED");
    flow.callback(204);
    flow.store.processReceipts();
    assertEquals(flow.store.receipts.size(), 2);
    assertTrue(flow.store.tasks.isEmpty());
    flow.event("a", 300, "SUCCESS");
    flow.callback(204);
    flow.store.processReceipts();
    assertEquals(flow.store.receipts.size(), 3);
    assertEquals(flow.store.tasks.size(), 1);
    assertTrue(flow.store.tasks.contains("merchant/a/SUCCESS"));
    verifyNoInteractions(flow.robot);
  }

  @Test
  public void rejectInvalidAndRetryUncommittedRefunds() throws Exception {
    Flow flow = new Flow();
    flow.event("missing", 300, "SUCCESS");
    flow.callback(503);
    flow.event("a", 301, "SUCCESS");
    flow.callback(400);
    flow.event("a", 300, "SUCCESS");
    when(flow.notice.getRawData().getEventType()).thenReturn("REFUND.CLOSED");
    flow.callback(400);
    flow.event("a", 300, "SUCCESS");
    flow.store.failCommit = true;
    flow.callback(503);
    assertTrue(flow.store.receipts.isEmpty());
    flow.store.failCommit = false;
    flow.callback(204);
    flow.store.processReceipts();
    assertEquals(flow.store.tasks.size(), 1);
  }

  @Test
  public void retainUncertainClaimAfterRedelivery() throws Exception {
    Flow flow = new Flow();
    flow.callback(204);
    flow.store.processReceipts();
    String task = "merchant/a/SUCCESS";
    doThrow(new WxErrorException("timeout")).when(flow.robot)
        .sendText(WEBHOOK, "退款成功", null, null);
    assertTrue(flow.messages.send("worker", "finance", task) == Outcome.UNKNOWN);
    assertEquals(flow.store.outcomes.get(task), Outcome.UNKNOWN);
    flow.callback(204);
    flow.store.processReceipts();
    assertTrue(flow.messages.send("worker", "finance", task) == Outcome.INVALID);
    verify(flow.robot).sendText(WEBHOOK, "退款成功", null, null);
  }
}
