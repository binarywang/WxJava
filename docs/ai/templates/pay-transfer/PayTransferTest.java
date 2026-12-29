package example.wxjava;

import com.github.binarywang.wxpay.bean.transfer.TransferBillsGetResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsRequest;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import example.wxjava.PayTransferService.Ledger;
import example.wxjava.PayTransferService.Order;
import example.wxjava.PayTransferService.Outcome;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class PayTransferTest {
  private static final String SUBMIT = "/wechat/pay/transfers/local/submit";
  private static final String QUERY = "/wechat/pay/transfers/local/reconcile";
  private static final Order ORDER = new Order("merchant", "app", "local", "B123", "user", 123, "1000", "活动", "奖励");

  private static MockMvc mvc(WxPayService pay, Ledger ledger) {
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    when(pay.getConfig().getAppId()).thenReturn("app");
    when(ledger.findApprovedReward("op", "merchant", "app", "local")).thenReturn(ORDER);
    return MockMvcBuilders.standaloneSetup(new PayTransferController(new PayTransferService(pay, ledger))).build();
  }

  private static TransferBillsGetResult result(String state) {
    TransferBillsGetResult result = new TransferBillsGetResult();
    result.setMchId("merchant");
    result.setAppid("app");
    result.setOutBillNo("B123");
    result.setTransferBillNo("remote");
    result.setOpenid("user");
    result.setTransferAmount("123");
    result.setState(state);
    return result;
  }

  @Test
  public void submitsOnlyApprovedFieldsAndKeepsConfirmationPrivate() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    Ledger ledger = mock(Ledger.class);
    MockMvc mvc = mvc(pay, ledger);
    when(ledger.claimIfPending("op", ORDER)).thenReturn(true, false);
    TransferBillsResult response = new TransferBillsResult();
    response.setOutBillNo("B123");
    response.setTransferBillNo("remote");
    response.setState("WAIT_USER_CONFIRM");
    response.setPackageInfo("private");
    when(pay.getTransferService().transferBills(any())).thenReturn(response);
    mvc.perform(post(SUBMIT).principal(() -> "op").param("openid", "other").param("amount", "999"))
        .andExpect(status().isAccepted()).andExpect(content().string("WAIT_USER_CONFIRM"));
    mvc.perform(post(SUBMIT).principal(() -> "op")).andExpect(status().isConflict());
    ArgumentCaptor<TransferBillsRequest> capture = ArgumentCaptor.forClass(TransferBillsRequest.class);
    verify(pay.getTransferService()).transferBills(capture.capture());
    TransferBillsRequest request = capture.getValue();
    assertEquals(request.getAppid(), "app");
    assertEquals(request.getOpenid(), "user");
    assertEquals(request.getOutBillNo(), "B123");
    assertEquals(request.getTransferAmount().intValue(), 123);
    assertEquals(request.getTransferSceneId(), "1000");
    assertEquals(request.getTransferRemark(), "奖励");
    assertEquals(request.getTransferSceneReportInfos().get(0).getInfoContent(), "活动");
    assertEquals(request.getTransferSceneReportInfos().get(1).getInfoContent(), "奖励");
    verify(ledger).saveConfirmationIfPending(ORDER, "remote", "private");
    verify(ledger, never()).finishIfPending(any(), any(), any());
  }

  @Test
  public void rejectsUnauthorizedOrUnclaimedOrders() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    Ledger ledger = mock(Ledger.class);
    MockMvc mvc = mvc(pay, ledger);
    mvc.perform(post(SUBMIT)).andExpect(status().isUnauthorized());
    mvc.perform(post(SUBMIT).principal(() -> "other")).andExpect(status().isConflict());
    mvc.perform(post(SUBMIT).principal(() -> "op")).andExpect(status().isConflict());
    mvc.perform(post(QUERY).principal(() -> "op")).andExpect(status().isConflict());
    when(pay.getConfig().getSubMchId()).thenReturn("sub");
    mvc.perform(post(SUBMIT).principal(() -> "op")).andExpect(status().isConflict());
    verify(ledger).claimIfPending("op", ORDER);
    verify(pay.getTransferService(), never()).transferBills(any());
    verify(pay.getTransferService(), never()).getBillsByOutBillNo(any());
  }

  @Test
  public void reconcilesOriginalAfterTimeoutAndReportsOnlyFirstSettlement() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    Ledger ledger = mock(Ledger.class);
    MockMvc mvc = mvc(pay, ledger);
    when(ledger.claimIfPending("op", ORDER)).thenReturn(true, false);
    when(pay.getTransferService().transferBills(any())).thenThrow(new WxPayException("timeout"));
    mvc.perform(post(SUBMIT).principal(() -> "op")).andExpect(status().isBadGateway());
    mvc.perform(post(SUBMIT).principal(() -> "op")).andExpect(status().isConflict());
    verify(pay.getTransferService()).transferBills(any());
    when(ledger.pending(ORDER)).thenReturn(true);
    when(pay.getTransferService().getBillsByOutBillNo("B123")).thenReturn(result("WAIT_USER_CONFIRM"), result("SUCCESS"));
    when(ledger.finishIfPending(ORDER, "remote", Outcome.SETTLED)).thenReturn(true, false);
    mvc.perform(post(QUERY).principal(() -> "op")).andExpect(status().isAccepted());
    verify(ledger, never()).finishIfPending(any(), any(), any());
    mvc.perform(post(QUERY).principal(() -> "op")).andExpect(status().isOk()).andExpect(content().string("SETTLED"));
    mvc.perform(post(QUERY).principal(() -> "op")).andExpect(status().isConflict());
  }

  @Test
  public void neverSettlesSubmissionOrMismatchedQueries() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    Ledger ledger = mock(Ledger.class);
    MockMvc mvc = mvc(pay, ledger);
    when(ledger.claimIfPending("op", ORDER)).thenReturn(true);
    TransferBillsResult response = new TransferBillsResult();
    response.setOutBillNo("B123");
    response.setTransferBillNo("remote");
    response.setState("SUCCESS");
    when(pay.getTransferService().transferBills(any())).thenReturn(response);
    mvc.perform(post(SUBMIT).principal(() -> "op")).andExpect(status().isAccepted());
    when(ledger.pending(ORDER)).thenReturn(true);
    TransferBillsGetResult[] invalid = new TransferBillsGetResult[6];
    for (int i = 0; i < invalid.length; i++) {
      invalid[i] = result("SUCCESS");
    }
    invalid[0].setMchId("other");
    invalid[1].setAppid("other");
    invalid[2].setOutBillNo("other");
    invalid[3].setOpenid("other");
    invalid[4].setTransferAmount("124");
    invalid[5].setTransferBillNo(" ");
    for (TransferBillsGetResult item : invalid) {
      when(pay.getTransferService().getBillsByOutBillNo("B123")).thenReturn(item);
      mvc.perform(post(QUERY).principal(() -> "op")).andExpect(status().isConflict());
    }
    verify(ledger, never()).finishIfPending(any(), any(), any());
    for (Outcome outcome : new Outcome[]{Outcome.FAIL, Outcome.CANCELLED}) {
      when(pay.getTransferService().getBillsByOutBillNo("B123")).thenReturn(result(outcome.name()));
      when(ledger.finishIfPending(ORDER, "remote", outcome)).thenReturn(true);
      mvc.perform(post(QUERY).principal(() -> "op")).andExpect(status().isOk()).andExpect(content().string(outcome.name()));
    }
    verify(ledger, never()).finishIfPending(any(), any(), eq(Outcome.SETTLED));
  }
}
