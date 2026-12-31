package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.invoice.BuyerInformation;
import com.github.binarywang.wxpay.bean.invoice.CardTemplateRequest;
import com.github.binarywang.wxpay.bean.invoice.CardTemplateResult;
import com.github.binarywang.wxpay.bean.invoice.DevelopmentConfigRequest;
import com.github.binarywang.wxpay.bean.invoice.DevelopmentConfigResult;
import com.github.binarywang.wxpay.bean.invoice.GeneralInvoiceRequest;
import com.github.binarywang.wxpay.bean.invoice.IndustryInvoiceRequest;
import com.github.binarywang.wxpay.bean.invoice.InviteMerchantQuery;
import com.github.binarywang.wxpay.bean.invoice.InviteMerchantResult;
import com.github.binarywang.wxpay.bean.invoice.InviteUrlRequest;
import com.github.binarywang.wxpay.bean.invoice.InviteUrlResult;
import com.github.binarywang.wxpay.bean.invoice.InvoiceFileUploadRequest;
import com.github.binarywang.wxpay.bean.invoice.PassengerTransportInvoiceRequest;
import com.github.binarywang.wxpay.bean.invoice.ReverseInvoiceRequest;
import com.github.binarywang.wxpay.bean.invoice.TitleUrlRequest;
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
import org.apache.http.util.EntityUtils;
import org.testng.annotations.Test;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 微信支付服务商电子发票 V3 契约、新增字段、加密与脱敏单元测试.
 */
public class PartnerInvoiceV3AuditTest {
  private static final Gson GSON = new GsonBuilder().create();
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_INV_001";

  @Test
  public void shouldHandleInviteUrlEncryptLinksSpecialCardSubtractTaxAndMasking() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();

    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> serialRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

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
          bodyRef.set(EntityUtils.toString(((HttpEntityEnclosingRequest) request).getEntity(), StandardCharsets.UTF_8));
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

    // #24 获取开通邀请链接：副本加密 operate_user、支持 taxpayer_id、请求带 Wechatpay-Serial、toString 脱敏
    InviteUrlRequest inviteReq = new InviteUrlRequest();
    inviteReq.setTaxpayerId("91440300TESTTAX01");
    inviteReq.setOperationType("AUTH_BINDING");
    inviteReq.setFapiaoMode("TENCENT_DIGITAL_TAX");
    inviteReq.setFapiaoAbilityTypeList(Collections.singletonList("BASE_ABILITY"));
    inviteReq.setOperateUser("张三操作员");
    inviteReq.setInviteCode("INV_001");
    respJsonRef.set("{\"invite_url\":\"https://wxacurl.cn/inv\"}");

    InviteUrlResult inviteRes = service.getPartnerInvoiceService().getInviteUrl(inviteReq);
    assertEquals(inviteRes.getInviteUrl(), "https://wxacurl.cn/inv");
    assertEquals(serialRef.get(), PUBLIC_KEY_ID);
    assertTrue(uriRef.get().contains("taxpayer_id=91440300TESTTAX01"));
    assertEquals(inviteReq.getOperateUser(), "张三操作员");
    assertFalse(inviteReq.toString().contains("张三操作员"));
    assertFalse(inviteReq.toString().contains("91440300TESTTAX01"));
    String encOp = uriRef.get().split("operate_user=")[1].split("&")[0];
    assertEquals(RsaCryptoUtil.decryptOAEP(URLDecoder.decode(encOp, "UTF-8"), wechatPayPair.getPrivate()), "张三操作员");

    // #24 过滤 fapiaoAbilityTypeList 中的空白与 null 元素；全空白时跳过参数拼接
    InviteUrlRequest filterReq = new InviteUrlRequest();
    filterReq.setOperationType("AUTH_BINDING");
    filterReq.setFapiaoAbilityTypeList(Arrays.asList("", "  ", "BASE_ABILITY", null, "SPECIAL_ABILITY"));
    service.getPartnerInvoiceService().getInviteUrl(filterReq);
    assertTrue(uriRef.get().contains("fapiao_ability_type_list=BASE_ABILITY%2CSPECIAL_ABILITY"));

    filterReq.setFapiaoAbilityTypeList(Arrays.asList("", "   ", null));
    service.getPartnerInvoiceService().getInviteUrl(filterReq);
    assertFalse(uriRef.get().contains("fapiao_ability_type_list"));

    // #25 获取邀请商户信息：验证 links 对象的 next/prev/self 反序列化与 Merchant.taxId 脱敏
    InviteMerchantQuery merchantQuery = new InviteMerchantQuery();
    merchantQuery.setQueryTimeStart("2026-12-01T00:00:00+08:00");
    merchantQuery.setQueryTimeEnd("2026-12-05T00:00:00+08:00");
    merchantQuery.setOffset(0);
    merchantQuery.setLimit(10);
    merchantQuery.setMchInviteStatus("MCH_INVITE_SUCC");
    respJsonRef.set("{\"total_count\":1,\"offset\":0,\"limit\":10,"
      + "\"links\":{\"next\":\"https://api.mch.weixin.qq.com/next\",\"prev\":\"https://api.mch.weixin.qq.com/prev\",\"self\":\"https://api.mch.weixin.qq.com/self\"},"
      + "\"mch_invite_result_list\":[{\"sub_mchid\":\"1900000109\",\"tax_id\":\"SECRET_TAX_999\",\"mch_invite_status\":\"MCH_INVITE_SUCC\"}]}");
    InviteMerchantResult listRes = service.getPartnerInvoiceService().listInviteMerchants(merchantQuery);
    assertNotNull(listRes.getLinks());
    assertEquals(listRes.getLinks().getNext(), "https://api.mch.weixin.qq.com/next");
    assertEquals(listRes.getMchInviteResultList().get(0).getTaxId(), "SECRET_TAX_999");
    assertFalse(listRes.getMchInviteResultList().get(0).toString().contains("SECRET_TAX_999"));

    // #26 创建电子发票卡券模板：验证 special_fapiao_card_id
    respJsonRef.set("{\"card_appid\":\"wx123\",\"card_id\":\"CARD_1\",\"special_fapiao_card_id\":\"SP_CARD_1\"}");
    CardTemplateResult cardRes = service.getPartnerInvoiceService().createCardTemplate(new CardTemplateRequest());
    assertEquals(cardRes.getSpecialFapiaoCardId(), "SP_CARD_1");

    // #27 配置开发选项
    respJsonRef.set("{\"callback_url\":\"https://example.com/cb\"}");
    DevelopmentConfigResult devRes = service.getPartnerInvoiceService().updateDevelopmentConfig(new DevelopmentConfigRequest());
    assertEquals(devRes.getCallbackUrl(), "https://example.com/cb");

    // #28/#29 抬头链接与抬头查询（TitleUrlRequest 脱敏 openid）
    TitleUrlRequest titleReq = new TitleUrlRequest();
    titleReq.setSubMchid("1900000109");
    titleReq.setFapiaoApplyId("APP_1");
    titleReq.setSource("WEB");
    titleReq.setAppid("wx123");
    titleReq.setOpenid("secret_title_openid");
    titleReq.setTotalAmount(100);
    assertFalse(titleReq.toString().contains("secret_title_openid"));
    respJsonRef.set("{\"type\":\"INDIVIDUAL\",\"name\":\"张三\",\"phone\":\"cipher_phone\",\"email\":\"cipher_email\"}");
    BuyerInformation buyerRes = service.getPartnerInvoiceService().getUserTitle("1900000109", "WITH_WECHATPAY", "APP_1");
    assertEquals(buyerRes.getName(), "张三");
    assertFalse(buyerRes.toString().contains("cipher_phone"));
    assertFalse(buyerRes.toString().contains("cipher_email"));

    // #30/#31/#32/#33 开具发票：验证 subtract_tax_levy_code 与敏感字段脱敏
    GeneralInvoiceRequest genReq = new GeneralInvoiceRequest();
    GeneralInvoiceRequest.FapiaoInformation genInfo = new GeneralInvoiceRequest.FapiaoInformation();
    genInfo.setBillingPersonId("BP_SECRET_001");
    genInfo.setBillingPerson("*伟 1234");
    genInfo.setSubtractTaxLevyCode("SELL_USED_FIXED_ASSETS");
    genReq.setFapiaoInformation(genInfo);
    service.getPartnerInvoiceService().issueGeneralInvoice(genReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/fapiao-applications/issue-general");
    JsonObject genJson = GSON.fromJson(bodyRef.get(), JsonObject.class);
    assertEquals(genJson.getAsJsonObject("fapiao_information").get("subtract_tax_levy_code").getAsString(), "SELL_USED_FIXED_ASSETS");
    assertFalse(genInfo.toString().contains("BP_SECRET_001"));
    assertFalse(genInfo.toString().contains("*伟 1234"));

    service.getPartnerInvoiceService().issueRealEstateLeasingInvoice(new IndustryInvoiceRequest());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/fapiao-applications/real-estate-leasing");
    service.getPartnerInvoiceService().issueRefinedOilInvoice(new IndustryInvoiceRequest());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/fapiao-applications/issue-refined-oil");

    PassengerTransportInvoiceRequest ptReq = new PassengerTransportInvoiceRequest();
    PassengerTransportInvoiceRequest.FapiaoInformation ptInfo = new PassengerTransportInvoiceRequest.FapiaoInformation();
    ptInfo.setBillingPersonId("PT_BP_001");
    ptInfo.setBillingPerson("*敏 5678");
    ptInfo.setSubtractTaxLevyCode("WAIVE_1_PERCENT_REDUCED_RATE");
    PassengerTransportInvoiceRequest.PassengerInformation passenger = new PassengerTransportInvoiceRequest.PassengerInformation();
    passenger.setName("王旅客");
    passenger.setCertificateNumber("cipher_cert_001");
    PassengerTransportInvoiceRequest.InvoiceItem ptItem = new PassengerTransportInvoiceRequest.InvoiceItem();
    ptItem.setPassengerInformation(passenger);
    ptInfo.setItems(Collections.singletonList(ptItem));
    ptReq.setFapiaoInformation(ptInfo);
    service.getPartnerInvoiceService().issuePassengerTransportInvoice(ptReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/fapiao-applications/issue-passenger-transport");
    assertFalse(ptInfo.toString().contains("PT_BP_001"));
    assertFalse(ptInfo.toString().contains("*敏 5678"));
    assertFalse(passenger.toString().contains("王旅客"));
    assertFalse(passenger.toString().contains("cipher_cert_001"));

    // #34/#35 冲红与文件下载路径穿越拒绝
    for (String bad : new String[]{null, "", "  ", ".", "..", "a/b"}) {
      try {
        service.getPartnerInvoiceService().getInvoice(bad, "1900000109", null);
        fail("非法 fapiaoApplyId 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("fapiaoApplyId"));
      }
      try {
        ReverseInvoiceRequest rev = new ReverseInvoiceRequest();
        rev.setFapiaoApplyId(bad);
        service.getPartnerInvoiceService().reverseInvoice(rev);
        fail("非法 reverse fapiaoApplyId 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("fapiaoApplyId"));
      }
      try {
        service.getPartnerInvoiceService().getInvoiceFileDownloadInfo(bad, "1900000109", null);
        fail("非法 download info fapiaoApplyId 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("fapiaoApplyId"));
      }
      try {
        service.getPartnerInvoiceService().getSubMerchantInvoiceStatus(bad);
        fail("非法 subMchId 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("subMchId"));
      }
    }

    // 入口空参防护
    try {
      service.getPartnerInvoiceService().getUserTitleUrl(null);
      fail("getUserTitleUrl null 参数应当被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      service.getPartnerInvoiceService().listInviteMerchants(null);
      fail("listInviteMerchants null 参数应当被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      service.getPartnerInvoiceService().uploadInvoiceFile(null);
      fail("uploadInvoiceFile null 参数应当被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      service.getPartnerInvoiceService().uploadInvoiceFile(new InvoiceFileUploadRequest());
      fail("uploadInvoiceFile 缺失 file 应当被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("文件"));
    }

    // 日志脱敏
    java.lang.reflect.Method isSensitiveV3Url = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("isSensitiveV3Url", String.class);
    isSensitiveV3Url.setAccessible(true);
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/user-title"));
    java.lang.reflect.Method logUrl = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("logUrl", String.class);
    logUrl.setAccessible(true);
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/fapiao-applications/issue-general"), "[new-tax-control-fapiao]");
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
