package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.ecommerce.RiskWithdrawApplyRequest;
import com.github.binarywang.wxpay.bean.ecommerce.RiskWithdrawApplyResult;
import com.github.binarywang.wxpay.bean.ecommerce.RiskWithdrawQueryResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.http.Header;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.HttpVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotEquals;

/**
 * 已注销商户可用余额提现（withdrawl-apply）单元测试.
 */
public class EcommerceRiskWithdrawTest {

  @Test
  public void applyRiskWithdrawEncryptsSensitiveCopyWithoutMutatingInput() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();
    String respJson = "{\"applyment_id\":\"20220101332222\",\"out_request_no\":\"1234567\"}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> serialRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, wechatPayPair, methodRef, uriRef, serialRef, bodyRef);

      RiskWithdrawApplyRequest request = RiskWithdrawApplyRequest.newBuilder()
        .subMchid("1900000109")
        .outAccountType("BASIC_ACCOUNT")
        .amount(1000L)
        .outRequestNo("1234567")
        .payeeType("CONTRIBUTION_MERCHANT")
        .payeeMchid("1900000109")
        .payeeInfo(RiskWithdrawApplyRequest.PayeeInfo.newBuilder()
          .accountType("ACCOUNT_TYPE_PERSONAL")
          .bankAccountInfo(RiskWithdrawApplyRequest.BankAccountInfo.newBuilder()
            .accountName("李四敏感")
            .accountBank("工商银行")
            .bankName("中国工商银行深圳高新园支行")
            .accountNumber("6222020111112222")
            .build())
          .identityInfo(RiskWithdrawApplyRequest.IdentityInfo.newBuilder()
            .idDocType("IDENTIFICATION_TYPE_IDCARD")
            .identificationName("李四敏感")
            .identificationNo("440301199102021234")
            .build())
          .build())
        .proofMediaList(RiskWithdrawApplyRequest.ProofMediaList.newBuilder()
          .proofPayeeMedia(Collections.singletonList(RiskWithdrawApplyRequest.ProofPayeeMedia.newBuilder()
            .proofMediaType("PAYEE_ID_CARD")
            .proofMedia("MEDIA_ID_001")
            .build()))
          .build())
        .additionalMaterials(RiskWithdrawApplyRequest.AdditionalMaterials.newBuilder()
          .additionalMedia(Collections.singletonList("MEDIA_ADD_001"))
          .build())
        .build();

      RiskWithdrawApplyResult result = service.getEcommerceService().applyRiskWithdraw(request);

      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/mch_operate/risk/withdrawl-apply");
      assertEquals(serialRef.get(), "PUB_KEY_ID_TEST");
      assertEquals(result.getApplymentId(), "20220101332222");

      assertEquals(request.getPayeeInfo().getBankAccountInfo().getAccountName(), "李四敏感");
      assertFalse(request.toString().contains("李四敏感"));
      assertFalse(request.toString().contains("6222020111112222"));
      assertFalse(request.toString().contains("440301199102021234"));

      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      JsonObject payee = reqJson.getAsJsonObject("payee_info");
      String encAccountName = payee.getAsJsonObject("bank_account_info").get("account_name").getAsString();
      String encAccountNo = payee.getAsJsonObject("bank_account_info").get("account_number").getAsString();
      String encIdName = payee.getAsJsonObject("identity_info").get("identification_name").getAsString();
      String encIdNo = payee.getAsJsonObject("identity_info").get("identification_no").getAsString();
      assertNotEquals(encAccountName, "李四敏感");
      assertEquals(RsaCryptoUtil.decryptOAEP(encAccountName, wechatPayPair.getPrivate()), "李四敏感");
      assertEquals(RsaCryptoUtil.decryptOAEP(encAccountNo, wechatPayPair.getPrivate()), "6222020111112222");
      assertEquals(RsaCryptoUtil.decryptOAEP(encIdName, wechatPayPair.getPrivate()), "李四敏感");
      assertEquals(RsaCryptoUtil.decryptOAEP(encIdNo, wechatPayPair.getPrivate()), "440301199102021234");
    }
  }

  @Test
  public void queryRiskWithdrawByOutRequestNoWorksAcrossHttpClients() throws Exception {
    String respJson = "{"
      + "\"withdrawl_apply\":{"
      + "\"applyment_id\":\"20220101332222\","
      + "\"out_request_no\":\"1234567\","
      + "\"state\":\"SUBMITTED\","
      + "\"fail_reason\":\"银行卡信息有误\","
      + "\"modify_time\":\"2015-05-20T13:29:35+08:00\""
      + "}"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, null, methodRef, uriRef, new AtomicReference<>(), new AtomicReference<>());

      RiskWithdrawQueryResult result = service.getEcommerceService().queryRiskWithdrawByOutRequestNo("1234567");
      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/mch_operate/risk/withdrawl-apply/out-request-no/1234567");
      assertEquals(result.getWithdrawlApply().getApplymentId(), "20220101332222");
      assertEquals(result.getWithdrawlApply().getState(), "SUBMITTED");
    }
  }

  @Test
  public void queryRiskWithdrawByApplymentIdWorksAcrossHttpClients() throws Exception {
    String respJson = "{"
      + "\"withdrawl_apply\":{"
      + "\"applyment_id\":\"20220101332222\","
      + "\"out_request_no\":\"1234567\","
      + "\"state\":\"PAY_SUCCEED\","
      + "\"modify_time\":\"2015-05-20T13:29:35+08:00\""
      + "}"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, null, methodRef, uriRef, new AtomicReference<>(), new AtomicReference<>());

      RiskWithdrawQueryResult result = service.getEcommerceService().queryRiskWithdrawByApplymentId("20220101332222");
      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/mch_operate/risk/withdrawl-apply/applyment-id/20220101332222");
      assertEquals(result.getWithdrawlApply().getOutRequestNo(), "1234567");
      assertEquals(result.getWithdrawlApply().getState(), "PAY_SUCCEED");
    }
  }

  protected static void configureMock(WxPayService service, String respJson, KeyPair wechatPayPair,
                                      AtomicReference<String> methodRef, AtomicReference<String> uriRef,
                                      AtomicReference<String> serialRef, AtomicReference<String> bodyRef) {
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId("PUB_KEY_ID_TEST");
    if (wechatPayPair != null) {
      config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), "PUB_KEY_ID_TEST"));
    }
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        methodRef.set(request.getRequestLine().getMethod());
        uriRef.set(request.getRequestLine().getUri());
        Header serial = request.getFirstHeader("Wechatpay-Serial");
        serialRef.set(serial == null ? null : serial.getValue());
        if (request instanceof HttpEntityEnclosingRequest) {
          bodyRef.set(EntityUtils.toString(((HttpEntityEnclosingRequest) request).getEntity(), StandardCharsets.UTF_8));
        }
        return new JsonResponse(200, respJson);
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
  }

  private static class JsonResponse extends BasicHttpResponse implements CloseableHttpResponse {
    JsonResponse(int statusCode, String json) {
      super(HttpVersion.HTTP_1_1, statusCode, "OK");
      setHeader("Content-Type", "application/json; charset=UTF-8");
      setEntity(new StringEntity(json, StandardCharsets.UTF_8));
    }

    @Override
    public Locale getLocale() {
      return Locale.CHINA;
    }

    @Override
    public void close() {
    }
  }
}
