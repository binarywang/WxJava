package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaFreightInsuranceService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.freightinsurance.*;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaFreightInsuranceServiceTest {
  private final WxMaService client = mock(WxMaService.class);
  private final WxMaFreightInsuranceService service = new WxMaFreightInsuranceServiceImpl(client);

  @Test
  public void open() throws Exception {
    when(client.get("https://api.weixin.qq.com/wxa/business/insurance_freight/open",
      null))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.open().getErrcode().intValue(), 0);
  }

  @Test
  public void queryOpen() throws Exception {
    when(client.get("https://api.weixin.qq.com/wxa/business/insurance_freight/query_open",
      null))
      .thenReturn("{\"errcode\":0,\"is_open\":1}");
    assertEquals(service.queryOpen().getIsOpen().intValue(), 1);
  }

  @Test
  public void createOrder() throws Exception {
    WxMaFreightInsuranceCreateOrderRequest request = new WxMaFreightInsuranceCreateOrderRequest()
      .setOpenid("user")
      .setOrderNo("trade")
      .setPayTime(1700000000L)
      .setPayAmount(1800L)
      .setDeliveryNo("parcel")
      .setDeliveryPlace(new WxMaFreightInsuranceCreateOrderRequest.Address()
        .setCity("上海"))
      .setReceiptPlace(new WxMaFreightInsuranceCreateOrderRequest.Address()
        .setCity("广州"))
      .setProductInfo(new WxMaFreightInsuranceCreateOrderRequest.ProductInfo()
        .setOrderPath("pages/detail")
        .setGoodsList(Collections.singletonList(new WxMaFreightInsuranceCreateOrderRequest.ProductInfo.Goods()
          .setName("茶")
          .setUrl("image"))));
    when(client.post("https://api.weixin.qq.com/wxa/business/insurance_freight/createorder",
      "{\"openid\":\"user\",\"order_no\":\"trade\",\"pay_time\":1700000000,\"pay_amount\":1800,"
      + "\"delivery_no\":\"parcel\",\"delivery_place\":{\"city\":\"上海\"},"
      + "\"receipt_place\":{\"city\":\"广州\"},\"product_info\":{\"order_path\":\"pages/detail\","
      + "\"goods_list\":[{\"name\":\"茶\",\"url\":\"image\"}]}}"))
      .thenReturn("{\"errcode\":0,\"policy_no\":\"policy\"}");
    assertEquals(service.createOrder(request).getPolicyNo(), "policy");
  }

  @Test
  public void claim() throws Exception {
    WxMaFreightInsuranceClaimRequest request = new WxMaFreightInsuranceClaimRequest()
      .setOpenid("user")
      .setOrderNo("trade")
      .setRefundDeliveryNo("return")
      .setRefundCompany("SF");
    when(client.post("https://api.weixin.qq.com/wxa/business/insurance_freight/claim",
      "{\"openid\":\"user\",\"order_no\":\"trade\",\"refund_delivery_no\":\"return\","
      + "\"refund_company\":\"SF\"}"))
      .thenReturn("{\"errcode\":0,\"report_no\":\"claim\"}");
    assertEquals(service.claim(request).getReportNo(), "claim");
  }

  @Test
  public void createChargeId() throws Exception {
    WxMaFreightInsuranceCreateChargeIdRequest request = new WxMaFreightInsuranceCreateChargeIdRequest()
      .setQuota(10000L);
    when(client.post("https://api.weixin.qq.com/wxa/business/insurance_freight/createchargeid",
      "{\"quota\":10000}"))
      .thenReturn("{\"errcode\":0,\"order_id\":9007199254740993}");
    assertEquals(service.createChargeId(request).getOrderId().longValue(), 9007199254740993L);
  }

  @Test
  public void applyPay() throws Exception {
    WxMaFreightInsuranceApplyPayRequest request = new WxMaFreightInsuranceApplyPayRequest()
      .setOrderId(9007199254740993L);
    when(client.post("https://api.weixin.qq.com/wxa/business/insurance_freight/applypay",
      "{\"order_id\":9007199254740993}"))
      .thenReturn("{\"errcode\":0,\"pay_url\":\"pay\"}");
    assertEquals(service.applyPay(request).getPayUrl(), "pay");
  }

  @Test
  public void getPayOrderList() throws Exception {
    WxMaFreightInsuranceGetPayOrderListRequest request = new WxMaFreightInsuranceGetPayOrderListRequest()
      .setStatusList(Collections.singletonList(1))
      .setOffset(0)
      .setLimit(10);
    when(client.post("https://api.weixin.qq.com/wxa/business/insurance_freight/getpayorderlist",
      "{\"status_list\":[1],\"offset\":0,\"limit\":10}"))
      .thenReturn("{\"errcode\":0,\"list\":[{\"order_id\":9007199254740993,\"can_refund\":true},"
        + "{\"can_refund\":false},{\"can_refund\":1},{\"can_refund\":0}]}");
    WxMaFreightInsuranceGetPayOrderListResponse result = service.getPayOrderList(request);
    assertEquals(result.getList().get(0).getOrderId().longValue(), 9007199254740993L);
    assertEquals(result.getList().get(0).getCanRefund().intValue(), 1);
    assertEquals(result.getList().get(1).getCanRefund().intValue(), 0);
    assertEquals(result.getList().get(2).getCanRefund().intValue(), 1);
    assertEquals(result.getList().get(3).getCanRefund().intValue(), 0);
  }

  @Test
  public void refundPremium() throws Exception {
    when(client.post("https://api.weixin.qq.com/wxa/business/insurance_freight/refund",
      "{}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.refundPremium().getErrcode().intValue(), 0);
  }

  @Test
  public void getSummary() throws Exception {
    WxMaFreightInsuranceGetSummaryRequest request = new WxMaFreightInsuranceGetSummaryRequest()
      .setBeginTime(100L)
      .setEndTime(200L);
    when(client.post("https://api.weixin.qq.com/wxa/business/insurance_freight/getsummary",
      "{\"begin_time\":100,\"end_time\":200}"))
      .thenReturn("{\"errcode\":0,\"need_close\":true}");
    assertEquals(service.getSummary(request).getNeedClose().booleanValue(), true);
  }

  @Test
  public void getOrderList() throws Exception {
    WxMaFreightInsuranceGetOrderListRequest request = new WxMaFreightInsuranceGetOrderListRequest()
      .setOrderNo("trade")
      .setStatusList(Collections.singletonList(1))
      .setOffset(0)
      .setLimit(5);
    when(client.post("https://api.weixin.qq.com/wxa/business/insurance_freight/getorderlist",
      "{\"order_no\":\"trade\",\"status_list\":[1],\"offset\":0,\"limit\":5}"))
      .thenReturn("{\"errcode\":0,\"list\":[{\"estimate_amount\":100,\"insurance_end_date\":\"2026-01-01 12:00:00\"}]}");
    WxMaFreightInsuranceGetOrderListResponse.Item item = service.getOrderList(request).getList().get(0);
    assertEquals(item.getEstimateAmount().longValue(), 100L);
    assertEquals(item.getInsuranceEndDate(), "2026-01-01 12:00:00");
  }

  @Test
  public void updateNotifyFunds() throws Exception {
    WxMaFreightInsuranceUpdateNotifyFundsRequest request = new WxMaFreightInsuranceUpdateNotifyFundsRequest()
      .setNotifyFunds(0L);
    when(client.post("https://api.weixin.qq.com/wxa/business/insurance_freight/update_notify_funds",
      "{\"notify_funds\":0}"))
      .thenReturn("{\"errcode\":0}");
    assertEquals(service.updateNotifyFunds(request).getErrcode().intValue(), 0);
  }
}
