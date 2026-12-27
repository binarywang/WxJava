package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayQuerySubscribeContractRequest;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayQuerySubscribeContractResponse;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPaySendSubscribePrePaymentRequest;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPaySigParams;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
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
}
