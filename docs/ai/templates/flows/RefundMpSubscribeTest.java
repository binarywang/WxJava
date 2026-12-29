package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.service.WxPayService;
import example.wxjava.MpSubscribeService.Notification;
import example.wxjava.MpSubscribeService.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.subscribe.WxMpSubscribeMessage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.time.Instant;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

/** One refund and one bound follower. Replace the in-memory reservation with a durable transaction. */
public class RefundMpSubscribeTest {
  private static final String EVENT = "merchant:refund:success";

  private static final class Flow implements MpSubscribeService.Notifications {
    final WxMpService mp = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    final MpSubscribeService messages = new MpSubscribeService(mp, this);
    final WxPayRefundNotifyV3Result notice = mock(WxPayRefundNotifyV3Result.class, RETURNS_DEEP_STUBS);
    final PayRefundNotifyService callback;
    boolean confirmed;
    String consent = "grant";
    Notification claimed;
    Outcome outcome;
    String messageId;

    Flow() throws Exception {
      WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
      when(pay.getConfig().getMchId()).thenReturn("merchant");
      when(pay.parseRefundNotifyV3Result(eq("body"), any(SignatureHeader.class))).thenReturn(notice);
      when(notice.getResult().getMchid()).thenReturn("merchant");
      when(notice.getResult().getOutTradeNo()).thenReturn("order");
      when(notice.getResult().getTransactionId()).thenReturn("tx");
      when(notice.getResult().getAmount().getTotal()).thenReturn(1000);
      when(notice.getRawData().getId()).thenReturn("receipt");
      when(notice.getResult().getOutRefundNo()).thenReturn("refund");
      when(notice.getResult().getRefundId()).thenReturn("refund-id");
      when(notice.getResult().getAmount().getRefund()).thenReturn(300);
      status("SUCCESS");
      PayRefundNotifyService.Inbox inbox = mock(PayRefundNotifyService.Inbox.class);
      PayRefundNotifyService.Refund refund = new PayRefundNotifyService.Refund("refund", "refund-id", "order", "tx", 1000, 300);
      when(inbox.find("merchant", "refund")).thenReturn(refund);
      when(inbox.insertIfAbsent(eq("merchant"), same(refund), anyString(), anyString())).thenAnswer(call -> {
        confirmed |= "SUCCESS".equals(call.getArgument(2));
        return true;
      });
      callback = new PayRefundNotifyService(pay, inbox);
      when(mp.getWxMpConfigStorage().getAppId()).thenReturn("official");
      when(mp.getSubscribeMsgService().send(any())).thenReturn("1234567890123456789");
    }

    void status(String status) {
      when(notice.getRawData().getEventType()).thenReturn("REFUND." + status);
      when(notice.getResult().getRefundStatus()).thenReturn(status);
    }

    boolean receive() throws Exception {
      String time = String.valueOf(Instant.now().getEpochSecond());
      return callback.accept("body", time, "nonce", "mock", "serial") == PayRefundNotifyService.Receipt.STORED;
    }

    @Override
    public synchronized Notification claimIfPending(String operator, String appId, String eventId) {
      if (!"worker".equals(operator) || !"official".equals(appId) || !EVENT.equals(eventId)
          || !confirmed || claimed != null || consent == null) {
        return null;
      }
      claimed = new Notification(EVENT, consent, appId, "follower", "approved", "退款成功");
      consent = null;
      return claimed;
    }

    @Override
    public synchronized void record(Notification event, Outcome result, String id) {
      assertSame(event, claimed);
      assertNull(outcome);
      outcome = result;
      messageId = id;
    }
  }

  @Test
  public void persistMessageIdOnceAcrossRedeliveries() throws Exception {
    Flow flow = new Flow();
    assertFalse(flow.messages.send("worker", EVENT));
    assertTrue(flow.receive());
    verifyNoInteractions(flow.mp.getSubscribeMsgService());
    assertFalse(flow.messages.send("other", EVENT));
    assertTrue(flow.messages.send("worker", EVENT));
    assertNull(flow.consent);
    flow.consent = "fresh-grant";
    when(flow.notice.getRawData().getId()).thenReturn("redelivery");
    assertTrue(flow.receive());
    assertFalse(flow.messages.send("worker", EVENT));
    assertEquals(flow.consent, "fresh-grant");
    assertEquals(flow.outcome, Outcome.ACCEPTED);
    assertEquals(flow.messageId, "1234567890123456789");
    ArgumentCaptor<WxMpSubscribeMessage> sent = ArgumentCaptor.forClass(WxMpSubscribeMessage.class);
    verify(flow.mp.getSubscribeMsgService()).send(sent.capture());
    assertEquals(sent.getValue().getToUser(), "follower");
    assertEquals(sent.getValue().getTemplateId(), "approved");
  }

  @Test
  public void rejectUnconfirmedRefundEvent() throws Exception {
    Flow flow = new Flow();
    flow.status("ABNORMAL");
    assertTrue(flow.receive());
    flow.status("CLOSED");
    assertTrue(flow.receive());
    assertFalse(flow.messages.send("worker", EVENT));
    assertNull(flow.claimed);
    verifyNoInteractions(flow.mp.getSubscribeMsgService());
  }

  @Test
  public void recheckAccountAndConsentAfterCallback() throws Exception {
    Flow flow = new Flow();
    assertTrue(flow.receive());
    when(flow.mp.getWxMpConfigStorage().getAppId()).thenReturn("checkout");
    assertFalse(flow.messages.send("worker", EVENT));
    when(flow.mp.getWxMpConfigStorage().getAppId()).thenReturn("official");
    flow.consent = null;
    assertFalse(flow.messages.send("worker", EVENT));
    assertNull(flow.claimed);
    verifyNoInteractions(flow.mp.getSubscribeMsgService());
  }

  @Test
  public void missingMessageIdRequiresReconciliation() throws Exception {
    Flow flow = new Flow();
    assertTrue(flow.receive());
    when(flow.mp.getSubscribeMsgService().send(any())).thenReturn(" ");
    try {
      flow.messages.send("worker", EVENT);
      fail("Expected unknown delivery");
    } catch (WxErrorException expected) {
      assertEquals(flow.outcome, Outcome.UNKNOWN);
      assertNull(flow.messageId);
    }
    assertTrue(flow.receive());
    assertFalse(flow.messages.send("worker", EVENT));
    verify(flow.mp.getSubscribeMsgService()).send(any());
  }
}
