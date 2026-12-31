package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.applyconfirm.ApplySubjectConfirmCreateRequest;
import com.github.binarywang.wxpay.bean.applyconfirm.ApplySubjectConfirmCreateResult;
import com.github.binarywang.wxpay.bean.applyconfirm.ApplySubjectConfirmMerchantStateQueryResult;
import com.github.binarywang.wxpay.bean.applyconfirm.ApplySubjectConfirmStateQueryResult;
import com.github.binarywang.wxpay.bean.applyment.ModifySettlementRequest;
import com.github.binarywang.wxpay.bean.applyment.SettlementInfoResult;
import com.github.binarywang.wxpay.bean.applyment.SettlementModifyStateQueryResult;
import com.github.binarywang.wxpay.bean.applyment.WxPayApplyment4SubCreateRequest;
import com.github.binarywang.wxpay.bean.applyment.WxPayApplymentCreateResult;
import com.github.binarywang.wxpay.bean.applyment.enums.AccountTypeEnum;
import com.github.binarywang.wxpay.bean.applyment.enums.BankAccountTypeEnum;
import com.github.binarywang.wxpay.bean.applyment.enums.IdTypeEnum;
import com.github.binarywang.wxpay.bean.media.ImageUploadResult;
import com.github.binarywang.wxpay.bean.media.VideoUploadResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 特约商户进件（#36~#43）与商户开户意愿确认（#44~#47）V3 契约、加密、新增字段与脱敏单元测试.
 */
public class ApplymentAndSubjectConfirmV3AuditTest {
  private static final Gson GSON = new GsonBuilder().create();
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_APPLY_001";

  @Test
  public void shouldHandleApplyment4SubAndMediaUploadsSafely() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();

    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> serialRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

    WxPayService service = createStubService(wechatPayPair, uriRef, serialRef, bodyRef, respJsonRef);
    Applyment4SubServiceImpl applymentService = new Applyment4SubServiceImpl(service);

    // #36 提交特约商户进件申请单：副本加密不篡改原请求，所有敏感类 toString 脱敏
    WxPayApplyment4SubCreateRequest applyReq = WxPayApplyment4SubCreateRequest.builder()
      .businessCode("BIZ_APPLY_001")
      .contactInfo(WxPayApplyment4SubCreateRequest.ContactInfo.builder()
        .contactName("张联系")
        .contactIdNumber("431021199001011234")
        .mobilePhone("13800138001")
        .contactEmail("contact@example.com")
        .openid("secret_apply_openid")
        .build())
      .subjectInfo(WxPayApplyment4SubCreateRequest.SubjectInfo.builder()
        .businessLicenseInfo(WxPayApplyment4SubCreateRequest.SubjectInfo.BusinessLicenseInfo.builder()
          .licenseNumber("91440300TEST00001")
          .legalPerson("张法人")
          .build())
        .identityInfo(WxPayApplyment4SubCreateRequest.SubjectInfo.IdentityInfo.builder()
          .idDocType(IdTypeEnum.IDENTIFICATION_TYPE_IDCARD)
          .idCardInfo(WxPayApplyment4SubCreateRequest.SubjectInfo.IdentityInfo.IdCardInfo.builder()
            .idCardName("张法人")
            .idCardNumber("431021198808088888")
            .idCardAddress("深圳市南山区某地址")
            .build())
          .build())
        .uboInfoList(Collections.singletonList(WxPayApplyment4SubCreateRequest.SubjectInfo.UboInfo.builder()
          .uboIdDocName("张受益人")
          .uboIdDocNumber("431021198505055555")
          .uboIdDocAddress("北京市海淀区某地址")
          .build()))
        .build())
      .bankAccountInfo(WxPayApplyment4SubCreateRequest.BankAccountInfo.builder()
        .bankAccountType(BankAccountTypeEnum.BANK_ACCOUNT_TYPE_CORPORATE)
        .accountName("张对公户名")
        .accountNumber("6222020200001234567")
        .build())
      .build();

    respJsonRef.set("{\"applyment_id\":\"200000123456\"}");
    WxPayApplymentCreateResult createRes = applymentService.createApply(applyReq);
    assertEquals(createRes.getApplymentId(), "200000123456");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/applyment4sub/applyment/");
    assertEquals(serialRef.get(), PUBLIC_KEY_ID);

    // 验证请求密文可解密且原始对象未被篡改
    JsonObject reqJson = GSON.fromJson(bodyRef.get(), JsonObject.class);
    String encContact = reqJson.getAsJsonObject("contact_info").get("contact_name").getAsString();
    assertEquals(RsaCryptoUtil.decryptOAEP(encContact, wechatPayPair.getPrivate()), "张联系");
    assertEquals(applyReq.getContactInfo().getContactName(), "张联系");
    assertEquals(applyReq.getBankAccountInfo().getAccountNumber(), "6222020200001234567");
    assertEquals(applyReq.getSubjectInfo().getIdentityInfo().getIdCardInfo().getIdCardNumber(), "431021198808088888");

    String reqStr = applyReq.toString();
    assertFalse(reqStr.contains("张联系"));
    assertFalse(reqStr.contains("431021199001011234"));
    assertFalse(reqStr.contains("13800138001"));
    assertFalse(reqStr.contains("contact@example.com"));
    assertFalse(reqStr.contains("secret_apply_openid"));
    assertFalse(reqStr.contains("张法人"));
    assertFalse(reqStr.contains("431021198808088888"));
    assertFalse(reqStr.contains("深圳市南山区某地址"));
    assertFalse(reqStr.contains("张受益人"));
    assertFalse(reqStr.contains("6222020200001234567"));

    // CertificateInfo 脱敏校验（保留 @Accessors(chain = true) 链式风格并排除 legalPerson / certNumber）
    WxPayApplyment4SubCreateRequest.SubjectInfo.CertificateInfo certInfo =
      new WxPayApplyment4SubCreateRequest.SubjectInfo.CertificateInfo()
        .setCertNumber("CERT_NO_SECRET_001")
        .setLegalPerson("赵证照法人")
        .setMerchantName("深圳某事业单位");
    assertFalse(certInfo.toString().contains("CERT_NO_SECRET_001"));
    assertFalse(certInfo.toString().contains("赵证照法人"));
    assertTrue(certInfo.toString().contains("深圳某事业单位"));

    // #37/#38 申请状态查询与路径编码
    respJsonRef.set("{\"business_code\":\"BIZ 01\",\"applyment_id\":\"200000123456\"}");
    applymentService.queryApplyStatusByBusinessCode("BIZ 01");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/applyment4sub/applyment/business_code/BIZ%2001");
    applymentService.queryApplyStatusByApplymentId("200000123456");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/applyment4sub/applyment/applyment_id/200000123456");

    // #39 修改结算账户（副本加密）
    ModifySettlementRequest modReq = ModifySettlementRequest.builder()
      .accountType(AccountTypeEnum.ACCOUNT_TYPE_BUSINESS)
      .accountName("新开户名称")
      .accountNumber("6228480018001234567")
      .build();
    respJsonRef.set("{\"application_no\":\"APP_NO_001\"}");
    String modResp = applymentService.modifySettlement("1900000109", modReq);
    assertTrue(modResp.contains("APP_NO_001"));
    assertEquals(modReq.getAccountName(), "新开户名称");
    assertEquals(modReq.getAccountNumber(), "6228480018001234567");
    assertFalse(modReq.toString().contains("新开户名称"));
    assertFalse(modReq.toString().contains("6228480018001234567"));

    // #40/#41 查询结算账户与修改状态（含新增 account_number_rule 与脱敏）
    respJsonRef.set("{\"account_type\":\"ACCOUNT_TYPE_BUSINESS\",\"account_number\":\"622848******4567\"}");
    SettlementInfoResult settleRes = applymentService.querySettlementBySubMchid("1900000109", "ACCOUNT_NUMBER_RULE_MASK_V2");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/apply4sub/sub_merchants/1900000109/settlement?account_number_rule=ACCOUNT_NUMBER_RULE_MASK_V2");
    assertEquals(settleRes.getAccountNumber(), "622848******4567");
    assertFalse(settleRes.toString().contains("622848******4567"));

    respJsonRef.set("{\"account_name\":\"秘密户名\",\"account_number\":\"622848******4567\"}");
    SettlementModifyStateQueryResult modStateRes = applymentService
      .querySettlementModifyStatusByApplicationNo("1900000109", "APP_NO_001", "ACCOUNT_NUMBER_RULE_MASK_V2");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/apply4sub/sub_merchants/1900000109/application/APP_NO_001?account_number_rule=ACCOUNT_NUMBER_RULE_MASK_V2");
    assertFalse(modStateRes.toString().contains("秘密户名"));
    assertFalse(modStateRes.toString().contains("622848******4567"));

    // #42/#43 媒体图片与视频上传
    respJsonRef.set("{\"media_id\":\"MEDIA_PIC_1\"}");
    ImageUploadResult imgRes = service.getMerchantMediaService().imageUploadV3(
      new ByteArrayInputStream("img".getBytes(StandardCharsets.UTF_8)), "pic.jpg");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant/media/upload");
    assertEquals(imgRes.getMediaId(), "MEDIA_PIC_1");

    respJsonRef.set("{\"media_id\":\"MEDIA_VID_1\"}");
    VideoUploadResult vidRes = service.getMerchantMediaService().videoUploadV3(
      new ByteArrayInputStream("vid".getBytes(StandardCharsets.UTF_8)), "vid.mp4");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/merchant/media/video_upload");
    assertEquals(vidRes.getMediaId(), "MEDIA_VID_1");

    for (String bad : new String[]{null, "", "  ", ".", "..", "a/b"}) {
      try {
        applymentService.queryApplyStatusByApplymentId(bad);
        fail("非法 applymentId 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("applymentId"));
      }
      try {
        applymentService.querySettlementBySubMchid(bad);
        fail("非法 subMchid 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("subMchid"));
      }
    }
  }

  @Test
  public void shouldHandleApply4SubjectConfirmLicenceSpellingAdditionFieldsAndMasking() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();

    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> serialRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

    WxPayService service = createStubService(wechatPayPair, uriRef, serialRef, bodyRef, respJsonRef);
    Apply4SubjectConfirmServiceImpl confirmService = new Apply4SubjectConfirmServiceImpl(service);

    // #44 开户意愿确认提交申请单：校验 licence_number/licence_copy、addition_info 新增字段、副本加密与脱敏
    ApplySubjectConfirmCreateRequest req = ApplySubjectConfirmCreateRequest.builder()
      .businessCode("SUBJ_001")
      .contactInfo(ApplySubjectConfirmCreateRequest.ApplySubConfirmContactInfo.builder()
        .name("李超管")
        .contactIdNumber("431021199101012222")
        .mobile("13900139000")
        .build())
      .subjectInfo(ApplySubjectConfirmCreateRequest.ApplySubConfirmSubjectInfo.builder()
        .businessLicenseInfo(ApplySubjectConfirmCreateRequest.ApplySubConfirmSubjectInfo.ApplySubConfirmBusinessLicenseInfo.builder()
          .licenseNumber("914201123033363296")
          .licenseCopy("MEDIA_LIC_1")
          .legalPerson("李法人")
          .build())
        .build())
      .identityInfo(ApplySubjectConfirmCreateRequest.ApplySubConfirmIdentificationInfo.builder()
        .identificationName("李法人")
        .identificationNumber("431021198001013333")
        .identificationAddress("广州市天河区某路")
        .build())
      .uboInfoList(Collections.singletonList(ApplySubjectConfirmCreateRequest.ApplySubConfirmUboInfo.builder()
        .uboIdDocName("李受益")
        .uboIdDocNumber("431021198101014444")
        .uboIdDocAddress("上海市浦东新区某路")
        .build()))
      .additionInfo(ApplySubjectConfirmCreateRequest.ApplySubConfirmAdditionInfo.builder()
        .confirmMchidList(Collections.singletonList("1900000109"))
        .businessAdditionPics(Collections.singletonList("ADD_MEDIA_1"))
        .businessAdditionMsg("补充材料说明")
        .build())
      .build();

    respJsonRef.set("{\"applyment_id\":\"200000999\"}");
    ApplySubjectConfirmCreateResult res = confirmService.applyment(req);
    assertEquals(res.getApplymentId(), "200000999");
    assertEquals(serialRef.get(), PUBLIC_KEY_ID);

    JsonObject sent = GSON.fromJson(bodyRef.get(), JsonObject.class);
    JsonObject lic = sent.getAsJsonObject("subject_info").getAsJsonObject("business_licence_info");
    assertEquals(lic.get("licence_number").getAsString(), "914201123033363296");
    assertEquals(lic.get("licence_copy").getAsString(), "MEDIA_LIC_1");
    assertEquals(sent.getAsJsonObject("addition_info").get("business_addition_msg").getAsString(), "补充材料说明");
    assertEquals(sent.getAsJsonObject("addition_info").getAsJsonArray("business_addition_pics").get(0).getAsString(), "ADD_MEDIA_1");

    // 验证旧拼写 license_number 仍能被反序列化（向后兼容）
    ApplySubjectConfirmCreateRequest legacyCompat = GSON.fromJson(
      "{\"subject_info\":{\"business_licence_info\":{\"license_number\":\"914201123033363999\",\"license_copy\":\"MEDIA_OLD\"}}}",
      ApplySubjectConfirmCreateRequest.class);
    assertEquals(legacyCompat.getSubjectInfo().getBusinessLicenseInfo().getLicenseNumber(), "914201123033363999");
    assertEquals(legacyCompat.getSubjectInfo().getBusinessLicenseInfo().getLicenseCopy(), "MEDIA_OLD");

    // 验证原始请求未被篡改且敏感信息脱敏
    assertEquals(req.getContactInfo().getName(), "李超管");
    assertEquals(req.getContactInfo().getMobile(), "13900139000");
    assertFalse(req.toString().contains("李超管"));
    assertFalse(req.toString().contains("431021199101012222"));
    assertFalse(req.toString().contains("13900139000"));
    assertFalse(req.toString().contains("李法人"));
    assertFalse(req.toString().contains("广州市天河区某路"));
    assertFalse(req.toString().contains("李受益"));

    // #45/#46/#47 撤销、查询审核结果、查询商户开户意愿确认状态
    respJsonRef.set("{}");
    confirmService.cancelApplyByBusinessCode("SUBJ 01");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/apply4subject/applyment/SUBJ%2001/cancel");

    respJsonRef.set("{\"applyment_state\":\"APPLYMENT_STATE_PASSED\"}");
    ApplySubjectConfirmStateQueryResult stateRes = confirmService.queryApplyStatusByApplymentId("200000999");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/apply4subject/applyment?applyment_id=200000999");
    assertEquals(stateRes.getApplymentState().name(), "APPLYMENT_STATE_PASSED");

    respJsonRef.set("{\"authorize_state\":\"AUTHORIZE_STATE_AUTHORIZED\"}");
    ApplySubjectConfirmMerchantStateQueryResult mchStateRes = confirmService.queryMerchantApplyStatusByMchId("1900000109");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/apply4subject/applyment/merchants/1900000109/state");
    assertEquals(mchStateRes.getApplymentState().name(), "AUTHORIZE_STATE_AUTHORIZED");

    for (String bad : new String[]{null, "", "  ", ".", "..", "a/b"}) {
      try {
        confirmService.cancelApplyByApplymentId(bad);
        fail("非法 applymentId 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("applymentId"));
      }
      try {
        confirmService.queryMerchantApplyStatusByMchId(bad);
        fail("非法 subMchId 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("subMchId"));
      }
    }

    // 日志脱敏校验
    java.lang.reflect.Method isSensitiveV3Url = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("isSensitiveV3Url", String.class);
    isSensitiveV3Url.setAccessible(true);
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/applyment4sub/applyment/"));
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/apply4sub/sub_merchants/1900000109/settlement"));
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/apply4subject/applyment"));
    java.lang.reflect.Method logUrl = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("logUrl", String.class);
    logUrl.setAccessible(true);
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/apply4subject/applyment"), "[applyment]");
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
