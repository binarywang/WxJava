package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaXPayService;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayQueryOrderIdByIosOrderRequest;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayQueryOrderIdByIosOrderResponse;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPaySigParams;
import org.testng.annotations.Test;

import static org.mockito.Answers.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

public class WxMaXPayIosOrderQueryTest {
  private static final String SIGNED_URL = "https://api.weixin.qq.com/xpay/query_order_id_by_ios_order?pay_sig="
    + "3bbc63d91186da2203da55fb849c3764d0e19b4461c35c8889c13579536bd540";
  private static final String BODY = "{\"ios_order_id\":\"FAKE_IOS_ORDER\"}";
  private static final WxMaXPaySigParams SIG_PARAMS = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
  private static final WxMaXPayQueryOrderIdByIosOrderRequest REQUEST =
    WxMaXPayQueryOrderIdByIosOrderRequest.builder().iosOrderId("FAKE_IOS_ORDER").build();

  @Test
  public void signsExactJsonAndParsesOrderDetails() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(SIGNED_URL, BODY)).thenReturn(
      "{\"errcode\":0,\"order_info_list\":[{"
        + "\"out_trade_no\":\"FAKE_TRADE\",\"transaction_id\":\"FAKE_TRANSACTION\","
        + "\"original_transaction_id\":\"FAKE_ORIGINAL_TRANSACTION\","
        + "\"paid_time\":\"2200000000\",\"paid_fee\":\"600\",\"paid_currency\":\"CNY\"},"
        + "{\"web_order_line_item_id\":\"FAKE_SUBSCRIPTION_PAYMENT\"}]}");

    WxMaXPayQueryOrderIdByIosOrderResponse response = new WxMaXPayServiceImpl(service)
      .queryOrderIdByIosOrder(REQUEST, SIG_PARAMS);

    verify(service).post(SIGNED_URL, BODY);
    assertEquals(response.getOrderInfoList().size(), 2);
    WxMaXPayQueryOrderIdByIosOrderResponse.OrderInfo order = response.getOrderInfoList().get(0);
    assertEquals(order.getOutTradeNo(), "FAKE_TRADE");
    assertEquals(order.getTransactionId(), "FAKE_TRANSACTION");
    assertEquals(order.getOriginalTransactionId(), "FAKE_ORIGINAL_TRANSACTION");
    assertNull(order.getWebOrderLineItemId());
    assertEquals(order.getPaidTime(), "2200000000");
    assertEquals(order.getPaidFee(), "600");
    assertEquals(order.getPaidCurrency(), "CNY");
    assertEquals(response.getOrderInfoList().get(1).getWebOrderLineItemId(), "FAKE_SUBSCRIPTION_PAYMENT");
  }

  @Test
  public void preservesEmptyOrderList() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(SIGNED_URL, BODY)).thenReturn("{\"errcode\":0,\"order_info_list\":[]}");
    assertTrue(new WxMaXPayServiceImpl(service).queryOrderIdByIosOrder(REQUEST, SIG_PARAMS).getOrderInfoList().isEmpty());
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void legacyImplementationInheritsUnsupportedQuery() throws Exception {
    WxMaXPayService legacyService = mock(WxMaXPayService.class, CALLS_REAL_METHODS);
    legacyService.queryOrderIdByIosOrder(REQUEST, SIG_PARAMS);
  }
}
