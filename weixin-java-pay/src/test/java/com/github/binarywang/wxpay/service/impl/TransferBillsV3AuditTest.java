package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.transfer.PreTransferWithAuthorizationRequest;
import com.github.binarywang.wxpay.bean.transfer.PreTransferWithAuthorizationResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsAfterAuthorizationRequest;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsAfterAuthorizationResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsCancelResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsGetResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsRequest;
import com.github.binarywang.wxpay.bean.transfer.UserConfirmAuthorizationRequest;
import com.github.binarywang.wxpay.bean.transfer.UserConfirmAuthorizationResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.constant.WxPayConstants;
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
 * 商家转账新版与免确认模式契约、加密、脱敏及路径校验单元测试.
 */
public class TransferBillsV3AuditTest {
  private static final Gson GSON = new GsonBuilder().create();
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_TR_001";

  @Test
  public void shouldEncryptUserNameWithoutMutatingRequestAndMaskAllSensitiveBeans() throws Exception {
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

    TransferBillsRequest billsReq = TransferBillsRequest.newBuilder()
      .appid("wx123")
      .outBillNo("BILL001")
      .transferSceneId("1000")
      .openid("secret_tr_openid_01")
      .userName("王五")
      .transferAmount(250000)
      .transferRemark("大额转账")
      .userRecvStyle(TransferBillsRequest.UserRecvStyle.newBuilder()
        .type(WxPayConstants.UserRecvStyleType.CONFIRM_PAGE)
        .build())
      .transferSceneReportInfos(Collections.singletonList(
        TransferBillsRequest.TransferSceneReportInfo.newBuilder()
          .infoType("活动名称").infoContent("测试").build()))
      .build();

    respJsonRef.set("{\"out_bill_no\":\"BILL001\",\"transfer_bill_no\":\"TB001\",\"create_time\":\"2026-12-25T10:00:00+08:00\",\"state\":\"WAIT_USER_CONFIRM\",\"package_info\":\"pkg1\"}");
    service.getTransferService().transferBills(billsReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/fund-app/mch-transfer/transfer-bills");
    assertEquals(serialRef.get(), PUBLIC_KEY_ID);
    JsonObject reqJson = GSON.fromJson(bodyRef.get(), JsonObject.class);
    assertEquals(RsaCryptoUtil.decryptOAEP(reqJson.get("user_name").getAsString(), wechatPayPair.getPrivate()), "王五");
    assertEquals(billsReq.getUserName(), "王五");
    assertFalse(billsReq.toString().contains("secret_tr_openid_01"));
    assertFalse(billsReq.toString().contains("王五"));

    PreTransferWithAuthorizationRequest preReq = PreTransferWithAuthorizationRequest.newBuilder()
      .appid("wx123")
      .outBillNo("BILL002")
      .transferSceneId("1000")
      .openid("secret_pre_openid")
      .userName("赵六")
      .transferAmount(250000)
      .transferRemark("转账并授权")
      .authorizationInfo(PreTransferWithAuthorizationRequest.AuthorizationInfo.newBuilder()
        .userDisplayName("secret_nick_01")
        .outAuthorizationNo("AUTH001")
        .authorizationNotifyUrl("https://example.com/notify")
        .build())
      .build();
    respJsonRef.set("{\"out_bill_no\":\"BILL002\",\"transfer_bill_no\":\"TB002\",\"state\":\"WAIT_USER_CONFIRM\",\"user_display_name\":\"secret_nick_01\",\"out_authorization_no\":\"AUTH001\"}");
    PreTransferWithAuthorizationResult preRes = service.getTransferService().transferBillsWithAuthorization(preReq);
    assertEquals(preReq.getUserName(), "赵六");
    assertFalse(preReq.toString().contains("secret_pre_openid"));
    assertFalse(preReq.toString().contains("赵六"));
    assertFalse(preReq.toString().contains("secret_nick_01"));
    assertFalse(preRes.toString().contains("secret_nick_01"));

    TransferBillsAfterAuthorizationRequest afterReq = TransferBillsAfterAuthorizationRequest.newBuilder()
      .appid("wx123")
      .outBillNo("BILL003")
      .transferSceneId("1000")
      .userName("钱七")
      .transferAmount(250000)
      .transferRemark("授权后转账")
      .authorizationId("AUTH_ID_01")
      .build();
    respJsonRef.set("{\"mch_id\":\"1900000109\",\"out_bill_no\":\"BILL003\",\"transfer_bill_no\":\"TB003\",\"state\":\"SUCCESS\",\"openid\":\"secret_after_openid\",\"user_name\":\"cipher_user_name\"}");
    TransferBillsAfterAuthorizationResult afterRes = service.getTransferService().transferBillsAfterAuthorization(afterReq);
    assertEquals(afterReq.getUserName(), "钱七");
    assertFalse(afterReq.toString().contains("钱七"));
    assertFalse(afterRes.toString().contains("secret_after_openid"));
    assertFalse(afterRes.toString().contains("cipher_user_name"));

    TransferBillsGetResult getRes = GSON.fromJson(
      "{\"out_bill_no\":\"BILL001\",\"state\":\"SUCCESS\",\"openid\":\"secret_get_openid\",\"user_name\":\"cipher_get_name\"}",
      TransferBillsGetResult.class);
    assertFalse(getRes.toString().contains("secret_get_openid"));
    assertFalse(getRes.toString().contains("cipher_get_name"));

    UserConfirmAuthorizationRequest authReq = UserConfirmAuthorizationRequest.newBuilder()
      .outAuthorizationNo("AUTH002")
      .appid("wx123")
      .openid("secret_auth_openid")
      .transferSceneId("1000")
      .userDisplayName("secret_auth_nick")
      .authorizationNotifyUrl("https://example.com/auth")
      .sceneInfo(UserConfirmAuthorizationRequest.SceneInfo.newBuilder()
        .clientIp("10.0.0.88")
        .deviceId("DEV_SECRET_001")
        .deviceType("IOS")
        .build())
      .build();
    assertFalse(authReq.toString().contains("secret_auth_openid"));
    assertFalse(authReq.toString().contains("secret_auth_nick"));
    assertFalse(authReq.toString().contains("10.0.0.88"));
    assertFalse(authReq.toString().contains("DEV_SECRET_001"));

    UserConfirmAuthorizationResult authRes = GSON.fromJson(
      "{\"out_authorization_no\":\"AUTH002\",\"state\":\"TAKING_EFFECT\",\"openid\":\"secret_res_openid\",\"user_display_name\":\"secret_res_nick\"}",
      UserConfirmAuthorizationResult.class);
    assertEquals(authRes.getState(), WxPayConstants.UserConfirmAuthorizationState.TAKING_EFFECT);
    assertFalse(authRes.toString().contains("secret_res_openid"));
    assertFalse(authRes.toString().contains("secret_res_nick"));
  }

  @Test
  public void shouldValidatePathParamsAndRejectMissingCertificateWhenEncrypting() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>("{\"out_bill_no\":\"BILL 01\",\"transfer_bill_no\":\"TB01\",\"state\":\"CANCELLED\"}");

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

    TransferBillsCancelResult cancelRes = service.getTransferService().transformBillsCancel("BILL 01");
    assertEquals(cancelRes.getState(), "CANCELLED");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/fund-app/mch-transfer/transfer-bills/out-bill-no/BILL%2001/cancel");

    for (String bad : new String[]{null, "", "  ", ".", "..", "a/b"}) {
      try {
        service.getTransferService().getBillsByOutBillNo(bad);
        fail("非法 outBillNo 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("outBillNo"));
      }
      try {
        service.getTransferService().getBillsByTransferBillNo(bad);
        fail("非法 transferBillNo 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("transferBillNo"));
      }
      try {
        service.getTransferService().closeUserConfirmAuthorization(bad);
        fail("非法 outAuthorizationNo 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("outAuthorizationNo"));
      }
    }

    try {
      service.getTransferService().transferBills(TransferBillsRequest.newBuilder()
        .appid("wx123")
        .outBillNo("B1")
        .transferSceneId("1000")
        .openid("o1")
        .userName("未配置证书姓名")
        .transferAmount(200000)
        .transferRemark("test")
        .build());
      fail("存在 userName 但未配置证书时应抛出 WxPayException");
    } catch (WxPayException expected) {
      assertFalse(expected.getMessage().isEmpty());
    }

    config.setVerifier(new com.github.binarywang.wxpay.v3.auth.Verifier() {
      @Override
      public boolean verify(String serialNumber, byte[] message, String signature) {
        return false;
      }

      @Override
      public java.security.cert.X509Certificate getValidCertificate() {
        return null;
      }
    });
    try {
      service.getTransferService().transferBills(TransferBillsRequest.newBuilder()
        .appid("wx123")
        .outBillNo("B1")
        .transferSceneId("1000")
        .openid("o1")
        .userName("未配置证书姓名")
        .transferAmount(200000)
        .transferRemark("test")
        .build());
      fail("存在 userName 且有效证书为空时应抛出 WxPayException");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("证书"));
    }

    assertEquals(WxPayConstants.UserConfirmAuthorizationCloseReason.CLOSE_VIA_MCH_API, "CLOSE_VIA_MCH_API");
    assertEquals(WxPayConstants.UserRecvStyleType.RED_PACKET, "RED_PACKET");

    // P2-3: UserAuthorizationStatusResult 脱敏 openid，以及剩余查询/关单接口路径校验与编码
    com.github.binarywang.wxpay.bean.transfer.UserAuthorizationStatusResult statusRes = GSON.fromJson(
      "{\"appid\":\"wx123\",\"mch_id\":\"1900000109\",\"openid\":\"secret_status_openid\",\"authorization_state\":\"AUTHORIZED\"}",
      com.github.binarywang.wxpay.bean.transfer.UserAuthorizationStatusResult.class);
    assertEquals(statusRes.getOpenid(), "secret_status_openid");
    assertFalse(statusRes.toString().contains("secret_status_openid"));

    respJsonRef.set("{}");
    service.getTransferService().getUserAuthorizationStatus("openid with space", null);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/fund-app/mch-transfer/authorization/openid/openid%20with%20space");

    for (String bad : new String[]{null, "", "  ", ".", "..", "a/b"}) {
      try {
        service.getTransferService().getUserAuthorizationStatus(bad, "1005");
        fail("非法 openid 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("openid"));
      }
      try {
        service.getTransferService().getReservationTransferBatchByOutBatchNo(bad, false, null, null, null);
        fail("非法 outBatchNo 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("outBatchNo"));
      }
      try {
        service.getTransferService().getReservationTransferBatchByReservationBatchNo(bad, false, null, null, null);
        fail("非法 reservationBatchNo 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("reservationBatchNo"));
      }
      try {
        service.getTransferService().closeReservationTransferBatch(bad);
        fail("非法 closeReservationTransferBatch outBatchNo 应当被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("outBatchNo"));
      }
    }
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
