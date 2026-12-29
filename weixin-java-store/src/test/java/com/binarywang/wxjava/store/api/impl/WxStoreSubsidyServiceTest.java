package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreSubsidyService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.subsidy.SubsidyInvoicingInfoResponse;
import com.binarywang.wxjava.store.bean.subsidy.SubsidyUploadInvoiceFileResponse;
import com.binarywang.wxjava.store.bean.subsidy.SubsidyUploadInvoiceInfoRequest;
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
 * 微信小店国补管理发票接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreSubsidyServiceTest extends WxStoreJsonRequestTestSupport {

  @Test
  public void testQueryInvoicingInfoSuccessAndAlias() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"data\":{"
      + "\"name\":\"张三\","
      + "\"tax_no\":\"51072219950224533X\","
      + "\"payment_amount\":16000,"
      + "\"subsidy_amount\":4000,"
      + "\"invoice_tatal_amount\":20000,"
      + "\"bar_code\":\"6901234567890\","
      + "\"sn_code\":\"SN001\","
      + "\"imei1\":\"860001\","
      + "\"imei2\":\"860002\","
      + "\"transaction_id\":\"4200001234\","
      + "\"is_invoice_uploaded\":true,"
      + "\"efficiency\":\"一级\","
      + "\"goods_model\":\"M1\","
      + "\"goods_name\":\"测试手机\","
      + "\"brand_name\":\"品牌X\","
      + "\"buyer_phone\":\"13800009999\","
      + "\"give_profit_amount\":500"
      + "}"
      + "}";

    SubsidyInvoicingInfoResponse res = service.getSubsidyService().queryInvoicingInfo("3729036406050654720");
    verifyPost("/channels/ec/subsidy/query_invoicing_info", "{\"order_id\":\"3729036406050654720\"}");

    Assert.assertTrue(res.isSuccess());
    SubsidyInvoicingInfoResponse.InvoicingData data = res.getData();
    Assert.assertNotNull(data);
    Assert.assertEquals(data.getName(), "张三");
    Assert.assertEquals(data.getTaxNo(), "51072219950224533X");
    Assert.assertEquals(data.getInvoiceTotalAmount(), Long.valueOf(20000L));
    Assert.assertEquals(data.getBuyerPhone(), "13800009999");
    Assert.assertEquals(data.getGiveProfitAmount(), Long.valueOf(500L));
    Assert.assertEquals(data.getTransactionId(), "4200001234");
    Assert.assertEquals(data.getIsInvoiceUploaded(), Boolean.TRUE);
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testQueryInvoicingInfoToStringValidationAndSanitize() throws Exception {
    SubsidyInvoicingInfoResponse.InvoicingData data = new SubsidyInvoicingInfoResponse.InvoicingData();
    data.setName("张三");
    data.setTaxNo("51072219950224533X");
    data.setBuyerPhone("13800009999");
    data.setSnCode("SECRET_SN");
    Assert.assertFalse(data.toString().contains("51072219950224533X"));
    Assert.assertFalse(data.toString().contains("13800009999"));
    Assert.assertFalse(data.toString().contains("SECRET_SN"));

    WxStoreSubsidyService subsidyService = service.getSubsidyService();
    Assert.assertThrows(IllegalArgumentException.class, () -> subsidyService.queryInvoicingInfo(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> subsidyService.queryInvoicingInfo(" "));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.postSensitive(any(String.class), any(String.class), any(Class.class))).thenCallRealMethod();
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Subsidy.QUERY_INVOICING_INFO_URL), any(String.class)))
      .thenThrow(new WxErrorException(WxError.builder()
        .errorCode(40001)
        .errorMsg("fail access_token=secret-subsidy-tok")
        .build()));

    WxStoreSubsidyServiceImpl impl = new WxStoreSubsidyServiceImpl(mockService);
    try {
      impl.queryInvoicingInfo("3729036406050654720");
      Assert.fail("预期抛出WxErrorException");
    } catch (WxErrorException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-subsidy-tok"));
    }
  }

  @Test
  public void testUploadInvoiceInfoSuccessToStringAndValidation() throws Exception {
    response = SUCCESS;
    SubsidyUploadInvoiceInfoRequest req = buildValidInvoiceInfoRequest();

    WxStoreBaseResponse res = service.getSubsidyService().uploadInvoiceInfo(req);
    Assert.assertTrue(res.isSuccess());
    verifyPost("/channels/ec/subsidy/upload_invoice_info",
      "{\"order_id\":\"3729018433211599360\",\"invoice_code\":\"10000000000\","
        + "\"invoice_no\":\"20000000000\",\"invoice_date\":1753186232,"
        + "\"invoice_media_id\":\"MEDIA_SUBSIDY_01\",\"invoice_type\":\"10\","
        + "\"invoice_check_code\":\"07718630802331862941\",\"invoice_total_amount\":1000,"
        + "\"invoice_tax_amount\":100,\"sales_enterprise_name\":\"销售企业名称\","
        + "\"tax_payer\":\"5311000006963655XX\",\"num\":1,\"service_name\":\"笔记本\","
        + "\"invoice_goods_model\":\"规格型号\"}");

    Assert.assertFalse(req.toString().contains("5311000006963655XX"));
    Assert.assertFalse(req.toString().contains("20000000000"));

    WxStoreSubsidyService subsidyService = service.getSubsidyService();
    Assert.assertThrows(IllegalArgumentException.class, () -> subsidyService.uploadInvoiceInfo(null));

    SubsidyUploadInvoiceInfoRequest missingCheckCode = buildValidInvoiceInfoRequest();
    missingCheckCode.setInvoiceCheckCode(" ");
    Assert.assertThrows(IllegalArgumentException.class, () -> subsidyService.uploadInvoiceInfo(missingCheckCode));

    SubsidyUploadInvoiceInfoRequest missingInvoiceCode = buildValidInvoiceInfoRequest();
    missingInvoiceCode.setInvoiceType("01");
    missingInvoiceCode.setInvoiceCode(" ");
    missingInvoiceCode.setInvoiceCheckCode(null);
    Assert.assertThrows(IllegalArgumentException.class, () -> subsidyService.uploadInvoiceInfo(missingInvoiceCode));

    SubsidyUploadInvoiceInfoRequest type90 = buildValidInvoiceInfoRequest();
    type90.setInvoiceType("90");
    type90.setInvoiceCode(null);
    type90.setInvoiceCheckCode(null);
    Assert.assertTrue(subsidyService.uploadInvoiceInfo(type90).isSuccess());
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testUploadInvoiceFileSuccessToStringValidationAndSanitize() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"data\":{\"media_id\":\"MEDIA_INVOICE_FILE_789\"}"
      + "}";

    SubsidyUploadInvoiceFileResponse res = service.getSubsidyService()
      .uploadInvoiceFile("https://cdn.example.com/invoice.png");
    verifyPost("/channels/ec/subsidy/upload_invoice_file",
      "{\"file_link\":\"https://cdn.example.com/invoice.png\"}");

    Assert.assertTrue(res.isSuccess());
    Assert.assertNotNull(res.getData());
    Assert.assertEquals(res.getData().getMediaId(), "MEDIA_INVOICE_FILE_789");
    Assert.assertFalse(res.getData().toString().contains("MEDIA_INVOICE_FILE_789"));

    WxStoreSubsidyService subsidyService = service.getSubsidyService();
    Assert.assertThrows(IllegalArgumentException.class, () -> subsidyService.uploadInvoiceFile(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> subsidyService.uploadInvoiceFile(" "));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.postSensitive(any(String.class), any(String.class), any(Class.class))).thenCallRealMethod();
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Subsidy.UPLOAD_INVOICE_FILE_URL), any(String.class)))
      .thenThrow(new RuntimeException("fail access_token=secret-upload-invoice-tok"));

    WxStoreSubsidyServiceImpl impl = new WxStoreSubsidyServiceImpl(mockService);
    try {
      impl.uploadInvoiceFile("https://cdn.example.com/invoice.png");
      Assert.fail("预期抛出RuntimeException");
    } catch (RuntimeException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-upload-invoice-tok"));
    }
  }

  private SubsidyUploadInvoiceInfoRequest buildValidInvoiceInfoRequest() {
    SubsidyUploadInvoiceInfoRequest req = new SubsidyUploadInvoiceInfoRequest();
    req.setOrderId("3729018433211599360");
    req.setInvoiceCode("10000000000");
    req.setInvoiceNo("20000000000");
    req.setInvoiceDate(1753186232L);
    req.setInvoiceMediaId("MEDIA_SUBSIDY_01");
    req.setInvoiceType("10");
    req.setInvoiceCheckCode("07718630802331862941");
    req.setInvoiceTotalAmount(1000L);
    req.setInvoiceTaxAmount(100L);
    req.setSalesEnterpriseName("销售企业名称");
    req.setTaxPayer("5311000006963655XX");
    req.setNum(1);
    req.setServiceName("笔记本");
    req.setInvoiceGoodsModel("规格型号");
    return req;
  }
}
