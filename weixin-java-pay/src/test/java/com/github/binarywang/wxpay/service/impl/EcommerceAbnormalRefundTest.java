package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.ecommerce.AbnormalRefundRequest;
import com.github.binarywang.wxpay.bean.ecommerce.AbnormalRefundResult;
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
import org.apache.http.ProtocolVersion;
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
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

/**
 * 平台收付通发起异常退款单元测试.
 */
public class EcommerceAbnormalRefundTest {
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_0123456789ABCDEF";

  @Test
  public void applyAbnormalRefundToUserCardEncryptsSensitiveFields() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();

    String respJson = "{"
      + "\"refund_id\":\"50000000382019052709732678859\","
      + "\"out_refund_no\":\"1217752501201407033233368018\","
      + "\"transaction_id\":\"42000000002019052709732678859\","
      + "\"out_trade_no\":\"2019052709732678859\","
      + "\"channel\":\"OTHER_BANKCARD\","
      + "\"user_received_account\":\"工商银行借记卡1234\","
      + "\"create_time\":\"2025-06-06T10:00:00+08:00\","
      + "\"status\":\"PROCESSING\","
      + "\"refund_account\":\"REFUND_SOURCE_SUB_MERCHANT\","
      + "\"funds_account\":\"AVAILABLE\","
      + "\"amount\":{\"refund\":888,\"payer_refund\":888,\"discount_refund\":0,\"currency\":\"CNY\",\"advance\":0,"
      + "\"from\":[{\"account\":\"AVAILABLE\",\"amount\":888}]},"
      + "\"promotion_detail\":[{\"promotion_id\":\"109519\",\"scope\":\"SINGLE\",\"type\":\"DISCOUNT\",\"amount\":10,\"refund_amount\":10}]"
      + "}";

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> serialRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();

      WxPayConfig config = new WxPayConfig();
      config.setPublicKeyId(PUBLIC_KEY_ID);
      config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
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

      AbnormalRefundRequest request = AbnormalRefundRequest.newBuilder()
        .subMchid("1900000109")
        .outRefundNo("1217752501201407033233368018")
        .type("USER_BANK_CARD")
        .bankType("ICBC_DEBIT")
        .bankAccount("6222020000000000000")
        .realName("张三")
        .build();

      AbnormalRefundResult result = service.getEcommerceService().applyAbnormalRefund(
        "50000000382019052709732678859", request);

      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/refunds/50000000382019052709732678859/apply-abnormal-refund");
      assertEquals(serialRef.get(), PUBLIC_KEY_ID);

      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("sub_mchid").getAsString(), "1900000109");
      assertEquals(reqJson.get("type").getAsString(), "USER_BANK_CARD");
      assertEquals(RsaCryptoUtil.decryptOAEP(reqJson.get("bank_account").getAsString(), wechatPayPair.getPrivate()), "6222020000000000000");
      assertEquals(RsaCryptoUtil.decryptOAEP(reqJson.get("real_name").getAsString(), wechatPayPair.getPrivate()), "张三");
      // 不破坏原始请求对象中的明文
      assertEquals(request.getBankAccount(), "6222020000000000000");
      assertEquals(request.getRealName(), "张三");
      // toString() 不得泄露银行卡号与姓名明文
      String reqText = request.toString();
      assertFalse(reqText.contains("6222020000000000000"));
      assertFalse(reqText.contains("张三"));

      assertEquals(result.getRefundId(), "50000000382019052709732678859");
      assertEquals(result.getStatus(), "PROCESSING");
      assertEquals(result.getAmount().getRefund(), Long.valueOf(888L));
      assertEquals(result.getAmount().getFrom().get(0).getAccount(), "AVAILABLE");
      assertEquals(result.getPromotionDetail().get(0).getPromotionId(), "109519");
    }
  }

  @Test
  public void applyAbnormalRefundToMerchantCardAllowsNoCardInfoAndValidatesParams() throws Exception {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId(PUBLIC_KEY_ID);
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) {
        return new JsonResponse(200, "{\"refund_id\":\"r1\",\"status\":\"PROCESSING\"}");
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

    AbnormalRefundResult result = service.getEcommerceService().applyAbnormalRefund("r1",
      AbnormalRefundRequest.newBuilder()
        .subMchid("1900000109")
        .outRefundNo("out1")
        .type("MERCHANT_BANK_CARD")
        .build());
    assertEquals(result.getRefundId(), "r1");

    try {
      service.getEcommerceService().applyAbnormalRefund("r1",
        AbnormalRefundRequest.newBuilder()
          .subMchid("1900000109")
          .outRefundNo("out1")
          .type("USER_BANK_CARD")
          .build());
      fail("退至用户银行卡缺少卡号姓名应拒绝");
    } catch (WxPayException expected) {
      assertNotNull(expected.getMessage());
    }
  }

  private static class JsonResponse extends BasicHttpResponse implements CloseableHttpResponse {
    JsonResponse(int statusCode, String json) {
      super(new ProtocolVersion("HTTP", 1, 1), statusCode, "OK");
      setEntity(new StringEntity(json, StandardCharsets.UTF_8));
      setHeader("Content-Type", "application/json; charset=UTF-8");
    }

    @Override
    public void close() {
    }
  }
}
