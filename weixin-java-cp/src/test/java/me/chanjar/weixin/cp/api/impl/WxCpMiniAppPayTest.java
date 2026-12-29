package me.chanjar.weixin.cp.api.impl;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Collections;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpMiniAppPayService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayApplyMchRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayApplyMchResult;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayApplymentStatus;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayBill;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayOrder;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayOrderRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayPrepay;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefund;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefundDetail;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefundRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPaySign;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayUploadImageResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpMiniAppPayTest {
  private static final String HOST = "https://api.test/custom";
  private WxCpService cp;
  private WxCpMiniAppPayService service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> HOST + call.getArgument(0));
    service = new WxCpMiniAppPayServiceImpl(cp);
  }

  private WxCpMiniAppPayOrderRequest order() {
    WxCpMiniAppPayOrderRequest.Goods goods = new WxCpMiniAppPayOrderRequest.Goods()
      .setMerchantGoodsId("01").setQuantity(1).setUnitPrice(101);
    return new WxCpMiniAppPayOrderRequest().setAppId("app").setMchId("001")
      .setOutTradeNo("order1").setDescription("商品").setSceneKey("scene")
      .setAmount(new WxCpMiniAppPayOrderRequest.Amount().setCurrency("CNY").setTotal(101))
      .setPayer(new WxCpMiniAppPayOrderRequest.Payer().setOpenId("buyer"))
      .setDetail(new WxCpMiniAppPayOrderRequest.Detail().setInvoiceId("002")
        .setGoodsDetail(Collections.singletonList(goods)))
      .setSceneInfo(new WxCpMiniAppPayOrderRequest.SceneInfo().setPayerClientIp("192.0.2.1")
        .setStoreInfo(new WxCpMiniAppPayOrderRequest.StoreInfo().setId("s")));
  }

  @Test
  public void createOrder() throws Exception {
    WxCpService client = new WxCpServiceImpl();
    assertSame(client.getMiniAppPayService(), client.getMiniAppPayService());
    assertTrue(client.getMiniAppPayService() instanceof WxCpMiniAppPayServiceImpl);
    when(cp.post(eq(HOST + "/cgi-bin/miniapppay/create_order"), anyString())).thenAnswer(call -> {
      com.google.gson.Gson gson = new com.google.gson.Gson();
      String expected = "{\"appid\":\"app\",\"mchid\":\"001\",\"out_trade_no\":\"order1\","
      + "\"description\":\"商品\",\"scenekey\":\"scene\",\"amount\":{\"total\":101,"
      + "\"currency\":\"CNY\"},\"payer\":{\"openid\":\"buyer\"},"
      + "\"detail\":{\"invoice_id\":\"002\","
      + "\"goods_detail\":[{\"merchant_goods_id\":\"01\",\"quantity\":1,"
      + "\"unit_price\":101}]},\"scene_info\":{\"payer_client_ip\":\"192.0.2.1\","
      + "\"store_info\":{\"id\":\"s\"}}}";
      assertEquals(gson.fromJson(call.getArgument(1, String.class), Object.class),
        gson.fromJson(expected, Object.class));
      return "{\"errcode\":0,\"prepay_id\":\"session\"}";
    });
    WxCpMiniAppPayPrepay result = service.createOrder(order());
    assertEquals(result.getPrepayId(), "session");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsInvalidGoods() throws Exception {
    WxCpMiniAppPayOrderRequest request = order();
    request.getDetail().getGoodsDetail().get(0).setQuantity(0);
    service.createOrder(request);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsZeroAmount() throws Exception {
    service.createOrder(order().setAmount(new WxCpMiniAppPayOrderRequest.Amount().setTotal(0).setCurrency("CNY")));
  }

  @Test
  public void hidesOrderErrorData() throws Exception {
    when(cp.post(anyString(), anyString())).thenReturn("{\"errcode\":48002,\"errmsg\":\"private-buyer\"}");
    try {
      service.createOrder(order());
      fail("Expected API error");
    } catch (WxErrorException ex) {
      assertEquals(ex.getError().getErrorCode(), 48002);
      assertFalse(ex.getMessage().contains("private-buyer"));
    }
  }

  @Test
  public void getSignUsesPrepayId() throws Exception {
    when(cp.post(eq(HOST + "/cgi-bin/miniapppay/create_order"), anyString()))
      .thenReturn("{\"errcode\":0,\"prepay_id\":\"session\"}");
    String prepayId = service.createOrder(order()).getPrepayId();
    when(cp.post(HOST + "/cgi-bin/miniapppay/get_sign",
      "{\"appid\":\"app\",\"prepay_id\":\"session\",\"sign_type\":\"RSA\","
      + "\"nonce\":\"n123\",\"timestamp\":3000000000}"))
      .thenReturn("{\"errcode\":0,\"pay_sign\":\"test-signature\"}");
    WxCpMiniAppPaySign result = service.getSign("app", prepayId, "n123", 3000000000L);
    assertEquals(result.getPaySign(), "test-signature");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsInvalidNonce() throws Exception {
    service.getSign("app", "session", "not-valid", 1);
  }

  @Test
  public void getOrder() throws Exception {
    when(cp.post(HOST + "/cgi-bin/miniapppay/get_order", "{\"mchid\":\"001\",\"out_trade_no\":\"order1\"}"))
      .thenReturn("{\"errcode\":0,\"mchid\":\"001\",\"out_trade_no\":\"order1\","
      + "\"trade_state\":\"SUCCESS\",\"transaction_id\":\"00123\","
      + "\"payer\":{\"openid\":\"buyer\"},\"amount\":{\"total\":101,"
      + "\"payer_total\":90},\"scene_info\":{\"total\":\"device\"},"
      + "\"promotion_detail\":[{\"coupon_id\":\"01\",\"amount\":11,"
      + "\"goods_detail\":[{\"goods_id\":\"g\",\"discount_amount\":11}]}]}")
      .thenReturn("{\"errcode\":0,\"trade_state\":\"NOTPAY\",\"scene_info\":{\"device_id\":\"d\"}}");
    WxCpMiniAppPayOrder result = service.getOrder("001", "order1");
    assertEquals(result.getTradeState(), "SUCCESS");
    assertEquals(result.getTransactionId(), "00123");
    assertEquals(result.getPayer().getOpenId(), "buyer");
    assertEquals(result.getAmount().getPayerTotal().intValue(), 90);
    assertEquals(result.getSceneInfo().getDeviceId(), "device");
    assertEquals(result.getPromotionDetail().get(0).getGoodsDetail().get(0).getDiscountAmount().intValue(), 11);
    WxCpMiniAppPayOrder unpaid = service.getOrder("001", "order1");
    assertNull(unpaid.getAmount());
    assertEquals(unpaid.getSceneInfo().getDeviceId(), "d");
  }

  @Test
  public void closeOrder() throws Exception {
    String url = HOST + "/cgi-bin/miniapppay/close_order";
    String request = "{\"mchid\":\"001\",\"out_trade_no\":\"order1\"}";
    when(cp.post(url, request)).thenReturn("{\"errcode\":0}");
    service.closeOrder("001", "order1");
    verify(cp).post(url, request);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsShortOrderId() throws Exception {
    service.closeOrder("001", "short");
  }

  private WxCpMiniAppPayRefundRequest refundRequest() {
    return new WxCpMiniAppPayRefundRequest().setMchId("001").setAppId("app").setOutTradeNo("order1")
      .setOutRefundNo("refund@1").setReason("退货").setFundsAccount("AVAILABLE")
      .setAmount(new WxCpMiniAppPayRefundRequest.Amount().setTotal(101).setRefund(51).setCurrency("CNY"));
  }

  @Test
  public void refund() throws Exception {
    when(cp.post(HOST + "/cgi-bin/miniapppay/refund",
      "{\"mchid\":\"001\",\"appid\":\"app\",\"out_trade_no\":\"order1\","
      + "\"out_refund_no\":\"refund@1\",\"reason\":\"退货\","
      + "\"funds_account\":\"AVAILABLE\",\"amount\":{\"refund\":51,\"total\":101,"
      + "\"currency\":\"CNY\"}}"))
      .thenReturn("{\"errcode\":0,\"out_refund_no\":\"refund@1\",\"amount\":{\"refund\":51,"
      + "\"payer_refund\":50,\"discount_refund\":1,\"currency\":\"CNY\"},"
      + "\"promotion_detail\":[{\"promotion_id\":\"001\",\"scope\":\"GLOBAL\","
      + "\"type\":\"COUPON\",\"amount\":2,\"refund_amount\":1}]}");
    WxCpMiniAppPayRefund result = service.refund(refundRequest());
    assertEquals(result.getOutRefundNo(), "refund@1");
    assertEquals(result.getAmount().getPayerRefund().intValue(), 50);
    assertEquals(result.getPromotionDetail().get(0).getRefundAmount(), result.getAmount().getDiscountRefund());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsOverRefund() throws Exception {
    WxCpMiniAppPayRefundRequest request = refundRequest();
    request.getAmount().setRefund(102);
    service.refund(request);
  }

  @Test
  public void getRefundDetailAfterAcceptance() throws Exception {
    when(cp.post(eq(HOST + "/cgi-bin/miniapppay/refund"), anyString()))
      .thenReturn("{\"errcode\":0,\"out_refund_no\":\"refund@1\"}");
    String no = service.refund(refundRequest()).getOutRefundNo();
    when(cp.post(HOST + "/cgi-bin/miniapppay/get_refund_detail",
      "{\"mchid\":\"001\",\"out_refund_no\":\"refund@1\"}"))
      .thenReturn("{\"errcode\":0,\"status\":\"PROCESSING\"}")
      .thenReturn("{\"errcode\":0,\"status\":\"SUCCESS\",\"refund_id\":\"001\","
      + "\"transaction_id\":\"002\",\"amount\":{\"refund\":51,\"currency\":\"CNY\"},"
      + "\"success_time\":\"2025-01-02T00:00:00+08:00\"}");
    WxCpMiniAppPayRefundDetail first = service.getRefundDetail("001", no);
    assertEquals(first.getStatus(), "PROCESSING");
    assertNull(first.getSuccessTime());
    WxCpMiniAppPayRefundDetail last = service.getRefundDetail("001", no);
    assertEquals(last.getStatus(), "SUCCESS");
    assertEquals(last.getRefundId(), "001");
    assertEquals(last.getTransactionId(), "002");
    assertEquals(last.getAmount().getRefund().intValue(), 51);
    assertEquals(last.getSuccessTime(), "2025-01-02T00:00:00+08:00");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsMissingRefundNo() throws Exception {
    service.getRefundDetail("001", "");
  }

  @Test
  public void getBill() throws Exception {
    LocalDate date = LocalDate.of(2026, 1, 2);
    String url = HOST + "/cgi-bin/miniapppay/get_bill";
    when(cp.post(url, "{\"bill_date\":\"2026-01-02\",\"mchid\":\"00123456\"}"))
      .thenReturn("{\"download_url\":\"https://example.test/file\",\"hash_type\":\"SHA1\","
      + "\"hash_value\":\"digest\"}");
    WxCpMiniAppPayBill result = service.getBill("00123456", date, null, null);
    assertEquals(result.getDownloadUrl(), "https://example.test/file");
    assertEquals(result.getHashValue(), "digest");
    assertNull(result.getAuth());
    when(cp.post(url, "{\"bill_date\":\"2026-01-02\",\"mchid\":\"00123456\","
      + "\"bill_type\":\"REFUND\",\"tar_type\":\"GZIP\"}"))
      .thenReturn("{\"errcode\":0,\"auth\":\"Authorization: example\"}");
    assertEquals(service.getBill("00123456", date, "REFUND", "GZIP").getAuth(), "Authorization: example");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsUnknownBillType() throws Exception {
    service.getBill("00123456", LocalDate.of(2026, 1, 2), "OTHER", null);
  }

  @DataProvider
  public Object[][] validImageExtensions() {
    return new Object[][] {
      {"license.jpg"},
      {"id_front.JPEG"},
      {"store.png"},
      {"auth.bmp"}
    };
  }

  @Test(dataProvider = "validImageExtensions")
  public void uploadImageByBytes(String fileName) throws Exception {
    byte[] payload = new byte[] {1, 2, 3, 4, 5};
    when(cp.upload(eq(HOST + "/cgi-bin/miniapppay/upload_image"), any(CommonUploadParam.class)))
      .thenAnswer(call -> {
        CommonUploadParam param = call.getArgument(1, CommonUploadParam.class);
        assertEquals(param.getName(), "media");
        assertEquals(param.getData().getFileName(), fileName);
        assertEquals(param.getData().getLength(), payload.length);
        return "{\"errcode\":0,\"errmsg\":\"\",\"open_wx_pay_media_id\":\"media-id-123\"}";
      });
    WxCpMiniAppPayUploadImageResult result = service.uploadImage(fileName, payload);
    assertEquals(result.getOpenWxPayMediaId(), "media-id-123");
    assertTrue(result.success());
  }

  @Test
  public void uploadImageByFile() throws Exception {
    Path tempFile = Files.createTempFile("miniapppay-", ".PNG");
    try {
      byte[] payload = new byte[2 * 1024 * 1024];
      Files.write(tempFile, payload);
      when(cp.upload(eq(HOST + "/cgi-bin/miniapppay/upload_image"), any(CommonUploadParam.class)))
        .thenAnswer(call -> {
          CommonUploadParam param = call.getArgument(1, CommonUploadParam.class);
          assertEquals(param.getData().getFileName(), tempFile.getFileName().toString());
          assertEquals(param.getData().getLength(), payload.length);
          return "{\"errcode\":0,\"errmsg\":\"\",\"open_wx_pay_media_id\":\"media-id-max\"}";
        });
      WxCpMiniAppPayUploadImageResult result = service.uploadImage(tempFile.toFile());
      assertEquals(result.getOpenWxPayMediaId(), "media-id-max");
    } finally {
      Files.deleteIfExists(tempFile);
    }
  }

  @DataProvider
  public Object[][] invalidImageNames() {
    return new Object[][] {
      {null},
      {""},
      {"   "},
      {"dir/license.png"},
      {"dir\\license.png"},
      {".png"},
      {"license"},
      {"license."},
      {"license.gif"},
      {"license.webp"}
    };
  }

  @Test(dataProvider = "invalidImageNames", expectedExceptions = IllegalArgumentException.class)
  public void rejectsInvalidImageName(String fileName) throws Exception {
    service.uploadImage(fileName, new byte[] {1, 2, 3, 4, 5});
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsTooSmallImage() throws Exception {
    service.uploadImage("small.png", new byte[] {1, 2, 3, 4});
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsTooLargeImage() throws Exception {
    service.uploadImage("large.jpg", new byte[2 * 1024 * 1024 + 1]);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsDirectoryAsImage() throws Exception {
    Path dir = Files.createTempDirectory("miniapppay-dir-");
    try {
      service.uploadImage(new File(dir.toString()));
    } finally {
      Files.deleteIfExists(dir);
    }
  }

  @Test
  public void hidesUploadImageErrorData() throws Exception {
    when(cp.upload(anyString(), any(CommonUploadParam.class)))
      .thenReturn("{\"errcode\":40005,\"errmsg\":\"private-media-secret\"}");
    try {
      service.uploadImage("license.png", new byte[] {1, 2, 3, 4, 5});
      fail("Expected API error");
    } catch (WxErrorException ex) {
      assertEquals(ex.getError().getErrorCode(), 40005);
      assertFalse(ex.getMessage().contains("private-media-secret"));
    }
  }

  private WxCpMiniAppPayApplyMchRequest applyMchRequest() {
    WxCpMiniAppPayApplyMchRequest.IdCardInfo legalCard = new WxCpMiniAppPayApplyMchRequest.IdCardInfo()
      .setIdCardCopyOpenWxPayMediaId("media-id-front")
      .setIdCardNationalOpenWxPayMediaId("media-id-back")
      .setIdCardName("张三")
      .setIdCardNumber("110101199001011234")
      .setIdCardAddress("广东省深圳市南山区科技园1号")
      .setIdCardValidTimeBegin("2020-01-01")
      .setIdCardValidTime("2030-01-01")
      .setIdDocType(8);
    WxCpMiniAppPayApplyMchRequest.IdCardInfo uboCard = new WxCpMiniAppPayApplyMchRequest.IdCardInfo()
      .setIdCardCopyOpenWxPayMediaId("media-ubo-front")
      .setIdCardNationalOpenWxPayMediaId("media-ubo-back")
      .setIdCardName("李四")
      .setIdCardNumber("110101199202022345")
      .setIdCardAddress("广东省深圳市南山区科技园2号")
      .setIdCardValidTimeBegin("2021-01-01")
      .setIdCardValidTime("长期")
      .setIdDocType(0);
    WxCpMiniAppPayApplyMchRequest.IdCardInfo contactCard = new WxCpMiniAppPayApplyMchRequest.IdCardInfo()
      .setIdCardCopyOpenWxPayMediaId("media-contact-front")
      .setIdCardNationalOpenWxPayMediaId("media-contact-back")
      .setIdCardName("王五")
      .setIdCardNumber("110101199303033456")
      .setIdCardValidTimeBegin("2022-01-01")
      .setIdCardValidTime("2032-01-01")
      .setIdDocType(0);
    return new WxCpMiniAppPayApplyMchRequest()
      .setOutRequestNo("req202612290001")
      .setOrganizationType(0)
      .setBusinessLicenseInfo(new WxCpMiniAppPayApplyMchRequest.BusinessLicenseInfo()
        .setCertType(2389)
        .setBusinessLicenseCopyOpenWxPayMediaId("media-license")
        .setBusinessLicenseNumber("91440300123456789A")
        .setMerchantName("深圳市测试科技有限公司")
        .setLegalPerson("张三")
        .setCompanyAddress("广东省深圳市南山区科技园1号")
        .setBusinessTimeBeginTime("2020-01-01")
        .setBusinessTimeEndTime("长期"))
      .setFinanceInstitutionInfo(new WxCpMiniAppPayApplyMchRequest.FinanceInstitutionInfo()
        .setFinanceType("OTHER")
        .setFinanceLicensePicsOpenWxPayMediaId(Collections.singletonList("media-fin-1")))
      .setMerchantShortName("测试商户简称")
      .setIdCardInfo(legalCard)
      .setOwner(false)
      .setUboInfo(uboCard)
      .setContactInfo(new WxCpMiniAppPayApplyMchRequest.ContactInfo()
        .setContactType("66")
        .setContactInfo(contactCard)
        .setBusinessAuthorizationLetterOpenWxPayMediaId("media-auth-letter")
        .setMobilePhone("13800138000")
        .setContactEmail("contact@example.test"))
      .setAccountInfo(new WxCpMiniAppPayApplyMchRequest.AccountInfo()
        .setBankAccountType(74)
        .setAccountBank("招商银行")
        .setAccountName("深圳市测试科技有限公司")
        .setBankAddressCode("440300")
        .setBankName("招商银行深圳高新园支行")
        .setAccountNumber("6225888812345678")
        .setBankCardSupplement(new WxCpMiniAppPayApplyMchRequest.BankCardSupplement()
          .setSettlementCertificateOpenWxPayMediaId("media-settle")
          .setRelationshipCertificateOpenWxPayMediaId("media-relation")
          .setOtherCertificateOpenWxPayMediaId(Collections.singletonList("media-other"))))
      .setSalesSceneInfo(new WxCpMiniAppPayApplyMchRequest.SalesSceneInfo()
        .setType(1)
        .setAddressCode("440305")
        .setOfflineAddress("广东省深圳市南山区科技园1号门店")
        .setEntrancePicOpenWxPayMediaId("media-entrance")
        .setIndoorPicOpenWxPayMediaId("media-indoor"))
      .setBusinessId(2)
      .setQualifications(new WxCpMiniAppPayApplyMchRequest.MediaIdList()
        .setId(Collections.singletonList("media-qual-1")))
      .setBusinessAdditionPics(new WxCpMiniAppPayApplyMchRequest.MediaIdList()
        .setId(Collections.singletonList("media-add-1")))
      .setUserId("zhangsan");
  }

  @Test
  public void applyMch() throws Exception {
    when(cp.post(eq(HOST + "/cgi-bin/miniapppay/apply_mch"), anyString())).thenAnswer(call -> {
      com.google.gson.Gson gson = new com.google.gson.Gson();
      com.google.gson.JsonObject payload = gson.fromJson(call.getArgument(1, String.class),
        com.google.gson.JsonObject.class);
      assertEquals(payload.get("out_request_no").getAsString(), "req202612290001");
      assertEquals(payload.get("organization_type").getAsInt(), 0);
      assertEquals(payload.get("merchant_short_name").getAsString(), "测试商户简称");
      assertFalse(payload.get("owner").getAsBoolean());
      assertEquals(payload.get("business_id").getAsInt(), 2);
      assertEquals(payload.get("userid").getAsString(), "zhangsan");
      assertEquals(payload.getAsJsonObject("business_license_info")
        .get("business_license_copy_open_wx_pay_media_id").getAsString(), "media-license");
      assertEquals(payload.getAsJsonObject("finance_institution_info")
        .getAsJsonArray("finance_license_pics_open_wx_pay_media_id").get(0).getAsString(), "media-fin-1");
      assertEquals(payload.getAsJsonObject("ubo_info").get("id_card_name").getAsString(), "李四");
      assertEquals(payload.getAsJsonObject("contact_info").getAsJsonObject("contact_info")
        .get("id_card_number").getAsString(), "110101199303033456");
      assertEquals(payload.getAsJsonObject("account_info").getAsJsonObject("bank_card_supplement")
        .get("settlement_certificate_open_wx_pay_media_id").getAsString(), "media-settle");
      assertEquals(payload.getAsJsonObject("sales_scene_info").get("address_code").getAsString(), "440305");
      assertEquals(payload.getAsJsonObject("qualifications").getAsJsonArray("id").get(0).getAsString(), "media-qual-1");
      assertEquals(payload.getAsJsonObject("business_addition_pics").getAsJsonArray("id").get(0).getAsString(),
        "media-add-1");
      return "{\"errcode\":0,\"errmsg\":\"ok\",\"error_description\":\"\"}";
    });
    WxCpMiniAppPayApplyMchResult result = service.applyMch(applyMchRequest());
    assertTrue(result.success());
    assertEquals(result.getErrorDescription(), "");
  }

  @Test
  public void applyMchOnlineIndividual() throws Exception {
    WxCpMiniAppPayApplyMchRequest request = applyMchRequest()
      .setOrganizationType(1)
      .setOwner(null)
      .setUboInfo(null)
      .setFinanceInstitutionInfo(null)
      .setSalesSceneInfo(new WxCpMiniAppPayApplyMchRequest.SalesSceneInfo()
        .setType(2)
        .setStoreUrl("https://shop.example.test"));
    request.getIdCardInfo().setIdCardAddress(null);
    request.getContactInfo().setContactType("65").setBusinessAuthorizationLetterOpenWxPayMediaId(null);
    request.getContactInfo().setContactInfo(new WxCpMiniAppPayApplyMchRequest.IdCardInfo()
      .setIdCardName("张三").setIdCardNumber("110101199001011234"));
    request.getAccountInfo().setBankAccountType(75).setBankCardSupplement(null);
    when(cp.post(eq(HOST + "/cgi-bin/miniapppay/apply_mch"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxCpMiniAppPayApplyMchResult result = service.applyMch(request);
    assertTrue(result.success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsTooLongMerchantShortName() throws Exception {
    WxCpMiniAppPayApplyMchRequest request = applyMchRequest();
    request.setMerchantShortName("一二三四五六七八九十一二三四五六七八九十一二");
    service.applyMch(request);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsMissingUboWhenEnterpriseNotOwner() throws Exception {
    WxCpMiniAppPayApplyMchRequest request = applyMchRequest().setUboInfo(null);
    service.applyMch(request);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsTooManyQualifications() throws Exception {
    WxCpMiniAppPayApplyMchRequest request = applyMchRequest();
    request.setQualifications(new WxCpMiniAppPayApplyMchRequest.MediaIdList()
      .setId(java.util.Arrays.asList("1", "2", "3", "4", "5", "6")));
    service.applyMch(request);
  }

  @Test
  public void hidesApplyMchSensitiveErrorAndValidationData() throws Exception {
    WxCpMiniAppPayApplyMchRequest bad = applyMchRequest();
    bad.getContactInfo().setMobilePhone("bad-13800138000-secret");
    try {
      service.applyMch(bad);
      fail("Expected validation error");
    } catch (IllegalArgumentException ex) {
      assertFalse(ex.getMessage().contains("bad-13800138000-secret"));
    }
    when(cp.post(anyString(), anyString()))
      .thenReturn("{\"errcode\":40001,\"errmsg\":\"private-id-card\",\"error_description\":\"detail\"}");
    try {
      service.applyMch(applyMchRequest());
      fail("Expected API error");
    } catch (WxErrorException ex) {
      assertEquals(ex.getError().getErrorCode(), 40001);
      assertFalse(ex.getMessage().contains("private-id-card"));
    }
  }

  @Test
  public void getApplymentStatus() throws Exception {
    when(cp.post(HOST + "/cgi-bin/miniapppay/get_applyment_status", "{\"out_request_no\":\"req202612290001\"}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"apply_state\":6,\"real_sign_state\":2,"
        + "\"reject_reason\":\"营业执照模糊\",\"status\":{"
        + "\"applyment_state\":\"ACCOUNT_NEED_VERIFY\","
        + "\"applyment_state_desc\":\"待账户验证\","
        + "\"sign_state\":\"SIGNED\","
        + "\"sign_url\":\"https://pay.example.test/sign/token\","
        + "\"sub_mchid\":\"1900000109\","
        + "\"audit_detail\":[{\"param_name\":\"business_license_copy\",\"reject_reason\":\"不清晰\"}],"
        + "\"account_validation\":{\"account_name\":\"张三\",\"account_no\":\"6225****5678\","
        + "\"pay_amount\":52,\"destination_account_number\":\"955880123456\","
        + "\"destination_account_name\":\"财付通备付金\",\"destination_account_bank\":\"中国工商银行\","
        + "\"city\":\"深圳市\",\"remark\":\"VERIFY123\",\"deadline\":\"2026-12-31 23:59:59\"},"
        + "\"legal_validation_url\":\"https://pay.example.test/legal/verify\"}}");
    WxCpMiniAppPayApplymentStatus result = service.getApplymentStatus("req202612290001");
    assertTrue(result.success());
    assertEquals(result.getApplyState().intValue(), 6);
    assertEquals(result.getRealSignState().intValue(), 2);
    assertEquals(result.getRejectReason(), "营业执照模糊");
    assertEquals(result.getStatus().getApplymentState(), "ACCOUNT_NEED_VERIFY");
    assertEquals(result.getStatus().getApplymentStateDesc(), "待账户验证");
    assertEquals(result.getStatus().getSignState(), "SIGNED");
    assertEquals(result.getStatus().getSignUrl(), "https://pay.example.test/sign/token");
    assertEquals(result.getStatus().getSubMchid(), "1900000109");
    assertEquals(result.getStatus().getLegalValidationUrl(), "https://pay.example.test/legal/verify");
    assertEquals(result.getStatus().getAuditDetail().get(0).getParamName(), "business_license_copy");
    assertEquals(result.getStatus().getAuditDetail().get(0).getRejectReason(), "不清晰");
    assertEquals(result.getStatus().getAccountValidation().getAccountName(), "张三");
    assertEquals(result.getStatus().getAccountValidation().getAccountNo(), "6225****5678");
    assertEquals(result.getStatus().getAccountValidation().getPayAmount().intValue(), 52);
    assertEquals(result.getStatus().getAccountValidation().getDestinationAccountNumber(), "955880123456");
    assertEquals(result.getStatus().getAccountValidation().getDestinationAccountName(), "财付通备付金");
    assertEquals(result.getStatus().getAccountValidation().getDestinationAccountBank(), "中国工商银行");
    assertEquals(result.getStatus().getAccountValidation().getCity(), "深圳市");
    assertEquals(result.getStatus().getAccountValidation().getRemark(), "VERIFY123");
    assertEquals(result.getStatus().getAccountValidation().getDeadline(), "2026-12-31 23:59:59");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsTooLongOutRequestNo() throws Exception {
    service.getApplymentStatus("123456789012345678901234567890123");
  }

  @Test
  public void hidesApplymentStatusErrorData() throws Exception {
    when(cp.post(anyString(), anyString()))
      .thenReturn("{\"errcode\":48002,\"errmsg\":\"private-sign-url\"}");
    try {
      service.getApplymentStatus("req202612290001");
      fail("Expected API error");
    } catch (WxErrorException ex) {
      assertEquals(ex.getError().getErrorCode(), 48002);
      assertFalse(ex.getMessage().contains("private-sign-url"));
    }
  }
}
