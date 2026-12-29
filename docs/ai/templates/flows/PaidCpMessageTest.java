package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.service.WxPayService;
import example.wxjava.CpMessageService.Notification;
import example.wxjava.CpMessageService.Outcome;
import example.wxjava.PayNotifyService.Order;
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

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.testng.Assert.*;

/** One local order and its message task. Replace synchronized sections with database transactions. */
public class PaidCpMessageTest {
  private static final class Store implements PayNotifyService.Ledger, CpMessageService.Deliveries {
    private final Order order = new Order("checkout-app", 1000);
    private String transaction;
    private String pending;
    private Notification claim;
    private Outcome outcome;
    private boolean failCommit;
    private boolean failRecord;
    private int credits;

    @Override
    public Order find(String merchant, String orderNo) {
      return "merchant".equals(merchant) && "order".equals(orderNo) ? order : null;
    }

    @Override
    public synchronized boolean creditIfPending(String merchant, String orderNo, String appId,
                                                int cents, String transactionId) {
      if (find(merchant, orderNo) == null || !order.appId.equals(appId) || order.cents != cents) {
        return false;
      }
      if (transaction != null) {
        return transaction.equals(transactionId);
      }
      // Production: commit both writes together or neither, with a unique merchant/order/event key.
      if (failCommit) {
        throw new IllegalStateException("commit failed");
      }
      transaction = transactionId;
      credits++;
      pending = "merchant:order:paid";
      return true;
    }

    @Override
    public synchronized Notification claim(String operator, String corpId, Long agentId, String eventId) {
      if (!"worker".equals(operator) || !"corp".equals(corpId) || !Long.valueOf(7).equals(agentId)
          || pending == null || !pending.equals(eventId)) {
        return null;
      }
      pending = null;
      claim = new Notification("claim", "finance-member", "支付成功");
      return claim;
    }

    @Override
    public synchronized void record(Notification event, Outcome result) {
      if (claim == null || event != claim || outcome != null || failRecord) {
        throw new IllegalStateException("record failed");
      }
      outcome = result;
    }
  }

  private static final class Flow {
    final Store store = new Store();
    final WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    final WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
    final CpMessageService messages = new CpMessageService(wx, store);
    final WxPayNotifyV3Result notice = mock(WxPayNotifyV3Result.class, RETURNS_DEEP_STUBS);
    final MockMvc mvc;

    Flow() throws Exception {
      WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
      when(pay.getConfig().getAppId()).thenReturn("checkout-app");
      when(pay.getConfig().getMchId()).thenReturn("merchant");
      when(pay.parseOrderNotifyV3Result(eq("body"), any(SignatureHeader.class))).thenReturn(notice);
      when(notice.getResult().getTradeState()).thenReturn("SUCCESS");
      when(notice.getResult().getOutTradeNo()).thenReturn("order");
      when(notice.getResult().getTransactionId()).thenReturn("tx");
      when(notice.getResult().getMchid()).thenReturn("merchant");
      when(notice.getResult().getAppid()).thenReturn("checkout-app");
      when(notice.getResult().getAmount().getTotal()).thenReturn(1000);
      when(notice.getResult().getAmount().getCurrency()).thenReturn("CNY");
      config.setCorpId("corp");
      config.setAgentId(7);
      when(wx.getWxCpConfigStorage()).thenReturn(config);
      WxCpMessageSendResult result = new WxCpMessageSendResult();
      result.setErrCode(0);
      when(wx.getMessageService().send(any(WxCpMessage.class))).thenReturn(result);
      mvc = MockMvcBuilders.standaloneSetup(new PayNotifyController(new PayNotifyService(pay, store))).build();
    }

    void callback(int expected) throws Exception {
      mvc.perform(post("/wechat/pay/notify").content("body").contentType("application/json")
          .header("Wechatpay-Timestamp", String.valueOf(Instant.now().getEpochSecond()))
          .header("Wechatpay-Nonce", "nonce").header("Wechatpay-Signature", "mock")
          .header("Wechatpay-Serial", "serial")).andExpect(status().is(expected));
    }
  }

  @Test
  public void creditAndDeliverOnceAcrossCallbackAndWorkerRetries() throws Exception {
    Flow flow = new Flow();
    flow.callback(204);
    String task = flow.store.pending;
    assertNotNull(task);
    flow.callback(204);
    verifyNoInteractions(flow.wx.getMessageService());
    assertFalse(flow.messages.send("other", task));
    assertTrue(flow.messages.send("worker", task));
    flow.callback(204);
    assertFalse(flow.messages.send("worker", task));
    assertEquals(flow.store.credits, 1);
    assertNull(flow.store.pending);
    assertEquals(flow.store.outcome, Outcome.ACCEPTED);
    ArgumentCaptor<WxCpMessage> sent = ArgumentCaptor.forClass(WxCpMessage.class);
    verify(flow.wx.getMessageService()).send(sent.capture());
    assertEquals(sent.getValue().getToUser(), "finance-member");
    assertEquals(sent.getValue().getContent(), "支付成功");
    assertEquals(sent.getValue().getAgentId().longValue(), 7L);
  }

  @Test
  public void rejectInvalidAmountAndConflictingTransaction() throws Exception {
    Flow flow = new Flow();
    when(flow.notice.getResult().getAmount().getTotal()).thenReturn(999);
    flow.callback(400);
    assertNull(flow.store.pending);
    assertEquals(flow.store.credits, 0);
    when(flow.notice.getResult().getAmount().getTotal()).thenReturn(1000);
    flow.callback(204);
    when(flow.notice.getResult().getTransactionId()).thenReturn("conflict");
    flow.callback(400);
    assertEquals(flow.store.transaction, "tx");
    assertEquals(flow.store.credits, 1);
    flow.config.setAgentId(8);
    assertFalse(flow.messages.send("worker", flow.store.pending));
    assertNull(flow.store.claim);
    verifyNoInteractions(flow.wx.getMessageService());
  }

  @Test
  public void retryCallbackAfterFailedCommit() throws Exception {
    Flow flow = new Flow();
    flow.store.failCommit = true;
    try {
      flow.callback(204);
      fail("Failed storage must not acknowledge payment");
    } catch (Exception e) {
      assertTrue(e.getCause() instanceof IllegalStateException);
    }
    assertEquals(flow.store.credits, 0);
    assertNull(flow.store.pending);
    flow.store.failCommit = false;
    flow.callback(204);
    assertEquals(flow.store.credits, 1);
    assertNotNull(flow.store.pending);
  }

  @Test
  public void keepClaimAfterTimeoutOrFailedWriteBack() throws Exception {
    for (boolean timeout : new boolean[]{true, false}) {
      Flow flow = new Flow();
      flow.callback(204);
      String task = flow.store.pending;
      if (timeout) {
        when(flow.wx.getMessageService().send(any(WxCpMessage.class))).thenThrow(new WxErrorException("timeout"));
      } else {
        flow.store.failRecord = true;
      }
      try {
        flow.messages.send("worker", task);
        fail("The worker must observe the failure");
      } catch (WxErrorException e) {
        assertTrue(timeout);
        assertEquals(flow.store.outcome, Outcome.UNKNOWN);
      } catch (IllegalStateException e) {
        assertFalse(timeout);
        assertNull(flow.store.outcome);
      }
      flow.callback(204);
      assertEquals(flow.store.credits, 1);
      assertNull(flow.store.pending);
      assertNotNull(flow.store.claim);
      assertFalse(flow.messages.send("worker", task));
      verify(flow.wx.getMessageService()).send(any());
    }
  }
}
