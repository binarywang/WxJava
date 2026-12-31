package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingBillV3Request;
import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingReceiverV3Request;
import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingReturnV3Request;
import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingUnfreezeV3Request;
import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingV3Request;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingBillV3Result;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingMerchantRatioQueryV3Result;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingOrderAmountQueryV3Result;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingReceiverV3Result;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingReturnV3Result;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingUnfreezeV3Result;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingV3Result;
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
 * 微信支付 V3 分账接口契约、加密与脱敏单元测试.
 */
public class ProfitSharingV3AuditTest {
  private static final Gson GSON = new GsonBuilder().create();
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_PS_001";

  @Test
  public void shouldEncryptReceiverNameAndMaskSensitiveFields() throws Exception {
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
        resp.setEntity(new StringEntity(respJsonRef.get(), ContentType.APPLICATION_JSON));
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

    ProfitSharingV3Request.Receiver receiver = new ProfitSharingV3Request.Receiver();
    receiver.setType("PERSONAL_OPENID");
    receiver.setAccount("secret_ps_openid_01");
    receiver.setName("张三");
    receiver.setAmount(100);
    receiver.setDescription("分账测试");

    ProfitSharingV3Request request = ProfitSharingV3Request.newBuilder()
      .appid("wx123")
      .transactionId("42000000001")
      .outOrderNo("PS_OUT_001")
      .unfreezeUnsplit(false)
      .receivers(Collections.singletonList(receiver))
      .build();

    respJsonRef.set("{"
      + "\"transaction_id\":\"42000000001\","
      + "\"out_order_no\":\"PS_OUT_001\","
      + "\"order_id\":\"30084507401\","
      + "\"state\":\"FINISHED\","
      + "\"receivers\":[{\"type\":\"PERSONAL_OPENID\",\"account\":\"secret_ps_openid_01\",\"amount\":100,\"result\":\"CLOSED\",\"fail_reason\":\"RECEIVER_RECEIPT_LIMIT\"}]"
      + "}");

    ProfitSharingV3Result result = service.getProfitSharingService().profitSharingV3(request);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/profitsharing/orders");
    assertEquals(serialRef.get(), PUBLIC_KEY_ID);

    JsonObject reqJson = GSON.fromJson(bodyRef.get(), JsonObject.class);
    String encName = reqJson.getAsJsonArray("receivers").get(0).getAsJsonObject().get("name").getAsString();
    assertEquals(RsaCryptoUtil.decryptOAEP(encName, wechatPayPair.getPrivate()), "张三");
    assertEquals(receiver.getName(), "张三");

    assertFalse(request.toString().contains("张三"));
    assertFalse(request.toString().contains("secret_ps_openid_01"));
    assertEquals(result.getReceivers().get(0).getFailReason(), "RECEIVER_RECEIPT_LIMIT");
    assertFalse(result.toString().contains("secret_ps_openid_01"));

    ProfitSharingReceiverV3Request addReq = ProfitSharingReceiverV3Request.newBuilder()
      .appid("wx123")
      .type("PERSONAL_OPENID")
      .account("secret_add_openid")
      .name("李四")
      .relationType("USER")
      .build();
    respJsonRef.set("{\"type\":\"PERSONAL_OPENID\",\"account\":\"secret_add_openid\",\"name\":\"cipher_name\",\"relation_type\":\"USER\"}");
    ProfitSharingReceiverV3Result addRes = service.getProfitSharingService().addReceiverV3(addReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/profitsharing/receivers/add");
    assertEquals(addReq.getName(), "李四");
    assertFalse(addReq.toString().contains("李四"));
    assertFalse(addReq.toString().contains("secret_add_openid"));
    assertEquals(addRes.getName(), "cipher_name");
    assertFalse(addRes.toString().contains("cipher_name"));
    assertFalse(addRes.toString().contains("secret_add_openid"));
  }

  @Test
  public void shouldHandleNonEncryptedApisWithoutVerifierAndValidateParams() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) {
        uriRef.set(request.getRequestLine().getUri());
        BasicHttpResponse resp = new BasicHttpResponse(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
        resp.setEntity(new StringEntity(respJsonRef.get(), ContentType.APPLICATION_JSON));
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

    respJsonRef.set("{\"type\":\"MERCHANT_ID\",\"account\":\"1900000109\"}");
    ProfitSharingReceiverV3Request delReq = ProfitSharingReceiverV3Request.newBuilder()
      .appid("wx123")
      .type("MERCHANT_ID")
      .account("1900000109")
      .build();
    service.getProfitSharingService().removeReceiverV3(delReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/profitsharing/receivers/delete");

    respJsonRef.set("{\"order_id\":\"o1\",\"out_order_no\":\"oo1\",\"state\":\"FINISHED\",\"receivers\":[{\"account\":\"secret_u_openid\",\"fail_reason\":\"PAYER_ACCOUNT_ABNORMAL\"}]}");
    ProfitSharingUnfreezeV3Request unfreezeReq = new ProfitSharingUnfreezeV3Request();
    unfreezeReq.setTransactionId("tx1");
    unfreezeReq.setOutOrderNo("oo1");
    unfreezeReq.setDescription("解冻");
    ProfitSharingUnfreezeV3Result unfreezeRes = service.getProfitSharingService().profitSharingUnfreeze(unfreezeReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/profitsharing/orders/unfreeze");
    assertEquals(unfreezeRes.getReceivers().get(0).getFailReason(), "PAYER_ACCOUNT_ABNORMAL");
    assertFalse(unfreezeRes.toString().contains("secret_u_openid"));

    respJsonRef.set("{\"order_id\":\"o1\",\"out_return_no\":\"ret1\",\"result\":\"FAILED\",\"fail_reason\":\"BALANCE_NOT_ENOUGH\"}");
    ProfitSharingReturnV3Request retReq = ProfitSharingReturnV3Request.newBuilder()
      .outOrderNo("oo1").outReturnNo("ret1").returnMchid("1900000109").amount(10L).description("回退").build();
    ProfitSharingReturnV3Result retRes = service.getProfitSharingService().profitSharingReturnV3(retReq);
    assertEquals(retRes.getFailReason(), "BALANCE_NOT_ENOUGH");

    respJsonRef.set("{\"transaction_id\":\"tx1\",\"unsplit_amount\":500}");
    ProfitSharingOrderAmountQueryV3Result amtRes = service.getProfitSharingService().profitSharingUnsplitAmountQueryV3("tx1");
    assertEquals(amtRes.getUnsplitAmount(), "500");

    respJsonRef.set("{\"sub_mchid\":\"sub1\",\"max_ratio\":3000}");
    ProfitSharingMerchantRatioQueryV3Result ratioRes = service.getProfitSharingService().profitSharingMerchantRatioQueryV3("sub1");
    assertEquals(ratioRes.getMaxRatio(), Integer.valueOf(3000));

    respJsonRef.set("{\"download_url\":\"https://api.mch.weixin.qq.com/v3/billdownload/file?token=x\",\"hash_type\":\"SHA1\",\"hash_value\":\"h1\"}");
    ProfitSharingBillV3Result billRes = service.getProfitSharingService().profitSharingBill(
      ProfitSharingBillV3Request.newBuilder().billDate("2025-09-29").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/profitsharing/bills?bill_date=2025-09-29");
    assertEquals(billRes.getHashType(), "SHA1");

    try {
      service.getProfitSharingService().profitSharingUnsplitAmountQueryV3("..");
      fail("非法路径参数应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("transactionId"));
    }

    // P2-3: ProfitSharingNotifyV3Result 脱敏 Receiver.account
    com.github.binarywang.wxpay.bean.profitsharing.notify.ProfitSharingNotifyV3Result notifyResult = GSON.fromJson(
      "{\"mchid\":\"1900000109\",\"transaction_id\":\"420000001\",\"order_id\":\"300845\",\"out_order_no\":\"OO_1\","
        + "\"receiver\":{\"type\":\"PERSONAL_OPENID\",\"account\":\"secret_notify_openid\",\"amount\":100,\"description\":\"分账\"}}",
      com.github.binarywang.wxpay.bean.profitsharing.notify.ProfitSharingNotifyV3Result.class);
    assertEquals(notifyResult.getReceiver().getAccount(), "secret_notify_openid");
    assertFalse(notifyResult.toString().contains("secret_notify_openid"));
    assertFalse(notifyResult.getReceiver().toString().contains("secret_notify_openid"));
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
