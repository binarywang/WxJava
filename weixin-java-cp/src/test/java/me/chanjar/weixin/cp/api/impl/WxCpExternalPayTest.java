package me.chanjar.weixin.cp.api.impl;

import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpExternalPayService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayBills;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayFundFlows;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayMerchant;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayPaymentInfo;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpExternalPayTest {
  private static final String HOST = "https://api.test/custom";
  private WxCpService cp;
  private WxCpExternalPayService service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> HOST + call.getArgument(0));
    service = new WxCpExternalPayServiceImpl(cp);
  }

  @Test
  public void merchantAndServiceEntry() throws Exception {
    WxCpService client = new WxCpServiceImpl();
    assertSame(client.getExternalPayService(), client.getExternalPayService());
    assertTrue(client.getExternalPayService() instanceof WxCpExternalPayServiceImpl);
    when(cp.post(HOST + "/cgi-bin/externalpay/getmerchant", "{\"mch_id\":\"001\"}")).thenReturn(
      "{\"errcode\":0,\"mch_id\":\"001\",\"merchant_name\":\"商户\",\"bind_status\":2,"
      + "\"allow_use_scope\":{\"user\":[\"u\"],\"partyid\":[1],\"tagid\":[2]}}");
    WxCpExternalPayMerchant merchant = service.getMerchant("001");
    assertEquals(merchant.getMchId(), "001");
    assertEquals(merchant.getMerchantName(), "商户");
    assertEquals(merchant.getBindStatus().intValue(), 2);
    assertEquals(merchant.getAllowUseScope().getUser().get(0), "u");
    assertEquals(merchant.getAllowUseScope().getPartyId().get(0).longValue(), 1L);
    assertEquals(merchant.getAllowUseScope().getTagId().get(0).longValue(), 2L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksUtf8ByteLimit() throws Exception {
    service.getMerchant("一二三四五六七八九十甲");
  }

  @Test
  public void hidesMerchantDataInErrors() throws Exception {
    when(cp.post(anyString(), anyString())).thenReturn("{\"errcode\":48002,\"errmsg\":\"private-merchant\"}");
    try {
      service.getMerchant("001");
      fail("Expected API error");
    } catch (WxErrorException ex) {
      assertEquals(ex.getError().getErrorCode(), 48002);
      assertFalse(ex.getMessage().contains("private-merchant"));
    }
  }

  @Test
  public void sendsOnlySpecifiedScopeLists() throws Exception {
    String url = HOST + "/cgi-bin/externalpay/set_mch_use_scope";
    String request = "{\"mch_id\":\"001\",\"allow_use_scope\":{\"user\":[\"u\"],\"tagid\":[2]}}";
    when(cp.post(url, request)).thenReturn("{\"errcode\":0}");
    service.setMerchantUseScope("001", new WxCpExternalPayMerchant.Scope()
      .setUser(Collections.singletonList("u")).setTagId(Collections.singletonList(2L)));
    verify(cp).post(url, request);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresScope() throws Exception {
    service.setMerchantUseScope("001", null);
  }

  @Test
  public void followsCursorEvenAfterShortBillPage() throws Exception {
    String url = HOST + "/cgi-bin/externalpay/get_bill_list";
    when(cp.post(url, "{\"begin_time\":3000000000,\"end_time\":3000000010}")).thenReturn(
      "{\"errcode\":0,\"next_cursor\":\"001\","
      + "\"bill_list\":[{\"transaction_id\":\"01\",\"bill_type\":0,"
      + "\"trade_state\":3,\"pay_time\":3000000001,\"out_trade_no\":\"002\","
      + "\"external_userid\":\"customer\",\"total_fee\":3000000000,"
      + "\"payee_userid\":\"u\",\"payment_type\":15,\"mch_id\":\"001\","
      + "\"remark\":\"商品\",\"commodity_list\":[{\"description\":\"商品\",\"amount\":2}],"
      + "\"total_refund_fee\":100,\"refund_list\":[{\"out_refund_no\":\"r\","
      + "\"refund_userid\":\"u\",\"refund_comment\":\"退货\","
      + "\"refund_reqtime\":3000000002,\"refund_status\":2,\"refund_fee\":100}],"
      + "\"contact_info\":{\"name\":\"示例\",\"phone\":\"000\",\"address\":\"示例\"},"
      + "\"miniprogram_info\":{\"appid\":\"app\",\"name\":\"示例\"}}]}");
    WxCpExternalPayBills page = service.listBills(3000000000L, 3000000010L, null, null, null);
    WxCpExternalPayBills.Bill bill = page.getBillList().get(0);
    assertEquals(bill.getTotalFee().longValue(), 3000000000L);
    assertEquals(bill.getCommodityList().get(0).getAmount().longValue(), 2L);
    assertEquals(bill.getRefundList().get(0).getRefundReqTime().longValue(), 3000000002L);
    assertEquals(bill.getRefundList().get(0).getRefundFee(), bill.getTotalRefundFee());
    assertEquals(bill.getContactInfo().getPhone(), "000");
    assertEquals(bill.getMiniProgramInfo().getAppId(), "app");
    assertEquals(page.getNextCursor(), "001");
    when(cp.post(url, "{\"begin_time\":3000000000,\"end_time\":3000000010,\"cursor\":\"001\"}")).thenReturn(
      "{\"errcode\":0,\"bill_list\":[{\"bill_type\":1,\"out_trade_no\":\"002\","
      + "\"out_refund_no\":\"r\",\"payee_userid\":\"u\"}]}");
    WxCpExternalPayBills last = service.listBills(3000000000L, 3000000010L, null, page.getNextCursor(), null);
    assertNull(last.getNextCursor());
    WxCpExternalPayBills.Bill refund = last.getBillList().get(0);
    assertEquals(refund.getOutTradeNo(), bill.getOutTradeNo());
    assertEquals(refund.getOutRefundNo(), "r");
    assertNull(refund.getTradeState());
    assertNull(refund.getContactInfo());
  }

  @Test
  public void filtersBillsByPayee() throws Exception {
    when(cp.post(HOST + "/cgi-bin/externalpay/get_bill_list",
      "{\"begin_time\":1,\"end_time\":2,\"limit\":1000,\"payee_userid\":\"u\"}")).thenReturn("{\"errcode\":0,\"bill_list\":[]}");
    assertTrue(service.listBills(1, 2, "u", null, 1000).getBillList().isEmpty());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsOversizedBillPage() throws Exception {
    service.listBills(1, 2, null, null, 1001);
  }

  @Test
  public void readsExampleAndDocumentedPaymentLists() throws Exception {
    when(cp.post(HOST + "/cgi-bin/externalpay/get_payment_info", "{\"payment_id\":\"01\"}"))
      .thenReturn("{\"errcode\":0,\"bill_list\":[{\"out_trade_no\":\"001\"},{\"out_trade_no\":\"002\"}]}")
      .thenReturn("{\"errcode\":0,\"out_trade_no_list\":[\"003\"]}");
    WxCpExternalPayPaymentInfo result = service.getPaymentInfo("01");
    assertEquals(result.getBillList().get(0).getOutTradeNo(), "001");
    assertEquals(result.getOutTradeNoList().get(1), "002");
    assertEquals(service.getPaymentInfo("01").getOutTradeNoList().get(0), "003");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresPaymentId() throws Exception {
    service.getPaymentInfo(" ");
  }

  @Test
  public void readsFundFlowsAndRuleGroups() throws Exception {
    when(cp.post(HOST + "/cgi-bin/externalpay/get_fund_flow",
      "{\"begin_time\":1700000000,\"end_time\":1702678400,\"cursor\":\"01\","
      + "\"limit\":200,\"mch_id\":\"002\"}")).thenReturn(
      "{\"errcode\":0,\"next_cursor\":\"02\","
      + "\"fund_flow_list\":[{\"timestamp\":1701000000,\"request_no\":\"001\","
      + "\"transaction_type\":2,\"fund_flow_type\":2,\"transaction_amount\":25,"
      + "\"account_balance\":5000000000,\"out_trade_no\":\"trade\","
      + "\"mch_id\":\"002\",\"operator_userid\":\"u\","
      + "\"group_list\":[{\"group_name\":\"a\"},{\"group_name\":\"b\"}],\"remark\":\"test\"}]}");
    WxCpExternalPayFundFlows result = service.listFundFlows(1700000000, 1702678400, "002", "01", 200);
    assertEquals(result.getNextCursor(), "02");
    WxCpExternalPayFundFlows.Flow flow = result.getFundFlowList().get(0);
    assertEquals(flow.getRequestNo(), "001");
    assertEquals(flow.getTransactionAmount().longValue(), 25L);
    assertEquals(flow.getAccountBalance().longValue(), 5000000000L);
    assertEquals(flow.getOperatorUserId(), "u");
    assertEquals(flow.getGroupList().get(1).getGroupName(), "b");
  }

  @Test
  public void omitsOptionalFundFlowParameters() throws Exception {
    when(cp.post(HOST + "/cgi-bin/externalpay/get_fund_flow",
      "{\"begin_time\":1700000000,\"end_time\":1700000001}")).thenReturn("{\"errcode\":0,\"fund_flow_list\":[]}");
    assertNull(service.listFundFlows(1700000000, 1700000001, null, null, null).getNextCursor());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsOversizedFlowPage() throws Exception {
    service.listFundFlows(1700000000, 1700000001, null, null, 201);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsMoreThan31Days() throws Exception {
    service.listFundFlows(1700000000, 1702678401, null, null, null);
  }
}
