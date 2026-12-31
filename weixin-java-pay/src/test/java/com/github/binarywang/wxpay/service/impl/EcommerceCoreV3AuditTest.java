package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.ecommerce.AccountCancelApplicationsMediaResult;
import com.github.binarywang.wxpay.bean.ecommerce.AccountCancelApplicationsRequest;
import com.github.binarywang.wxpay.bean.ecommerce.AccountCancelApplicationsResult;
import com.github.binarywang.wxpay.bean.ecommerce.ApplymentsRequest;
import com.github.binarywang.wxpay.bean.ecommerce.ApplymentsResult;
import com.github.binarywang.wxpay.bean.ecommerce.ApplymentsStatusResult;
import com.github.binarywang.wxpay.bean.ecommerce.FundBalanceResult;
import com.github.binarywang.wxpay.bean.ecommerce.RefundQueryResult;
import com.github.binarywang.wxpay.bean.ecommerce.RefundsRequest;
import com.github.binarywang.wxpay.bean.ecommerce.RefundsResult;
import com.github.binarywang.wxpay.bean.ecommerce.ReturnAdvanceResult;
import com.github.binarywang.wxpay.bean.ecommerce.SpWithdrawRequest;
import com.github.binarywang.wxpay.bean.ecommerce.SpWithdrawResult;
import com.github.binarywang.wxpay.bean.ecommerce.SpWithdrawStatusResult;
import com.github.binarywang.wxpay.bean.ecommerce.SubWithdrawRequest;
import com.github.binarywang.wxpay.bean.ecommerce.SubWithdrawResult;
import com.github.binarywang.wxpay.bean.ecommerce.SubWithdrawStatusResult;
import com.github.binarywang.wxpay.bean.ecommerce.enums.SpAccountTypeEnum;
import com.github.binarywang.wxpay.bean.result.WxPayApplyBillV3Result;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.EcommerceService;
import com.github.binarywang.wxpay.service.PayrollService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import org.apache.http.Header;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.testng.annotations.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 平台收付通核心接口（#48~#68）契约字段、副本加密、路径安全与脱敏离线单元测试.
 */
public class EcommerceCoreV3AuditTest {
  private static final Gson GSON = new GsonBuilder().create();
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_EC_001";

  @Test
  public void shouldHandleApplymentCancelRefundAndFundApisSafely() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();

    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> serialRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

    WxPayService service = createStubService(wechatPayPair, uriRef, serialRef, bodyRef, respJsonRef);
    EcommerceService ecommerceService = service.getEcommerceService();
    PayrollService payrollService = service.getPayrollService();

    // #48 二级商户进件：深拷贝副本加密（不篡改原请求）及全部敏感内部类脱敏
    ApplymentsRequest applyReq = new ApplymentsRequest();
    applyReq.setOutRequestNo("EC_APPLY_001");
    ApplymentsRequest.BusinessLicenseInfo licenseInfo = new ApplymentsRequest.BusinessLicenseInfo();
    licenseInfo.setLegalPerson("陈法人");
    applyReq.setBusinessLicenseInfo(licenseInfo);

    ApplymentsRequest.IdCardInfo idCardInfo = new ApplymentsRequest.IdCardInfo();
    idCardInfo.setIdCardName("陈法人");
    idCardInfo.setIdCardNumber("440301199001011111");
    idCardInfo.setIdCardAddress("深圳市福田区深南大道1号");
    applyReq.setIdCardInfo(idCardInfo);

    ApplymentsRequest.IdDocInfo idDocInfo = new ApplymentsRequest.IdDocInfo();
    idDocInfo.setIdDocName("陈护照");
    idDocInfo.setIdDocNumber("E12345678");
    idDocInfo.setIdDocAddress("北京市朝阳区某路2号");
    applyReq.setIdDocInfo(idDocInfo);

    ApplymentsRequest.UboInfo uboInfo = new ApplymentsRequest.UboInfo();
    uboInfo.setUboIdDocName("陈受益人");
    uboInfo.setUboIdDocNumber("440301198505055555");
    uboInfo.setUboIdDocAddress("上海市浦东新区某路3号");
    applyReq.setUboInfoList(Collections.singletonList(uboInfo));

    ApplymentsRequest.AccountInfo accountInfo = new ApplymentsRequest.AccountInfo();
    accountInfo.setAccountName("陈对公户");
    accountInfo.setAccountNumber("6225880011223344");
    applyReq.setAccountInfo(accountInfo);

    ApplymentsRequest.ContactInfo contactInfo = new ApplymentsRequest.ContactInfo();
    contactInfo.setContactName("陈超级管理员");
    contactInfo.setContactIdCardNumber("440301199202022222");
    contactInfo.setMobilePhone("13900139000");
    contactInfo.setContactEmail("admin@example.com");
    applyReq.setContactInfo(contactInfo);

    respJsonRef.set("{\"applyment_id\":\"200000888999\",\"out_request_no\":\"EC_APPLY_001\"}");
    ApplymentsResult applyRes = ecommerceService.createApply(applyReq);
    assertEquals(applyRes.getApplymentId(), "200000888999");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/applyments/");
    assertEquals(serialRef.get(), PUBLIC_KEY_ID);

    JsonObject sentApply = GSON.fromJson(bodyRef.get(), JsonObject.class);
    assertEquals(RsaCryptoUtil.decryptOAEP(
      sentApply.getAsJsonObject("id_card_info").get("id_card_name").getAsString(),
      wechatPayPair.getPrivate()), "陈法人");
    assertEquals(RsaCryptoUtil.decryptOAEP(
      sentApply.getAsJsonObject("account_info").get("account_number").getAsString(),
      wechatPayPair.getPrivate()), "6225880011223344");
    assertEquals(RsaCryptoUtil.decryptOAEP(
      sentApply.getAsJsonArray("ubo_info_list").get(0).getAsJsonObject().get("ubo_id_doc_name").getAsString(),
      wechatPayPair.getPrivate()), "陈受益人");

    // 原始请求对象未被密文篡改
    assertEquals(applyReq.getIdCardInfo().getIdCardName(), "陈法人");
    assertEquals(applyReq.getAccountInfo().getAccountNumber(), "6225880011223344");
    assertEquals(applyReq.getContactInfo().getContactName(), "陈超级管理员");
    assertEquals(applyReq.getUboInfoList().get(0).getUboIdDocName(), "陈受益人");

    // 敏感内部类 toString 脱敏
    String applyReqStr = applyReq.toString();
    assertFalse(applyReqStr.contains("陈法人"));
    assertFalse(applyReqStr.contains("440301199001011111"));
    assertFalse(applyReqStr.contains("深圳市福田区深南大道1号"));
    assertFalse(applyReqStr.contains("E12345678"));
    assertFalse(applyReqStr.contains("440301198505055555"));
    assertFalse(applyReqStr.contains("6225880011223344"));
    assertFalse(applyReqStr.contains("13900139000"));
    assertFalse(applyReqStr.contains("admin@example.com"));

    // #49/#50 进件状态查询：新增 wxpay_sign_required 字段 + AccountValidation 脱敏
    respJsonRef.set("{\"applyment_state\":\"REJECTED\",\"wxpay_sign_required\":true,"
      + "\"account_validation\":{\"account_name\":\"陈户名\",\"account_no\":\"6222000111222\","
      + "\"destination_account_number\":\"888877776666\",\"destination_account_name\":\"财付通公司\"}}");
    ApplymentsStatusResult statusById = ecommerceService.queryApplyStatusByApplymentId("200000888999");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/applyments/200000888999");
    assertEquals(statusById.getWxpaySignRequired(), Boolean.TRUE);
    String validationStr = statusById.getAccountValidation().toString();
    assertFalse(validationStr.contains("陈户名"));
    assertFalse(validationStr.contains("6222000111222"));
    assertFalse(validationStr.contains("888877776666"));
    assertFalse(validationStr.contains("财付通公司"));

    ecommerceService.queryApplyStatusByOutRequestNo("EC APPLY 001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/applyments/out-request-no/EC%20APPLY%20001");

    // #51/#52/#53 商户注销申请、查询及图片上传
    AccountCancelApplicationsRequest cancelReq = new AccountCancelApplicationsRequest();
    cancelReq.setSubMchid("1900000109");
    cancelReq.setOutApplyNo("CANCEL001");
    respJsonRef.set("{\"out_apply_no\":\"CANCEL001\",\"cancel_state\":\"REVIEWING\"}");
    AccountCancelApplicationsResult cancelRes = ecommerceService.createdAccountCancelApplication(cancelReq);
    assertEquals(cancelRes.getCancelState(), "REVIEWING");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/account/cancel-applications");

    ecommerceService.getAccountCancelApplication("CANCEL 001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/account/cancel-applications/out-apply-no/CANCEL%20001");

    File tempImg = Files.createTempFile("wxpay_cancel_", ".png").toFile();
    try {
      Files.write(tempImg.toPath(), new byte[]{1, 2, 3, 4});
      respJsonRef.set("{\"media_id\":\"MEDIA_CANCEL_01\"}");
      AccountCancelApplicationsMediaResult mediaRes = ecommerceService.uploadMediaAccountCancelApplication(tempImg);
      assertEquals(mediaRes.getMediaId(), "MEDIA_CANCEL_01");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/account/cancel-applications/media");
    } finally {
      tempImg.delete();
    }

    // #54~#58 电商退款与垫付回补及 RefundQueryResult 脱敏
    respJsonRef.set("{\"refund_id\":\"5030001\"}");
    RefundsResult refundsRes = ecommerceService.refunds(RefundsRequest.builder()
      .subMchid("1900000109").spAppid("wx123").outRefundNo("RF_001").build());
    assertEquals(refundsRes.getRefundId(), "5030001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/refunds/apply");

    respJsonRef.set("{\"refund_id\":\"5030001\",\"user_received_account\":\"招商银行信用卡0088\"}");
    RefundQueryResult refundQueryById = ecommerceService.queryRefundByRefundId("1900000109", "5030001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/refunds/id/5030001?sub_mchid=1900000109");
    assertEquals(refundQueryById.getUserReceivedAccount(), "招商银行信用卡0088");
    assertFalse(refundQueryById.toString().contains("招商银行信用卡0088"));

    RefundQueryResult refundQueryByOut = ecommerceService.queryRefundByOutRefundNo("1900000109", "RF 001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/refunds/out-refund-no/RF%20001?sub_mchid=1900000109");
    assertFalse(refundQueryByOut.toString().contains("招商银行信用卡0088"));

    respJsonRef.set("{\"refund_id\":\"5030001\",\"result\":\"SUCCESS\"}");
    ReturnAdvanceResult advancePost = ecommerceService.refundsReturnAdvance("1900000109", "5030001");
    assertEquals(advancePost.getResult(), "SUCCESS");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/refunds/5030001/return-advance");

    ecommerceService.queryRefundsReturnAdvance("1900000109", "5030001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/refunds/5030001/return-advance?sub_mchid=1900000109");

    // #59~#68 余额查询、提现与提现异常账单（含 spDayEndBalance 选填 date=null 不拼参数修复）
    respJsonRef.set("{\"available_amount\":1000}");
    FundBalanceResult spNow = ecommerceService.spNowBalance(SpAccountTypeEnum.BASIC);
    assertEquals(spNow.getAvailableAmount().longValue(), 1000L);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant/fund/balance/BASIC");

    ecommerceService.spDayEndBalance(SpAccountTypeEnum.OPERATION, null);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant/fund/dayendbalance/OPERATION");

    ecommerceService.spDayEndBalance(SpAccountTypeEnum.FEES, "2026-12-30");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant/fund/dayendbalance/FEES?date=2026-12-30");

    ecommerceService.subNowBalance("1900000109");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/fund/balance/1900000109");

    ecommerceService.subNowBalance("1900000109", SpAccountTypeEnum.BASIC);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/fund/balance/1900000109?account_type=BASIC");

    ecommerceService.subDayEndBalance("1900000109", "2026-12-30");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/fund/enddaybalance/1900000109?date=2026-12-30");

    SubWithdrawRequest subWithdrawReq = new SubWithdrawRequest();
    subWithdrawReq.setSubMchid("1900000109");
    subWithdrawReq.setOutRequestNo("WD_SUB_001");
    subWithdrawReq.setAmount(100);
    respJsonRef.set("{\"withdraw_id\":\"WD001\"}");
    SubWithdrawResult subWithdrawRes = ecommerceService.subWithdraw(subWithdrawReq);
    assertEquals(subWithdrawRes.getWithdrawId(), "WD001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/fund/withdraw");

    SpWithdrawRequest spWithdrawReq = new SpWithdrawRequest();
    spWithdrawReq.setOutRequestNo("WD_SP_001");
    spWithdrawReq.setAmount(200);
    spWithdrawReq.setAccountType("BASIC");
    respJsonRef.set("{\"withdraw_id\":\"WD002\"}");
    SpWithdrawResult spWithdrawRes = ecommerceService.spWithdraw(spWithdrawReq);
    assertEquals(spWithdrawRes.getWithdrawId(), "WD002");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant/fund/withdraw");

    respJsonRef.set("{\"status\":\"SUCCESS\",\"account_number\":\"622200001111\"}");
    SubWithdrawStatusResult subWdStatus = ecommerceService.querySubWithdrawByOutRequestNo("1900000109", "WD SUB 001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/fund/withdraw/out-request-no/WD%20SUB%20001?sub_mchid=1900000109");
    assertFalse(subWdStatus.toString().contains("622200001111"));

    ecommerceService.querySpWithdrawByOutRequestNo("WD SP 001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant/fund/withdraw/out-request-no/WD%20SP%20001");

    SpWithdrawStatusResult spWdById = ecommerceService.querySpWithdrawByWithdrawId("WD 002");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant/fund/withdraw/withdraw-id/WD%20002");
    assertEquals(spWdById.getStatus(), "SUCCESS");

    respJsonRef.set("{\"download_url\":\"https://api.mch.weixin.qq.com/v3/billdownload/file?token=demo\"}");
    WxPayApplyBillV3Result billRes = payrollService.merchantFundWithdrawBillType("NO_SUCC", "2026-12-30", "GZIP");
    assertEquals(billRes.getDownloadUrl(), "https://api.mch.weixin.qq.com/v3/billdownload/file?token=demo");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant/fund/withdraw/bill-type/NO_SUCC?bill_date=2026-12-30&tar_type=GZIP");

    // 路径防穿越与参数校验
    for (String bad : new String[]{null, "", "  ", ".", "..", "a/b"}) {
      try {
        ecommerceService.queryApplyStatusByApplymentId(bad);
        fail("非法 applymentId 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("applymentId"));
      }
      try {
        ecommerceService.queryRefundByRefundId("1900000109", bad);
        fail("非法 refundId 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("refundId"));
      }
      try {
        ecommerceService.querySpWithdrawByWithdrawId(bad);
        fail("非法 withdrawId 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("withdrawId"));
      }
      try {
        payrollService.merchantFundWithdrawBillType(bad, "2026-12-30", null);
        fail("非法 billType 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("billType"));
      }
    }

    // 日志 URL 脱敏覆盖校验
    java.lang.reflect.Method isSensitiveV3Url = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("isSensitiveV3Url", String.class);
    isSensitiveV3Url.setAccessible(true);
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/ecommerce/account/cancel-applications"));
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/ecommerce/fund/balance/1900000109"));
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/ecommerce/fund/enddaybalance/1900000109"));
    java.lang.reflect.Method logUrl = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("logUrl", String.class);
    logUrl.setAccessible(true);
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/ecommerce/account/cancel-applications"), "[ecommerce-account-cancel]");
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/ecommerce/fund/balance/1900000109"), "[ecommerce-fund-balance]");
  }

  private static WxPayService createStubService(KeyPair wechatPayPair,
                                                AtomicReference<String> uriRef,
                                                AtomicReference<String> serialRef,
                                                AtomicReference<String> bodyRef,
                                                AtomicReference<String> respJsonRef) {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId(PUBLIC_KEY_ID);
    config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        uriRef.set(request.getRequestLine().getUri());
        Header serial = request.getFirstHeader("Wechatpay-Serial");
        serialRef.set(serial == null ? null : serial.getValue());
        if (request instanceof HttpEntityEnclosingRequest) {
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          ((HttpEntityEnclosingRequest) request).getEntity().writeTo(baos);
          bodyRef.set(new String(baos.toByteArray(), StandardCharsets.UTF_8));
        }
        BasicHttpResponse resp = new BasicHttpResponse(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
        resp.setEntity(new StringEntity(respJsonRef.get() == null ? "{}" : respJsonRef.get(), ContentType.APPLICATION_JSON));
        return new CloseableResponse(resp);
      }

      @Override
      public void close() {
      }

      @Override
      public org.apache.http.params.HttpParams getParams() {
        return null;
      }

      @Override
      public org.apache.http.conn.ClientConnectionManager getConnectionManager() {
        return null;
      }
    });
    service.setConfig(config);
    return service;
  }

  private static class CloseableResponse extends BasicHttpResponse implements CloseableHttpResponse {
    CloseableResponse(BasicHttpResponse delegate) {
      super(delegate.getStatusLine());
      setEntity(delegate.getEntity());
    }

    @Override
    public void close() {
    }
  }
}
