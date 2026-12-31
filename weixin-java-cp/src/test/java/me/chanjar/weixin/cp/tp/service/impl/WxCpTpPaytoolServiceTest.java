package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolCloseOrderRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolInvoiceListRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolInvoiceListResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolMarkInvoiceStatusRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOpenOrderRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOpenOrderResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderDetailRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderDetailResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderListRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderListResult;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.constant.WxCpTpConsts;
import me.chanjar.weixin.cp.tp.service.WxCpTpOrderService;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Collections;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_CLOSE_ORDER;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_GET_INVOICE_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_GET_ORDER_DETAIL;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_GET_ORDER_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_MARK_INVOICE_STATUS;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_OPEN_ORDER;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 第三方应用收银台收款工具、发票管理与取消订单回调单元测试.
 */
public class WxCpTpPaytoolServiceTest {

  private WxCpTpServiceApacheHttpClientImpl tpService;
  private WxCpTpConfigStorage configStorage;
  private WxCpTpOrderService orderService;

  @BeforeMethod
  public void setUp() throws WxErrorException {
    tpService = Mockito.mock(WxCpTpServiceApacheHttpClientImpl.class);
    configStorage = new WxCpTpDefaultConfigImpl();
    Mockito.when(tpService.getWxCpTpConfigStorage()).thenReturn(configStorage);
    Mockito.when(tpService.getWxCpProviderToken()).thenReturn("provider_tok");
    orderService = new WxCpTpOrderServiceImpl(tpService);
  }

  private String url(String path) {
    return configStorage.getApiUrl(path) + "?provider_access_token=provider_tok";
  }

  @Test
  public void testPaytoolOrdersAndInvoices() throws WxErrorException {
    WxCpTpPaytoolOpenOrderRequest openReq = new WxCpTpPaytoolOpenOrderRequest()
      .setBusinessType(1)
      .setCustomCorpId("wx979abee1572365f9")
      .setPayType(0)
      .setNonceStr("nonce1")
      .setTs(1548302135L)
      .setSig("SECRET_SIG")
      .setProductList(new WxCpTpPaytoolOpenOrderRequest.ProductList()
        .setThirdApp(new WxCpTpPaytoolOpenOrderRequest.ThirdApp()
          .setOrderType(0)
          .setBuyInfoList(Collections.singletonList(new WxCpTpPaytoolOpenOrderRequest.ThirdAppBuyInfo()
            .setSuiteId("wx63bea8582b858ee7")
            .setEditionId("sp7fd5170a8e807a44")
            .setDurationDays(365)
            .setUserCount(10))))
        .setCustomizedApp(new WxCpTpPaytoolOpenOrderRequest.CustomizedApp()
          .setOrderType(0)
          .setBuyInfoList(Collections.singletonList(new WxCpTpPaytoolOpenOrderRequest.CustomizedAppBuyInfo()
            .setSuiteId("wx63bea8582b858ee8")
            .setDurationDays(365)
            .setUserCount(100)
            .setTotalPrice(5000000000L)))));
    Assert.assertFalse(openReq.toString().contains("SECRET_SIG"));
    Assert.assertTrue(openReq.toJson().contains("\"total_price\":5000000000"));

    Mockito.when(tpService.post(eq(url(PAYTOOL_OPEN_ORDER)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"order_id\":\"N001\",\"order_url\":\"https://pay/SECRET_URL\",\"origin_price\":1000,\"paid_price\":900}");
    WxCpTpPaytoolOpenOrderResult openResp = orderService.openPaytoolOrder(openReq);
    Assert.assertEquals(openResp.getOrderId(), "N001");
    Assert.assertEquals(openResp.getPaidPrice(), Long.valueOf(900L));
    Assert.assertFalse(openResp.toString().contains("SECRET_URL"));

    WxCpTpPaytoolCloseOrderRequest closeReq = new WxCpTpPaytoolCloseOrderRequest()
      .setOrderId("N001").setNonceStr("n2").setTs(1548302135L).setSig("SECRET_SIG_2");
    Assert.assertFalse(closeReq.toString().contains("SECRET_SIG_2"));
    Mockito.when(tpService.post(eq(url(PAYTOOL_CLOSE_ORDER)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    Assert.assertTrue(orderService.closePaytoolOrder(closeReq).success());

    WxCpTpPaytoolOrderListRequest listReq = new WxCpTpPaytoolOrderListRequest()
      .setBusinessType(1).setLimit(20).setNonceStr("n3").setTs(1548302135L).setSig("SECRET_SIG_3");
    Mockito.when(tpService.post(eq(url(PAYTOOL_GET_ORDER_LIST)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"has_more\":0,\"pay_order_list\":[{\"order_id\":\"N001\",\"order_status\":2,\"paid_price\":900}]}");
    WxCpTpPaytoolOrderListResult listResp = orderService.getPaytoolOrderList(listReq);
    Assert.assertEquals(listResp.getPayOrderList().get(0).getOrderId(), "N001");

    WxCpTpPaytoolOrderDetailRequest detailReq = new WxCpTpPaytoolOrderDetailRequest()
      .setOrderId("N001").setNonceStr("n4").setTs(1548302135L).setSig("SECRET_SIG_4");
    Mockito.when(tpService.post(eq(url(PAYTOOL_GET_ORDER_DETAIL)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"pay_order\":{\"order_id\":\"N001\",\"channel_order_id\":\"SECRET_CH_ID\",\"business_type\":1}}");
    WxCpTpPaytoolOrderDetailResult detailResp = orderService.getPaytoolOrderDetail(detailReq);
    Assert.assertEquals(detailResp.getPayOrder().getOrderId(), "N001");
    Assert.assertFalse(detailResp.getPayOrder().toString().contains("SECRET_CH_ID"));

    Mockito.when(tpService.post(eq(url(PAYTOOL_GET_INVOICE_LIST)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"has_more\":0,\"invoice_list\":[{\"order_id\":\"N001\","
        + "\"tax_number\":\"SECRET_TAX\",\"contact_tel\":\"13800001111\",\"bank_account_number\":\"6222021234567890\"}]}");
    WxCpTpPaytoolInvoiceListResult invoiceResp = orderService.getPaytoolInvoiceList(new WxCpTpPaytoolInvoiceListRequest().setLimit(50));
    Assert.assertEquals(invoiceResp.getInvoiceList().get(0).getOrderId(), "N001");
    String invStr = invoiceResp.getInvoiceList().get(0).toString();
    Assert.assertFalse(invStr.contains("SECRET_TAX"));
    Assert.assertFalse(invStr.contains("13800001111"));
    Assert.assertFalse(invStr.contains("6222021234567890"));

    Mockito.when(tpService.post(eq(url(PAYTOOL_MARK_INVOICE_STATUS)), anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxCpBaseResp markResp = orderService.markPaytoolInvoiceStatus(new WxCpTpPaytoolMarkInvoiceStatusRequest()
      .setOrderId("N001").setOperUserId("u1").setInvoiceStatus(2).setInvoiceNote("已开电子发票"));
    Assert.assertTrue(markResp.success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidOpenOrder() throws WxErrorException {
    orderService.openPaytoolOrder(new WxCpTpPaytoolOpenOrderRequest());
  }

  @Test
  public void testCancelOrderCallbackXml() {
    String xml = "<xml>\n" +
      "  <SuiteId><![CDATA[ww4asffe99e54c0aaa]]></SuiteId>\n" +
      "  <PaidCorpId><![CDATA[wxf8b4f85f3a794aaa]]></PaidCorpId>\n" +
      "  <InfoType><![CDATA[cancel_order]]></InfoType>\n" +
      "  <TimeStamp>1403610513</TimeStamp>\n" +
      "  <OrderId><![CDATA[ORDERID_CANCEL_1]]></OrderId>\n" +
      "</xml>";
    WxCpTpXmlMessage msg = WxCpTpXmlMessage.fromXml(xml);
    Assert.assertEquals(msg.getInfoType(), WxCpTpConsts.InfoType.CANCEL_ORDER);
    Assert.assertEquals(msg.getPaidCorpId(), "wxf8b4f85f3a794aaa");
    Assert.assertEquals(msg.getOrderId(), "ORDERID_CANCEL_1");
  }
}
