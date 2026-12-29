package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.aipay.AiPayCredential;
import com.github.binarywang.wxpay.bean.aipay.AiPayPreorderRequest;
import com.github.binarywang.wxpay.bean.aipay.AiPayPreorderResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
import java.security.Signature;
import java.util.Base64;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * AI 支付（x402 预下单）离线单元测试.
 */
public class AiPayServiceImplTest {

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void joddClientThrowsUnsupportedOperationException() {
    new WxPayServiceJoddHttpImpl().getAiPayService();
  }

  @Test
  public void preorderSignsSkillhubHeaderAndParsesPaymentCode() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair keyPair = generator.generateKeyPair();
    String pem = "-----BEGIN PRIVATE KEY-----\n"
      + Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded())
      + "\n-----END PRIVATE KEY-----";

    AtomicReference<String> methodRef = new AtomicReference<>();
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> authRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();

    CloseableHttpClient mockClient = createMockClient(200, "{\"payment_code\":\"xY9zAbc123def456\"}",
      methodRef, uriRef, authRef, bodyRef);

    AiPayCredential credential = AiPayCredential.newBuilder()
      .developerId("dev_1234567890")
      .pubKeyId("PUBKEY_ABC001")
      .privateKeyPem(pem)
      .httpClient(mockClient)
      .build();

    AiPayPreorderRequest request = AiPayPreorderRequest.newBuilder()
      .paymentRequired(AiPayPreorderRequest.PaymentRequired.newBuilder()
        .skillInfo(AiPayPreorderRequest.SkillInfo.newBuilder()
          .skillId("skill_id")
          .skillVersion("1.0.0")
          .build())
        .payType("GOODS_PAY")
        .payMode("AUTH_AND_PAY")
        .expiresAt("1754208460")
        .payItems(Collections.singletonList(AiPayPreorderRequest.PayItem.newBuilder()
          .productId("product_id")
          .payData(AiPayPreorderRequest.PayData.newBuilder()
            .type("prepay_id")
            .value("wx201410272009395522657a690389285100")
            .build())
          .build()))
        .build())
      .build();

    AiPayPreorderResult result = new WxPayServiceApacheHttpImpl().getAiPayService().preorder(credential, request);

    assertEquals(methodRef.get(), "POST");
    assertEquals(uriRef.get(), "https://aipay.wxpapp.weixin.qq.com/aipay/preorder");
    assertEquals(result.getPaymentCode(), "xY9zAbc123def456");
    assertFalse(credential.toString().contains("PRIVATE KEY"));
    assertFalse(result.toString().contains("xY9zAbc123def456"));
    assertFalse(request.getPaymentRequired().getPayItems().get(0).getPayData().toString()
      .contains("wx201410272009395522657a690389285100"));

    JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
    assertEquals(reqJson.getAsJsonObject("payment_required").get("pay_type").getAsString(), "GOODS_PAY");

    String authHeader = authRef.get();
    assertTrue(authHeader.startsWith("SKILLHUB-SHA256-RSA2048 "));
    String nonceStr = extractParam(authHeader, "nonce_str");
    String timestamp = extractParam(authHeader, "timestamp");
    String signature = extractParam(authHeader, "signature");
    assertEquals(extractParam(authHeader, "developer_platform"), "SKILLHUB");
    assertEquals(extractParam(authHeader, "developer_id"), "dev_1234567890");
    assertEquals(extractParam(authHeader, "pub_key_id"), "PUBKEY_ABC001");

    String signMessage = "POST\n/aipay/preorder\n" + timestamp + "\n" + nonceStr + "\n" + bodyRef.get() + "\n";
    Signature verifier = Signature.getInstance("SHA256withRSA");
    verifier.initVerify(keyPair.getPublic());
    verifier.update(signMessage.getBytes(StandardCharsets.UTF_8));
    assertTrue(verifier.verify(Base64.getDecoder().decode(signature)));
  }

  @Test
  public void preorderPropagatesErrorCodeAndMessage() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair keyPair = generator.generateKeyPair();

    CloseableHttpClient mockClient = createMockClient(400,
      "{\"code\":\"PARAM_ERROR\",\"message\":\"参数校验失败\"}",
      new AtomicReference<>(), new AtomicReference<>(), new AtomicReference<>(), new AtomicReference<>());

    AiPayCredential credential = AiPayCredential.newBuilder()
      .developerId("dev_1")
      .pubKeyId("PUB_1")
      .privateKey(keyPair.getPrivate())
      .httpClient(mockClient)
      .build();

    AiPayPreorderRequest request = AiPayPreorderRequest.newBuilder()
      .paymentRequired(AiPayPreorderRequest.PaymentRequired.newBuilder()
        .skillInfo(AiPayPreorderRequest.SkillInfo.newBuilder().skillId("s1").skillVersion("1.0.0").build())
        .payType("GOODS_PAY")
        .payMode("AUTH_AND_PAY")
        .expiresAt("1754208460")
        .payItems(Collections.singletonList(AiPayPreorderRequest.PayItem.newBuilder()
          .productId("p1")
          .payData(AiPayPreorderRequest.PayData.newBuilder().type("code_url").value("weixin://wxpay/test").build())
          .build()))
        .build())
      .build();

    try {
      new WxPayServiceHttpComponentsImpl().getAiPayService().preorder(credential, request);
      fail("预期抛出 WxPayException");
    } catch (WxPayException e) {
      assertEquals(e.getErrCode(), "PARAM_ERROR");
      assertEquals(e.getErrCodeDes(), "参数校验失败");
      assertTrue(e.getCustomErrorMsg().contains("PARAM_ERROR"));
      assertTrue(e.getMessage().contains("PARAM_ERROR"));
    }
  }

  private static String extractParam(String header, String key) {
    Matcher m = Pattern.compile(key + "=\"([^\"]+)\"").matcher(header);
    assertTrue(m.find(), "missing param: " + key);
    return m.group(1);
  }

  private static CloseableHttpClient createMockClient(int statusCode, String respJson,
                                                      AtomicReference<String> methodRef,
                                                      AtomicReference<String> uriRef,
                                                      AtomicReference<String> authRef,
                                                      AtomicReference<String> bodyRef) {
    return new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        methodRef.set(request.getRequestLine().getMethod());
        uriRef.set(request.getRequestLine().getUri());
        authRef.set(request.getFirstHeader("Authorization").getValue());
        if (request instanceof HttpEntityEnclosingRequest) {
          bodyRef.set(EntityUtils.toString(((HttpEntityEnclosingRequest) request).getEntity(), StandardCharsets.UTF_8));
        }
        return new JsonResponse(statusCode, respJson);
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
    };
  }

  private static class JsonResponse extends BasicHttpResponse implements CloseableHttpResponse {
    JsonResponse(int statusCode, String json) {
      super(HttpVersion.HTTP_1_1, statusCode, statusCode >= 400 ? "Bad Request" : "OK");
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
