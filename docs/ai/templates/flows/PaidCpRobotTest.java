package example.wxjava;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.service.WxPayService;
import example.wxjava.CpRobotService.Notice;
import example.wxjava.CpRobotService.Outcome;
import example.wxjava.PayNotifyService.Order;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpGroupRobotService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.time.Instant;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.testng.Assert.*;

/** One merchant and one authorized internal group. Persist claims and event keys in production. */
public class PaidCpRobotTest {
  private static final String WEBHOOK = "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=fixture-key";

  private static final class Store implements PayNotifyService.Ledger, CpRobotService.Outbox {
    private final Order order = new Order("checkout-app", 1000);
    private String transaction;
    private String pending;
    private Notice claim;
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
    public synchronized Notice claimIfPending(String operator, String corpId, String groupId, String eventId) {
      if (!"worker".equals(operator) || !"corp".equals(corpId) || !"finance".equals(groupId)
          || pending == null || !pending.equals(eventId)) {
        return null;
      }
      pending = null;
      claim = new Notice("claim", "fixture-key", "支付成功", 64);
      return claim;
    }

    @Override
    public synchronized void record(String claimId, Outcome result) {
      if (claim == null || !"claim".equals(claimId) || outcome != null || failRecord) {
        throw new IllegalStateException("record failed");
      }
      outcome = result;
    }
  }

  private static final class Flow {
    final Store store = new Store();
    final WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    final WxCpGroupRobotService robot = wx.getGroupRobotService();
    final WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
    final CpRobotService messages = new CpRobotService(wx, store);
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
      when(wx.getWxCpConfigStorage()).thenReturn(config);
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
    verifyNoInteractions(flow.robot);
    assertTrue(flow.messages.send("other", "finance", task) == Outcome.INVALID);
    assertTrue(flow.messages.send("worker", "other", task) == Outcome.INVALID);
    assertTrue(flow.messages.send("worker", "finance", task) == Outcome.ACCEPTED);
    flow.callback(204);
    assertTrue(flow.messages.send("worker", "finance", task) == Outcome.INVALID);
    assertEquals(flow.store.credits, 1);
    assertNull(flow.store.pending);
    assertEquals(flow.store.outcome, Outcome.ACCEPTED);
    verify(flow.robot).sendText(WEBHOOK, "支付成功", null, null);
    verifyNoMoreInteractions(flow.robot);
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
    flow.config.setCorpId("other");
    assertTrue(flow.messages.send("worker", "finance", flow.store.pending) == Outcome.INVALID);
    assertNull(flow.store.claim);
    verifyNoInteractions(flow.robot);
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
        doThrow(new WxErrorException("timeout")).when(flow.robot)
            .sendText(WEBHOOK, "支付成功", null, null);
        assertTrue(flow.messages.send("worker", "finance", task) == Outcome.UNKNOWN);
        assertEquals(flow.store.outcome, Outcome.UNKNOWN);
      } else {
        flow.store.failRecord = true;
        try {
          flow.messages.send("worker", "finance", task);
          fail("The worker must observe the failure");
        } catch (IllegalStateException e) {
          assertNull(flow.store.outcome);
        }
      }
      flow.callback(204);
      assertEquals(flow.store.credits, 1);
      assertNull(flow.store.pending);
      assertNotNull(flow.store.claim);
      assertTrue(flow.messages.send("worker", "finance", task) == Outcome.INVALID);
      verify(flow.robot).sendText(WEBHOOK, "支付成功", null, null);
    }
  }
}
