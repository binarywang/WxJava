package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.ecommerce.AccountCancelWithdrawApplyRequest;
import com.github.binarywang.wxpay.bean.ecommerce.AccountCancelWithdrawApplyResult;
import com.github.binarywang.wxpay.bean.ecommerce.AccountCancelWithdrawDetailResult;
import com.github.binarywang.wxpay.bean.ecommerce.AccountCancelWithdrawValidateResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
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
import static org.testng.Assert.fail;

/**
 * 平台收付通二级商户注销提现新流程单元测试.
 */
public class EcommerceAccountCancelWithdrawTest {

  @Test
  public void validateAccountCancelWithdrawWorksAcrossHttpClients() throws Exception {
    String respJson = "{"
      + "\"sub_mchid\":\"1900000109\","
      + "\"merchant_state\":\"NORMAL\","
      + "\"validate_result\":\"ALLOW_CANCEL_WITHDRAW\","
      + "\"account_info\":[{\"out_account_type\":\"BASIC_ACCOUNT\",\"amount\":101}],"
      + "\"block_reasons\":[{\"type\":\"CONSUMER_COMPLAINT_UNPROCESSED\",\"description\":\"存在冻结资金\"}]"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>(), new AtomicReference<>());

      AccountCancelWithdrawValidateResult result = service.getEcommerceService()
        .validateAccountCancelWithdraw("1900000109");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/ecommerce/account/apply-cancel-withdraw/validate-cancel/1900000109");
      assertEquals(result.getSubMchid(), "1900000109");
      assertEquals(result.getMerchantState(), "NORMAL");
      assertEquals(result.getValidateResult(), "ALLOW_CANCEL_WITHDRAW");
      assertEquals(result.getAccountInfo().get(0).getAmount(), Long.valueOf(101L));
      assertEquals(result.getBlockReasons().get(0).getType(), "CONSUMER_COMPLAINT_UNPROCESSED");
    }

    try {
      new WxPayServiceApacheHttpImpl().getEcommerceService().validateAccountCancelWithdraw("..");
      fail("非法 subMchid 应被拒绝");
    } catch (WxPayException expected) {
      // expected
    }
  }

  @Test
  public void applyAccountCancelWithdrawEncryptsSensitiveCopyWithoutMutatingInput() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();
    String respJson = "{\"applyment_id\":\"X202410241010125346\",\"out_request_no\":\"P202410241010125346\"}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> serialRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, serialRef, bodyRef);
      service.getConfig().setPublicKeyId("PUB_KEY_ID_TEST");
      service.getConfig().setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), "PUB_KEY_ID_TEST"));

      AccountCancelWithdrawApplyRequest request = AccountCancelWithdrawApplyRequest.newBuilder()
        .subMchid("1900000109")
        .outRequestNo("P202410241010125346")
        .withdraw("APPLY_WITHDRAW")
        .payeeInfo(AccountCancelWithdrawApplyRequest.PayeeInfo.newBuilder()
          .accountType("ACCOUNT_TYPE_PERSONAL")
          .bankAccountInfo(AccountCancelWithdrawApplyRequest.BankAccountInfo.newBuilder()
            .accountName("张三敏感")
            .accountBank("招商银行")
            .accountNumber("6225880111112222")
            .build())
          .identityInfo(AccountCancelWithdrawApplyRequest.IdentityInfo.newBuilder()
            .idDocType("IDENTIFICATION_TYPE_ID_CARD")
            .identificationName("张三敏感")
            .identificationNo("440301199001011234")
            .build())
          .build())
        .proofMedias(Collections.singletonList(AccountCancelWithdrawApplyRequest.ProofMedia.newBuilder()
          .proofMediaType("WITHDRAWAL_APPLICATION")
          .proofMedia("MEDIA_ID_001")
          .build()))
        .build();

      AccountCancelWithdrawApplyResult result = service.getEcommerceService().applyAccountCancelWithdraw(request);

      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/account/apply-cancel-withdraw");
      assertEquals(serialRef.get(), "PUB_KEY_ID_TEST");
      assertEquals(result.getApplymentId(), "X202410241010125346");

      // 确保调用方原对象未受加密原地修改影响且 toString 排除敏感字段
      assertEquals(request.getPayeeInfo().getBankAccountInfo().getAccountName(), "张三敏感");
      assertFalse(request.toString().contains("张三敏感"));
      assertFalse(request.toString().contains("6225880111112222"));
      assertFalse(request.toString().contains("440301199001011234"));
      assertFalse(request.getPayeeInfo().toString().contains("张三敏感"));
      assertFalse(request.getPayeeInfo().getBankAccountInfo().toString().contains("6225880111112222"));
      assertFalse(request.getPayeeInfo().getIdentityInfo().toString().contains("440301199001011234"));

      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      JsonObject payee = reqJson.getAsJsonObject("payee_info");
      String encAccountName = payee.getAsJsonObject("bank_account_info").get("account_name").getAsString();
      String encAccountNo = payee.getAsJsonObject("bank_account_info").get("account_number").getAsString();
      String encIdName = payee.getAsJsonObject("identity_info").get("identification_name").getAsString();
      String encIdNo = payee.getAsJsonObject("identity_info").get("identification_no").getAsString();
      assertNotEquals(encAccountName, "张三敏感");
      assertNotEquals(encAccountNo, "6225880111112222");
      assertEquals(RsaCryptoUtil.decryptOAEP(encAccountName, wechatPayPair.getPrivate()), "张三敏感");
      assertEquals(RsaCryptoUtil.decryptOAEP(encAccountNo, wechatPayPair.getPrivate()), "6225880111112222");
      assertEquals(RsaCryptoUtil.decryptOAEP(encIdName, wechatPayPair.getPrivate()), "张三敏感");
      assertEquals(RsaCryptoUtil.decryptOAEP(encIdNo, wechatPayPair.getPrivate()), "440301199001011234");
    }
  }

  @Test
  public void queryAccountCancelWithdrawByOutRequestNoWorksAndExcludesConfirmUrlToString() throws Exception {
    String respJson = "{"
      + "\"applyment_id\":\"X202410241010125346\","
      + "\"out_request_no\":\"P202410241010125346\","
      + "\"cancel_state\":\"FUND_PROCESSING\","
      + "\"cancel_state_description\":\"资金处理中\","
      + "\"withdraw\":\"APPLY_WITHDRAW\","
      + "\"withdraw_state\":\"WITHDRAW_PROCESSING\","
      + "\"withdraw_state_description\":\"提现处理中\","
      + "\"account_withdraw_result\":[{\"out_account_type\":\"BASIC_ACCOUNT\",\"pay_state\":\"PAY_SUCCEED\",\"state_description\":\"付款成功\"}],"
      + "\"modify_time\":\"2015-05-20T13:29:35+08:00\","
      + "\"sub_mchid\":\"1900000109\","
      + "\"account_info\":[{\"out_account_type\":\"BASIC_ACCOUNT\",\"amount\":101}],"
      + "\"confirm_cancel\":{\"confirm_cancel_url\":\"https://pay.weixin.qq.com/cancel?token=SECRET_CONFIRM\"}"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>(), new AtomicReference<>());

      AccountCancelWithdrawDetailResult result = service.getEcommerceService()
        .queryAccountCancelWithdrawByOutRequestNo("P202410241010125346");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/ecommerce/account/apply-cancel-withdraw/out-request-no/P202410241010125346");
      assertEquals(result.getCancelState(), "FUND_PROCESSING");
      assertEquals(result.getAccountWithdrawResult().get(0).getPayState(), "PAY_SUCCEED");
      assertEquals(result.getConfirmCancel().getConfirmCancelUrl(),
        "https://pay.weixin.qq.com/cancel?token=SECRET_CONFIRM");
      assertFalse(result.toString().contains("SECRET_CONFIRM"));
      assertFalse(result.getConfirmCancel().toString().contains("SECRET_CONFIRM"));
    }
  }

  @Test
  public void queryAccountCancelWithdrawByApplymentIdWorksAcrossHttpClients() throws Exception {
    String respJson = "{"
      + "\"applyment_id\":\"X202410241010125346\","
      + "\"out_request_no\":\"P202410241010125346\","
      + "\"cancel_state\":\"FINISH\","
      + "\"cancel_state_description\":\"注销完成\","
      + "\"sub_mchid\":\"1900000109\""
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>(), new AtomicReference<>());

      AccountCancelWithdrawDetailResult result = service.getEcommerceService()
        .queryAccountCancelWithdrawByApplymentId("X202410241010125346");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/ecommerce/account/apply-cancel-withdraw/applyment-id/X202410241010125346");
      assertEquals(result.getApplymentId(), "X202410241010125346");
      assertEquals(result.getCancelState(), "FINISH");
    }
  }

  protected static void configureMock(WxPayService service, String respJson,
                                      AtomicReference<String> methodRef, AtomicReference<String> uriRef,
                                      AtomicReference<String> serialRef, AtomicReference<String> bodyRef) {
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId("PUB_KEY_ID_TEST");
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
