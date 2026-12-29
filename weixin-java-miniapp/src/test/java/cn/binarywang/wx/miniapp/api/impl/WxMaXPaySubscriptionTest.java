package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayCancelSubscribeContractRequest;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayQuerySubscribeContractRequest;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayQuerySubscribeContractResponse;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPaySendSubscribePrePaymentRequest;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPaySigParams;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPaySubmitSubscribePayOrderRequest;
import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxMaXPaySubscriptionTest {

  @Test
  public void queriesContractWithOriginalMerchantCode() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    String uri = "https://api.weixin.qq.com/xpay/query_subscribe_contract?pay_sig="
      + "1e603f7a25032704eb55a07d35c1d12929805f8f9ba91567ebb17621d43265e8";
    String body = "{\"openid\":\"user\",\"product_id\":\"product\",\"out_contract_code\":\"contract\"}";
    WxMaXPayQuerySubscribeContractRequest request = WxMaXPayQuerySubscribeContractRequest.builder()
      .openId("user").productId("product").outContractCode("contract").build();
    when(service.post(uri, body)).thenReturn("{\"errcode\":0,\"authorization_state\":\"TERMINATED\"}")
      .thenReturn("{\"errcode\":40097,\"errmsg\":\"private-order\"}");
    WxMaXPayQuerySubscribeContractResponse result =
      new WxMaXPayServiceImpl(service).querySubscribeContract(request, params);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(uri));
    assertEquals(result.getAuthorizationState(), "TERMINATED");
    try {
      new WxMaXPayServiceImpl(service).querySubscribeContract(request, params);
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("private-order"));
      assertFalse(e.getMessage().contains("pay_sig"));
    }
  }

  @Test
  public void notifiesTheContractBeforePayment() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    String uri = "https://api.weixin.qq.com/xpay/send_subscribe_pre_payment?pay_sig="
      + "6e5f4e8449e604f999137e6f9603ffe8773107c41aff762a8a7b99b61c45e9f3";
    String body = "{\"openid\":\"user\",\"deduct_price\":200,\"product_id\":\"product\",\"out_contract_code\":\"contract\"}";
    WxMaXPaySendSubscribePrePaymentRequest request = WxMaXPaySendSubscribePrePaymentRequest.builder()
      .openId("user").deductPrice(200L).productId("product").outContractCode("contract").build();
    when(service.post(uri, body)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .thenReturn("{\"errcode\":40097,\"errmsg\":\"private-order\"}");
    WxMaBaseResponse result =
      new WxMaXPayServiceImpl(service).sendSubscribePrePayment(request, params);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(uri));
    assertEquals(result.getErrcode().intValue(), 0);
    try {
      new WxMaXPayServiceImpl(service).sendSubscribePrePayment(request, params);
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("private-order"));
      assertFalse(e.getMessage().contains("pay_sig"));
    }
  }

  @Test
  public void submitsCentsAndPreservesMerchantAttachment() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    String uri = "https://api.weixin.qq.com/xpay/submit_subscribe_pay_order?pay_sig="
      + "404d1afc9668dc9869863ec96ffa63d4f3785202397272020faf55110fde9360";
    String body = "{\"openid\":\"user\",\"offer_id\":\"offer\",\"buy_quantity\":1,\"env\":0,\"currency_type\":\"CNY\","
      + "\"product_id\":\"product\",\"deduct_price\":200,\"order_id\":\"order-123\",\"attach\":\"测试&1\"}";
    WxMaXPaySubmitSubscribePayOrderRequest request = WxMaXPaySubmitSubscribePayOrderRequest.builder()
      .openId("user").offerId("offer").buyQuantity(1).env(0).currencyType("CNY").productId("product")
      .deductPrice(200L).orderId("order-123").attach("测试&1").build();
    when(service.post(uri, body)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .thenReturn("{\"errcode\":40097,\"errmsg\":\"private-order\"}");
    WxMaBaseResponse result =
      new WxMaXPayServiceImpl(service).submitSubscribePayOrder(request, params);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(uri));
    assertEquals(result.getErrcode().intValue(), 0);
    try {
      new WxMaXPayServiceImpl(service).submitSubscribePayOrder(request, params);
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("private-order"));
      assertFalse(e.getMessage().contains("pay_sig"));
    }
  }

  @Test
  public void cancelsSpecifiedContractAndSendsReason() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    String uri = "https://api.weixin.qq.com/xpay/cancel_subscribe_contract?pay_sig="
      + "59608644defc0c088a8f5624d897967a2a5f5244dc41544b01203e5bca4eb729";
    String body = "{\"openid\":\"user\",\"termination_reason\":\"停止续订\",\"product_id\":\"product\","
      + "\"out_contract_code\":\"contract\"}";
    WxMaXPayCancelSubscribeContractRequest request = WxMaXPayCancelSubscribeContractRequest.builder()
      .openId("user").terminationReason("停止续订").productId("product").outContractCode("contract").build();
    when(service.post(uri, body)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .thenReturn("{\"errcode\":40097,\"errmsg\":\"private-order\"}");
    WxMaBaseResponse result =
      new WxMaXPayServiceImpl(service).cancelSubscribeContract(request, params);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(uri));
    assertEquals(result.getErrcode().intValue(), 0);
    try {
      new WxMaXPayServiceImpl(service).cancelSubscribeContract(request, params);
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("private-order"));
      assertFalse(e.getMessage().contains("pay_sig"));
    }
  }

  @Test
  public void queriesAppleSubscribeContractAndParsesInfo() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    WxMaXPayQuerySubscribeContractRequest request = WxMaXPayQuerySubscribeContractRequest.builder()
      .mode(WxMaConstants.XPaySubscribeMode.APPLE)
      .openId("user-apple")
      .productId("subscription_vip_monthly")
      .build();
    String body = "{\"mode\":\"apple\",\"openid\":\"user-apple\",\"product_id\":\"subscription_vip_monthly\"}";
    String url = "https://api.weixin.qq.com/xpay/query_subscribe_contract?pay_sig="
      + params.calcPaySig("https://api.weixin.qq.com/xpay/query_subscribe_contract", body);
    String responseJson = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\",\"authorization_state\":\"SIGNED\","
      + "\"apple_subscription_info\":{"
      + "\"original_transaction_id\":\"2000001147426510\","
      + "\"auto_renew_status\":1,"
      + "\"recent_subscription_start_date\":1775226065000,"
      + "\"renewal_date\":1775226245000"
      + "}}";
    when(service.post(url, body)).thenReturn(responseJson);

    WxMaXPayQuerySubscribeContractResponse result =
      new WxMaXPayServiceImpl(service).querySubscribeContract(request, params);
    assertEquals(result.getAuthorizationState(), "SIGNED");
    assertNotNull(result.getAppleSubscriptionInfo());
    assertEquals(result.getAppleSubscriptionInfo().getOriginalTransactionId(), "2000001147426510");
    assertEquals(result.getAppleSubscriptionInfo().getAutoRenewStatus().intValue(), 1);
    assertEquals(result.getAppleSubscriptionInfo().getRecentSubscriptionStartDate().longValue(), 1775226065000L);
    assertEquals(result.getAppleSubscriptionInfo().getRenewalDate().longValue(), 1775226245000L);
  }
}
