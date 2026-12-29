package example.wxjava;

import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingV3Request;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class PaySharingQueryTest {
  private static final String PATH = "/wechat/pay/profit-sharing/S-1/status";

  private MockMvc endpoint(WxPayService pay, PaySharingQueryService.Records records) {
    when(pay.getConfig().getMchId()).thenReturn("merchant");
    return MockMvcBuilders.standaloneSetup(new PaySharingQueryController(new PaySharingQueryService(pay, records))).build();
  }

  private MockHttpServletRequestBuilder request() {
    return get(PATH).principal(() -> "owner");
  }

  private ProfitSharingV3Result result(PaySharingQueryService.Records records) {
    when(records.findAuthorized("owner", "merchant", "S-1"))
        .thenReturn(new PaySharingQueryService.Sharing("S-1", "420001", "W-1"));
    ProfitSharingV3Result row = new ProfitSharingV3Result();
    row.setTransactionId("420001");
    row.setOutOrderNo("S-1");
    row.setOrderId("W-1");
    row.setState("FINISHED");
    return row;
  }

  @Test
  public void authorizeBeforeQuery() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PaySharingQueryService.Records records = mock(PaySharingQueryService.Records.class);
    MockMvc mvc = endpoint(pay, records);
    mvc.perform(get(PATH)).andExpect(status().isUnauthorized());
    mvc.perform(get(PATH).principal(() -> "other")).andExpect(status().isNotFound());
    when(records.findAuthorized("owner", "merchant", "S-1"))
        .thenReturn(new PaySharingQueryService.Sharing("S-1", "42&other=1", null));
    mvc.perform(request()).andExpect(status().isNotFound());
    verify(records).findAuthorized("other", "merchant", "S-1");
    verify(pay.getProfitSharingService(), never()).profitSharingQueryV3(anyString(), anyString());
    verifyNoMoreInteractions(pay.getProfitSharingService());
  }

  @Test
  public void exposeOnlyOrderState() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PaySharingQueryService.Records records = mock(PaySharingQueryService.Records.class);
    MockMvc mvc = endpoint(pay, records);
    ProfitSharingV3Result row = result(records);
    ProfitSharingV3Result.Receiver receiver = new ProfitSharingV3Result.Receiver();
    receiver.setAccount("private-account");
    receiver.setResult("CLOSED");
    row.setReceivers(java.util.Collections.singletonList(receiver));
    when(pay.getProfitSharingService().profitSharingQueryV3("S-1", "420001")).thenReturn(row);
    for (String state : new String[]{"PROCESSING", "FINISHED"}) {
      row.setState(state);
      mvc.perform(request().param("transactionId", "999")).andExpect(status().isOk())
          .andExpect(content().string(state)).andExpect(header().string("Cache-Control", "no-store"));
    }
    verify(pay.getProfitSharingService(), times(2)).profitSharingQueryV3("S-1", "420001");
    verify(pay.getProfitSharingService(), never()).profitSharingV3(any(ProfitSharingV3Request.class));
  }

  @Test
  public void rejectMismatchOrUnknownState() throws Exception {
    WxPayService pay = mock(WxPayService.class, RETURNS_DEEP_STUBS);
    PaySharingQueryService.Records records = mock(PaySharingQueryService.Records.class);
    MockMvc mvc = endpoint(pay, records);
    ProfitSharingV3Result row = result(records);
    when(pay.getProfitSharingService().profitSharingQueryV3("S-1", "420001")).thenReturn(row);
    row.setOutOrderNo("S-2");
    mvc.perform(request()).andExpect(status().isBadGateway());
    row.setOutOrderNo("S-1");
    row.setTransactionId("420002");
    mvc.perform(request()).andExpect(status().isBadGateway());
    row.setTransactionId("420001");
    row.setOrderId("W-2");
    mvc.perform(request()).andExpect(status().isBadGateway());
    row.setOrderId("W-1");
    row.setSubMchId("other");
    mvc.perform(request()).andExpect(status().isBadGateway());
    row.setSubMchId(null);
    row.setState("UNKNOWN");
    mvc.perform(request()).andExpect(status().isBadGateway());
    when(pay.getProfitSharingService().profitSharingQueryV3("S-1", "420001"))
        .thenThrow(new WxPayException("private-error"));
    mvc.perform(request()).andExpect(status().isBadGateway()).andExpect(content().string(""));
    verify(pay.getProfitSharingService(), never()).profitSharingV3(any(ProfitSharingV3Request.class));
  }
}
