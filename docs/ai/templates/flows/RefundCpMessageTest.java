package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.service.WxPayService;
import example.wxjava.CpMessageService.Notification;
import example.wxjava.CpMessageService.Outcome;
import example.wxjava.PayRefundNotifyService.Refund;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import me.chanjar.weixin.cp.bean.message.WxCpMessageSendResult;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import org.mockito.ArgumentCaptor;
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

/** One merchant, order, enterprise application and finance member. Replace the in-memory store with transactions. */
public class RefundCpMessageTest {
  private static final class Store implements PayRefundNotifyService.Inbox, CpMessageService.Deliveries {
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
    public synchronized Notification claim(String operator, String corpId, Long agentId, String eventId) {
      if (!"worker".equals(operator) || !"corp".equals(corpId) || !Long.valueOf(7).equals(agentId) || !tasks.contains(eventId)
          || claims.contains(eventId)) {
        return null;
      }
      claims.add(eventId);
      return new Notification(eventId, "finance-member", "退款成功");
    }

    @Override
    public synchronized void record(Notification event, Outcome outcome) {
      if (!claims.contains(event.claimId) || outcomes.putIfAbsent(event.claimId, outcome) != null) {
        throw new IllegalStateException("Invalid claim");
      }
    }
  }

  private static final class Flow {
    final Store store = new Store();
    final WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    final WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
    final CpMessageService messages = new CpMessageService(wx, store);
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
      config.setAgentId(7);
      when(wx.getWxCpConfigStorage()).thenReturn(config);
      WxCpMessageSendResult result = new WxCpMessageSendResult();
      result.setErrCode(0);
      when(wx.getMessageService().send(any(WxCpMessage.class))).thenReturn(result);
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
    verifyNoInteractions(flow.wx.getMessageService());
    flow.store.processReceipts();
    assertEquals(flow.store.tasks.size(), 2);
    for (String task : new String[]{"merchant/a/SUCCESS", "merchant/b/SUCCESS"}) {
      assertFalse(flow.messages.send("other", task));
      assertTrue(flow.messages.send("worker", task));
      assertEquals(flow.store.outcomes.get(task), Outcome.ACCEPTED);
      flow.store.processReceipts();
      assertFalse(flow.messages.send("worker", task));
    }
    ArgumentCaptor<WxCpMessage> sent = ArgumentCaptor.forClass(WxCpMessage.class);
    verify(flow.wx.getMessageService(), times(2)).send(sent.capture());
    for (WxCpMessage message : sent.getAllValues()) {
      assertEquals(message.getToUser(), "finance-member");
      assertEquals(message.getContent(), "退款成功");
      assertEquals(message.getAgentId().longValue(), 7L);
    }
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
    verifyNoInteractions(flow.wx.getMessageService());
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
    when(flow.wx.getMessageService().send(any(WxCpMessage.class))).thenThrow(new WxErrorException("timeout"));
    try {
      flow.messages.send("worker", task);
      fail("Expected timeout");
    } catch (WxErrorException e) {
      assertEquals(flow.store.outcomes.get(task), Outcome.UNKNOWN);
    }
    flow.callback(204);
    flow.store.processReceipts();
    assertFalse(flow.messages.send("worker", task));
    verify(flow.wx.getMessageService()).send(any(WxCpMessage.class));
  }
}
