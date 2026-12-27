package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayDownloadIosSettlementBillRequest;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayDownloadIosSettlementBillResponse;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayQueryDownloadOrderRequest;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayQueryDownloadOrderResponse;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPaySigParams;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayStartDownloadBillOrderRequest;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayStartDownloadBillOrderResponse;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayStartDownloadOrderRequest;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayStartDownloadOrderResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxMaXPayDownloadTest {

  @Test
  public void startsOrderDownloadUsingBooleanFilter() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    String uri = "https://api.weixin.qq.com/xpay/start_download_order?pay_sig="
      + "4476eab12bc6dc6cd55fe5fff162915cd6e515067f0429022c575b3873f05749";
    String body = "{\"begin_ds\":20260420,\"end_ds\":20260421,\"order_type\":2,\"order_info\":\"test-1\","
      + "\"is_provided\":false,\"env\":0,\"pay_channel\":1}";
    WxMaXPayStartDownloadOrderRequest request = WxMaXPayStartDownloadOrderRequest.builder()
      .beginDs(20260420).endDs(20260421).orderType(2).orderInfo("test-1").isProvided(false).env(0)
      .payChannel(1).build();
    when(service.post(uri, body)).thenReturn("{\"errcode\":0,\"task_id\":\"task\"}")
      .thenReturn("{\"errcode\":40097,\"errmsg\":\"private-order\"}");
    WxMaXPayStartDownloadOrderResponse result =
      new WxMaXPayServiceImpl(service).startDownloadOrder(request, params);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(uri));
    assertEquals(result.getTaskId(), "task");
    try {
      new WxMaXPayServiceImpl(service).startDownloadOrder(request, params);
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("private-order"));
      assertFalse(e.getMessage().contains("pay_sig"));
    }
  }

  @Test
  public void includesRefundStatusWithoutDeliveryFilter() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    String uri = "https://api.weixin.qq.com/xpay/start_download_order?pay_sig="
      + "8da8a718c80c2a1722f107522d9e5cf6d5b1a3590282723dfc953c8245caa1de";
    String body = "{\"begin_ds\":20260420,\"end_ds\":20260420,\"order_type\":4,\"refund_status\":2,\"env\":1,"
      + "\"pay_channel\":2}";
    WxMaXPayStartDownloadOrderRequest request = WxMaXPayStartDownloadOrderRequest.builder()
      .beginDs(20260420).endDs(20260420).orderType(4).refundStatus(2).env(1).payChannel(2).build();
    when(service.post(uri, body)).thenReturn("{\"errcode\":0,\"task_id\":\"refund\"}");
    WxMaXPayStartDownloadOrderResponse result =
      new WxMaXPayServiceImpl(service).startDownloadOrder(request, params);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(uri));
    assertEquals(result.getTaskId(), "refund");
  }

  @Test
  public void queriesSuccessfulTaskWithLongExpiry() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    String uri = "https://api.weixin.qq.com/xpay/query_download_order?pay_sig="
      + "f3bd219edda2375aaf947a98b90605b4509db5475b42dda316054f4a3b73a70e";
    String body = "{\"task_id\":\"task\",\"env\":0}";
    WxMaXPayQueryDownloadOrderRequest request = WxMaXPayQueryDownloadOrderRequest.builder().taskId("task")
      .env(0).build();
    when(service.post(uri, body)).thenReturn("{\"errcode\":0,\"task_id\":\"task\",\"status\":2,\"download_url\":\"https://download.example/bill\","
      + "\"expire_at\":3000000000}")
      .thenReturn("{\"errcode\":40097,\"errmsg\":\"private-order\"}");
    WxMaXPayQueryDownloadOrderResponse result =
      new WxMaXPayServiceImpl(service).queryDownloadOrder(request, params);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(uri));
    assertEquals(result.getStatus().intValue(), 2);
    assertEquals(result.getDownloadUrl(), "https://download.example/bill");
    assertEquals(result.getExpireAt().longValue(), 3000000000L);
    try {
      new WxMaXPayServiceImpl(service).queryDownloadOrder(request, params);
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("private-order"));
      assertFalse(e.getMessage().contains("pay_sig"));
    }
  }

  @Test
  public void allowsPendingTaskWithoutUrl() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    String uri = "https://api.weixin.qq.com/xpay/query_download_order?pay_sig="
      + "b7388fad0f2dc3baec26922747b80b5e7c87660b069beaca9e19632ff223fb64";
    String body = "{\"task_id\":\"bill\",\"env\":1}";
    WxMaXPayQueryDownloadOrderRequest request = WxMaXPayQueryDownloadOrderRequest.builder().taskId("bill")
      .env(1).build();
    when(service.post(uri, body)).thenReturn("{\"errcode\":0,\"task_id\":\"bill\",\"status\":1}");
    WxMaXPayQueryDownloadOrderResponse result =
      new WxMaXPayServiceImpl(service).queryDownloadOrder(request, params);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(uri));
    assertEquals(result.getStatus().intValue(), 1);
    assertNull(result.getDownloadUrl());
    assertNull(result.getExpireAt());
  }

  @Test
  public void readsIosSettlementMonthsAndLinks() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    String uri = "https://api.weixin.qq.com/xpay/download_ios_settlement_bill?pay_sig="
      + "cbdaff11e53c1914a4425f9542ad97119d46a09b3b433c8f745b73c567475048";
    String body = "{\"start_month\":\"202601\",\"end_month\":\"202602\"}";
    WxMaXPayDownloadIosSettlementBillRequest request = WxMaXPayDownloadIosSettlementBillRequest.builder()
      .startMonth("202601").endMonth("202602").build();
    when(service.post(uri, body)).thenReturn("{\"errcode\":0,\"bill_list\":[{\"month\":\"202601\",\"bill_url\":\"https://download.example/jan\"},"
      + "{\"month\":\"202602\",\"bill_url\":\"https://download.example/feb\"}]}")
      .thenReturn("{\"errcode\":40097,\"errmsg\":\"private-order\"}");
    WxMaXPayDownloadIosSettlementBillResponse result =
      new WxMaXPayServiceImpl(service).downloadIosSettlementBill(request, params);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(uri));
    assertEquals(result.getBillList().size(), 2);
    assertEquals(result.getBillList().get(0).getMonth(), "202601");
    assertEquals(result.getBillList().get(1).getBillUrl(), "https://download.example/feb");
    try {
      new WxMaXPayServiceImpl(service).downloadIosSettlementBill(request, params);
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("private-order"));
      assertFalse(e.getMessage().contains("pay_sig"));
    }
  }

  @Test
  public void startsBillDownloadWithoutOptionalMerchantOrEnv() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    String uri = "https://api.weixin.qq.com/xpay/start_download_bill_order?pay_sig="
      + "4e42ca46e83a96f011cd76257c7596897f4c81d0b957eddf21337be46ec2dae2";
    String body = "{\"bill_date\":20261130}";
    WxMaXPayStartDownloadBillOrderRequest request = WxMaXPayStartDownloadBillOrderRequest.builder()
      .billDate(20261130).build();
    when(service.post(uri, body)).thenReturn("{\"errcode\":0,\"task_id\":\"bill\"}")
      .thenReturn("{\"errcode\":40097,\"errmsg\":\"private-order\"}");
    WxMaXPayStartDownloadBillOrderResponse result =
      new WxMaXPayServiceImpl(service).startDownloadBillOrder(request, params);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(uri));
    assertEquals(result.getTaskId(), "bill");
    try {
      new WxMaXPayServiceImpl(service).startDownloadBillOrder(request, params);
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("private-order"));
      assertFalse(e.getMessage().contains("pay_sig"));
    }
  }

  @Test
  public void startsBillDownloadForSubMerchant() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaXPaySigParams params = WxMaXPaySigParams.builder().appKey("FAKE_XPAY_APP_KEY").build();
    String uri = "https://api.weixin.qq.com/xpay/start_download_bill_order?pay_sig="
      + "a4a34da7c2b12d20f234e084b0710642c6f95fc2caaa5722780eea5bcb8c08b9";
    String body = "{\"bill_date\":20261130,\"sub_offer_id\":\"sub\",\"env\":1}";
    WxMaXPayStartDownloadBillOrderRequest request = WxMaXPayStartDownloadBillOrderRequest.builder()
      .billDate(20261130).subOfferId("sub").env(1).build();
    when(service.post(uri, body)).thenReturn("{\"errcode\":0,\"task_id\":\"sub-bill\"}");
    WxMaXPayStartDownloadBillOrderResponse result =
      new WxMaXPayServiceImpl(service).startDownloadBillOrder(request, params);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(uri));
    assertEquals(result.getTaskId(), "sub-bill");
  }
}
