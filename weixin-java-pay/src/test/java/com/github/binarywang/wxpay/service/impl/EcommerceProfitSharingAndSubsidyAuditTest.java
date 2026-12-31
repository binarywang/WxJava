package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.ecommerce.ProfitSharingOrdersUnSplitAmountRequest;
import com.github.binarywang.wxpay.bean.ecommerce.ProfitSharingOrdersUnSplitAmountResult;
import com.github.binarywang.wxpay.bean.ecommerce.ProfitSharingQueryRequest;
import com.github.binarywang.wxpay.bean.ecommerce.ProfitSharingReceiverRequest;
import com.github.binarywang.wxpay.bean.ecommerce.ProfitSharingReceiverResult;
import com.github.binarywang.wxpay.bean.ecommerce.ProfitSharingRequest;
import com.github.binarywang.wxpay.bean.ecommerce.ProfitSharingResult;
import com.github.binarywang.wxpay.bean.ecommerce.ReturnOrdersQueryRequest;
import com.github.binarywang.wxpay.bean.ecommerce.ReturnOrdersRequest;
import com.github.binarywang.wxpay.bean.ecommerce.ReturnOrdersResult;
import com.github.binarywang.wxpay.bean.ecommerce.SubsidiesCancelRequest;
import com.github.binarywang.wxpay.bean.ecommerce.SubsidiesCancelResult;
import com.github.binarywang.wxpay.bean.ecommerce.SubsidiesCreateRequest;
import com.github.binarywang.wxpay.bean.ecommerce.SubsidiesCreateResult;
import com.github.binarywang.wxpay.bean.ecommerce.SubsidiesReturnRequest;
import com.github.binarywang.wxpay.bean.ecommerce.SubsidiesReturnResult;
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
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 平台收付通分账与补差 V3 契约、加密与脱敏单元测试.
 */
public class EcommerceProfitSharingAndSubsidyAuditTest {
  private static final Gson GSON = new GsonBuilder().create();
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_EC_001";

  @Test
  public void shouldHandleEcommerceProfitSharingEncryptReturnAndMasking() throws Exception {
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

    ProfitSharingRequest.Receiver receiver = new ProfitSharingRequest.Receiver();
    receiver.setType("PERSONAL_OPENID");
    receiver.setReceiverAccount("secret_ec_openid_01");
    receiver.setReceiverName("王小二");
    receiver.setAmount(100);
    receiver.setDescription("平台分账");

    ProfitSharingRequest psReq = new ProfitSharingRequest();
    psReq.setAppid("wx123");
    psReq.setSubMchid("1900000109");
    psReq.setTransactionId("42000000001");
    psReq.setOutOrderNo("EC_PS_001");
    psReq.setFinish(false);
    psReq.setReceivers(Collections.singletonList(receiver));

    respJsonRef.set("{"
      + "\"sub_mchid\":\"1900000109\","
      + "\"transaction_id\":\"42000000001\","
      + "\"out_order_no\":\"EC_PS_001\","
      + "\"order_id\":\"30084507401\","
      + "\"status\":\"FINISHED\","
      + "\"receivers\":[{\"type\":\"PERSONAL_OPENID\",\"receiver_account\":\"secret_ec_openid_01\",\"amount\":100,\"result\":\"CLOSED\",\"fail_reason\":\"RECEIVER_REAL_NAME_NOT_VERIFIED\",\"detail_id\":\"d1\"}]"
      + "}");

    ProfitSharingResult psRes = service.getEcommerceService().profitSharing(psReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/orders");
    assertEquals(serialRef.get(), PUBLIC_KEY_ID);
    JsonObject psJson = GSON.fromJson(bodyRef.get(), JsonObject.class);
    String encName = psJson.getAsJsonArray("receivers").get(0).getAsJsonObject().get("receiver_name").getAsString();
    assertEquals(RsaCryptoUtil.decryptOAEP(encName, wechatPayPair.getPrivate()), "王小二");
    assertEquals(receiver.getReceiverName(), "王小二");
    assertFalse(psReq.toString().contains("王小二"));
    assertFalse(psReq.toString().contains("secret_ec_openid_01"));
    assertEquals(psRes.getReceivers().get(0).getFailReason(), "RECEIVER_REAL_NAME_NOT_VERIFIED");
    assertFalse(psRes.toString().contains("secret_ec_openid_01"));

    // 新增接收方：明文 name 走普通 postV3，不强求 Wechatpay-Serial
    ProfitSharingReceiverRequest addPlain = new ProfitSharingReceiverRequest();
    addPlain.setAppid("wx123");
    addPlain.setType("MERCHANT_ID");
    addPlain.setAccount("1900000109");
    addPlain.setName("某商户有限公司");
    addPlain.setRelationType("SUPPLIER");
    respJsonRef.set("{\"type\":\"MERCHANT_ID\",\"account\":\"1900000109\"}");
    ProfitSharingReceiverResult addRes = service.getEcommerceService().addReceivers(addPlain);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/receivers/add");
    JsonObject addPlainJson = GSON.fromJson(bodyRef.get(), JsonObject.class);
    assertEquals(addPlainJson.get("name").getAsString(), "某商户有限公司");
    assertFalse(addPlainJson.has("encrypted_name"));
    assertFalse(addPlain.toString().contains("1900000109"));
    assertFalse(addPlain.toString().contains("某商户有限公司"));
    assertFalse(addRes.toString().contains("1900000109"));

    // 新增接收方：传入 encryptedName 时自动 RSA 加密并附带 Wechatpay-Serial
    ProfitSharingReceiverRequest addEnc = new ProfitSharingReceiverRequest();
    addEnc.setAppid("wx123");
    addEnc.setType("PERSONAL_OPENID");
    addEnc.setAccount("secret_rec_openid");
    addEnc.setEncryptedName("李小四");
    addEnc.setRelationType("OTHERS");
    service.getEcommerceService().addReceivers(addEnc);
    assertEquals(serialRef.get(), PUBLIC_KEY_ID);
    JsonObject encJson = GSON.fromJson(bodyRef.get(), JsonObject.class);
    assertEquals(RsaCryptoUtil.decryptOAEP(encJson.get("encrypted_name").getAsString(), wechatPayPair.getPrivate()), "李小四");
    assertEquals(addEnc.getEncryptedName(), "李小四");
    assertFalse(addEnc.toString().contains("李小四"));

    // P2-5: 纯空白 encryptedName 在副本上清理，不传给服务端且不篡改原请求
    ProfitSharingReceiverRequest addBlankEnc = new ProfitSharingReceiverRequest();
    addBlankEnc.setAppid("wx123");
    addBlankEnc.setType("MERCHANT_ID");
    addBlankEnc.setAccount("1900000109");
    addBlankEnc.setName("测试商户");
    addBlankEnc.setEncryptedName("   ");
    addBlankEnc.setRelationType("SUPPLIER");
    service.getEcommerceService().addReceivers(addBlankEnc);
    JsonObject blankPayload = GSON.fromJson(bodyRef.get(), JsonObject.class);
    assertFalse(blankPayload.has("encrypted_name"));
    assertEquals(addBlankEnc.getEncryptedName(), "   ");

    // 分账回退含 transaction_id
    respJsonRef.set("{\"sub_mchid\":\"1900000109\",\"order_id\":\"300845\",\"out_order_no\":\"EC_PS_001\",\"out_return_no\":\"RET_01\",\"return_mchid\":\"1900000110\",\"amount\":50,\"return_no\":\"R3008\",\"result\":\"FAILED\",\"fail_reason\":\"PAYER_ACCOUNT_ABNORMAL\",\"finish_time\":\"2026-01-01T00:00:00+08:00\",\"transaction_id\":\"42000000001\"}");
    ReturnOrdersRequest retReq = ReturnOrdersRequest.builder()
      .subMchid("1900000109")
      .outOrderNo("EC_PS_001")
      .outReturnNo("RET_01")
      .returnMchid("1900000110")
      .amount(50)
      .description("回退")
      .transactionId("42000000001")
      .build();
    ReturnOrdersResult retRes = service.getEcommerceService().returnOrders(retReq);
    assertEquals(retRes.getTransactionId(), "42000000001");
    assertEquals(retRes.getFailReason(), "PAYER_ACCOUNT_ABNORMAL");

    ReturnOrdersQueryRequest retQuery = ReturnOrdersQueryRequest.builder()
      .subMchid("1900000109")
      .outOrderNo("EC_PS_001")
      .outReturnNo("RET_01")
      .build();
    ReturnOrdersResult retQueryRes = service.getEcommerceService().queryReturnOrders(retQuery);
    assertEquals(retQueryRes.getTransactionId(), "42000000001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/returnorders?sub_mchid=1900000109&out_order_no=EC_PS_001&out_return_no=RET_01");

    respJsonRef.set("{\"transaction_id\":\"42000000001\",\"unsplit_amount\":900}");
    ProfitSharingOrdersUnSplitAmountRequest unsplitReq = new ProfitSharingOrdersUnSplitAmountRequest();
    unsplitReq.setTransactionId("42000000001");
    ProfitSharingOrdersUnSplitAmountResult unsplitRes = service.getEcommerceService().queryProfitSharingOrdersUnsplitAmount(unsplitReq);
    assertEquals(unsplitRes.getUnsplitAmount(), Integer.valueOf(900));

    try {
      service.getEcommerceService().queryProfitSharing(new ProfitSharingQueryRequest());
      fail("缺失必填参数应抛出 WxPayException");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
  }

  @Test
  public void shouldHandleSubsidiesCreateReturnNewFieldsAndCancel() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        uriRef.set(request.getRequestLine().getUri());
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

    // 1. 请求补差（校验 out_subsidy_no 响应字段）
    SubsidiesCreateRequest createReq = new SubsidiesCreateRequest();
    createReq.setSubMchid("1900000109");
    createReq.setTransactionId("42000000001");
    createReq.setAmount(100);
    createReq.setDescription("平台补差");
    createReq.setOutSubsidyNo("SUB_OUT_001");
    respJsonRef.set("{\"sub_mchid\":\"1900000109\",\"transaction_id\":\"42000000001\",\"subsidy_id\":\"SUB_ID_001\",\"description\":\"平台补差\",\"amount\":100,\"result\":\"SUCCESS\",\"success_time\":\"2026-12-24T10:00:00+08:00\",\"out_subsidy_no\":\"SUB_OUT_001\"}");

    SubsidiesCreateResult createRes = service.getEcommerceService().subsidiesCreate(createReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/subsidies/create");
    assertEquals(createRes.getOutSubsidyNo(), "SUB_OUT_001");
    assertEquals(createRes.getSubsidyId(), "SUB_ID_001");

    // 2. 请求补差回退（校验新增 subsidy_id 与 from 字段请求序列化和响应反序列化）
    SubsidiesReturnRequest.From reqFrom = new SubsidiesReturnRequest.From();
    reqFrom.setAccount("AVAILABLE");
    reqFrom.setAmount(50);
    SubsidiesReturnRequest retReq = new SubsidiesReturnRequest();
    retReq.setSubMchid("1900000109");
    retReq.setOutOrderNo("SUB_RET_001");
    retReq.setTransactionId("42000000001");
    retReq.setRefundId("50000000001");
    retReq.setAmount(50);
    retReq.setDescription("补差回退");
    retReq.setSubsidyId("SUB_ID_001");
    retReq.setFrom(Collections.singletonList(reqFrom));

    respJsonRef.set("{\"sub_mchid\":\"1900000109\",\"transaction_id\":\"42000000001\",\"subsidy_refund_id\":\"SR_001\",\"refund_id\":\"50000000001\",\"out_order_no\":\"SUB_RET_001\",\"amount\":50,\"description\":\"补差回退\",\"result\":\"SUCCESS\",\"success_time\":\"2026-12-24T11:00:00+08:00\",\"subsidy_id\":\"SUB_ID_001\",\"from\":[{\"account\":\"AVAILABLE\",\"amount\":50}]}");
    SubsidiesReturnResult retRes = service.getEcommerceService().subsidiesReturn(retReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/subsidies/return");
    JsonObject retJson = GSON.fromJson(bodyRef.get(), JsonObject.class);
    assertEquals(retJson.get("subsidy_id").getAsString(), "SUB_ID_001");
    assertEquals(retJson.getAsJsonArray("from").get(0).getAsJsonObject().get("account").getAsString(), "AVAILABLE");
    assertEquals(retJson.getAsJsonArray("from").get(0).getAsJsonObject().get("amount").getAsInt(), 50);
    assertEquals(retRes.getSubsidyId(), "SUB_ID_001");
    assertEquals(retRes.getFrom().get(0).getAccount(), "AVAILABLE");
    assertEquals(retRes.getFrom().get(0).getAmount(), Integer.valueOf(50));

    // 3. 取消补差
    SubsidiesCancelRequest cancelReq = new SubsidiesCancelRequest();
    cancelReq.setSubMchid("1900000109");
    cancelReq.setTransactionId("42000000001");
    cancelReq.setDescription("取消补差");
    respJsonRef.set("{\"sub_mchid\":\"1900000109\",\"transaction_id\":\"42000000001\",\"result\":\"SUCCESS\",\"description\":\"取消补差\"}");
    SubsidiesCancelResult cancelRes = service.getEcommerceService().subsidiesCancel(cancelReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/subsidies/cancel");
    assertEquals(cancelRes.getResult(), "SUCCESS");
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
