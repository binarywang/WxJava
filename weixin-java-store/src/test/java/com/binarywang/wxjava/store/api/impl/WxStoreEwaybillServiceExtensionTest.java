package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreEwaybillService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.ewaybill.EwaybillServiceResultParam;
import com.binarywang.wxjava.store.bean.ewaybill.EwaybillServiceResultResponse;
import com.binarywang.wxjava.store.bean.ewaybill.EwaybillUpdateCollectionInfoRequest;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 微信小店电子面单物流服务与核验码扩展接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreEwaybillServiceExtensionTest extends WxStoreJsonRequestTestSupport {

  @Test
  public void testGetServiceResultSuccess() throws Exception {
    response = "{"
      + "\"errcode\":0,"
      + "\"errmsg\":\"ok\","
      + "\"service_list\":[{"
      + "\"service_type\":\"device_activation\","
      + "\"service_name\":\"当面激活\","
      + "\"service_value\":\"{\\\"sn\\\":\\\"SN123456\\\"}\","
      + "\"service_status\":1,"
      + "\"service_result\":1,"
      + "\"attach_list\":[{"
      + "\"url\":\"https://mmbiz.qpic.cn/test-attach\","
      + "\"type\":1,"
      + "\"create_time\":1700000000"
      + "}]"
      + "}]"
      + "}";

    EwaybillServiceResultResponse result = service.getEwaybillService().getServiceResult("SF1234567890", "SF");
    verifyPost("/channels/ec/logistics/ewaybill/service/get",
      "{\"waybill_id\":\"SF1234567890\",\"delivery_id\":\"SF\"}");
    Assert.assertNotNull(result);
    Assert.assertTrue(result.isSuccess());
    Assert.assertEquals(result.getServiceList().size(), 1);
    EwaybillServiceResultResponse.ServiceItem item = result.getServiceList().get(0);
    Assert.assertEquals(item.getServiceType(), "device_activation");
    Assert.assertEquals(item.getServiceName(), "当面激活");
    Assert.assertEquals(item.getServiceValue(), "{\"sn\":\"SN123456\"}");
    Assert.assertEquals(item.getServiceStatus(), Integer.valueOf(1));
    Assert.assertEquals(item.getServiceResult(), Integer.valueOf(1));
    Assert.assertEquals(item.getAttachList().size(), 1);
    Assert.assertEquals(item.getAttachList().get(0).getUrl(), "https://mmbiz.qpic.cn/test-attach");
    Assert.assertEquals(item.getAttachList().get(0).getType(), Integer.valueOf(1));
    Assert.assertEquals(item.getAttachList().get(0).getCreateTime(), Long.valueOf(1700000000L));
  }

  @Test
  public void testGetServiceResultToStringAndValidationAndSanitize() throws Exception {
    EwaybillServiceResultParam param = new EwaybillServiceResultParam();
    param.setWaybillId("SF_SECRET_WAYBILL");
    Assert.assertFalse(param.toString().contains("SF_SECRET_WAYBILL"));

    EwaybillServiceResultResponse.ServiceItem item = new EwaybillServiceResultResponse.ServiceItem();
    item.setServiceValue("{\"sn\":\"SECRET_SN_999\"}");
    EwaybillServiceResultResponse.AttachItem attach = new EwaybillServiceResultResponse.AttachItem();
    attach.setUrl("https://mmbiz.qpic.cn/secret-pic");
    Assert.assertFalse(item.toString().contains("SECRET_SN_999"));
    Assert.assertFalse(attach.toString().contains("secret-pic"));

    WxStoreEwaybillService ewaybillService = service.getEwaybillService();
    Assert.assertThrows(IllegalArgumentException.class, () -> ewaybillService.getServiceResult(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> ewaybillService.getServiceResult(" ", "SF"));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Ewaybill.GET_SERVICE_RESULT_URL), any(String.class)))
      .thenThrow(new WxErrorException(WxError.builder()
        .errorCode(40001)
        .errorMsg("error access_token=secret-ewaybill-token")
        .build()));

    WxStoreEwaybillServiceImpl impl = new WxStoreEwaybillServiceImpl(mockService);
    try {
      impl.getServiceResult("SF1234567890", "SF");
      Assert.fail("预期抛出WxErrorException");
    } catch (WxErrorException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-ewaybill-token"));
    }
  }

  @Test
  public void testUpdateCollectionInfoSuccess() throws Exception {
    response = SUCCESS;
    EwaybillUpdateCollectionInfoRequest req = new EwaybillUpdateCollectionInfoRequest();
    req.setWaybillId("SF1435298765123");
    req.setDeliveryId("SF");
    req.setOrderId(3712345678901234567L);
    req.setProductId(1000001234567L);
    req.setSkuId(2000001234567L);
    req.setSnCode("SN20241104123456789");
    req.setImei1Code("867315041234567");
    req.setImei2Code("867315041234568");

    WxStoreBaseResponse result = service.getEwaybillService().updateCollectionInfo(req);
    Assert.assertTrue(result.isSuccess());
    verifyPost("/channels/ec/logistics/ewaybill/collection/update",
      "{\"waybill_id\":\"SF1435298765123\",\"delivery_id\":\"SF\",\"order_id\":3712345678901234567,"
        + "\"product_id\":1000001234567,\"sku_id\":2000001234567,\"sn_code\":\"SN20241104123456789\","
        + "\"imei1_code\":\"867315041234567\",\"imei2_code\":\"867315041234568\"}");
  }

  @Test
  public void testUpdateCollectionInfoToStringAndValidationAndSanitize() throws Exception {
    EwaybillUpdateCollectionInfoRequest req = new EwaybillUpdateCollectionInfoRequest();
    req.setWaybillId("SF_SECRET_1");
    req.setOrderId(3712345678901234567L);
    req.setSnCode("SECRET_SN_CODE");
    req.setImei1Code("SECRET_IMEI1");
    req.setImei2Code("SECRET_IMEI2");
    Assert.assertFalse(req.toString().contains("SF_SECRET_1"));
    Assert.assertFalse(req.toString().contains("SECRET_SN_CODE"));
    Assert.assertFalse(req.toString().contains("SECRET_IMEI1"));
    Assert.assertFalse(req.toString().contains("SECRET_IMEI2"));

    WxStoreEwaybillService ewaybillService = service.getEwaybillService();
    Assert.assertThrows(IllegalArgumentException.class, () -> ewaybillService.updateCollectionInfo(null));

    EwaybillUpdateCollectionInfoRequest missingSn = new EwaybillUpdateCollectionInfoRequest();
    missingSn.setWaybillId("SF123");
    missingSn.setOrderId(3712345678901234567L);
    Assert.assertThrows(IllegalArgumentException.class, () -> ewaybillService.updateCollectionInfo(missingSn));

    EwaybillUpdateCollectionInfoRequest badOrderId = new EwaybillUpdateCollectionInfoRequest();
    badOrderId.setWaybillId("SF123");
    badOrderId.setOrderId(0L);
    badOrderId.setSnCode("SN123");
    Assert.assertThrows(IllegalArgumentException.class, () -> ewaybillService.updateCollectionInfo(badOrderId));

    EwaybillUpdateCollectionInfoRequest badProductId = new EwaybillUpdateCollectionInfoRequest();
    badProductId.setWaybillId("SF123");
    badProductId.setOrderId(3712345678901234567L);
    badProductId.setSnCode("SN123");
    badProductId.setProductId(-1L);
    Assert.assertThrows(IllegalArgumentException.class, () -> ewaybillService.updateCollectionInfo(badProductId));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Ewaybill.UPDATE_COLLECTION_INFO_URL), any(String.class)))
      .thenThrow(new RuntimeException("error access_token=secret-collection-token"));

    WxStoreEwaybillServiceImpl impl = new WxStoreEwaybillServiceImpl(mockService);
    try {
      impl.updateCollectionInfo(req);
      Assert.fail("预期抛出RuntimeException");
    } catch (RuntimeException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-collection-token"));
    }
  }
}
