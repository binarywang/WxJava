package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.transfer.PreTransferWithAuthorizationRequest;
import com.github.binarywang.wxpay.bean.transfer.PreTransferWithAuthorizationResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsAfterAuthorizationRequest;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsAfterAuthorizationResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsNotifyResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsRequest;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsResult;
import com.github.binarywang.wxpay.bean.transfer.UserAuthorizationNotifyResult;
import com.github.binarywang.wxpay.bean.transfer.UserConfirmAuthorizationRequest;
import com.github.binarywang.wxpay.bean.transfer.UserConfirmAuthorizationResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;

@Test
public class TransferUserAuthorizationApiCompatibilityTest {

  private static final String BASE_URL = "https://api.mch.weixin.qq.com";

  /**
   * 验证新增接口不会改变原有 transferBills 发起转账接口路径.
   */
  public void shouldKeepTransferBillsApiPathUnchanged() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    TransferBillsResult result = transferService.transferBills(TransferBillsRequest.newBuilder()
      .appid("wxf636efh567hg4356")
      .outBillNo("plfk2020042013")
      .transferSceneId("1000")
      .openid("o-MYE42l80oelYMDE34nYD456Xoy")
      .transferAmount(400000)
      .transferRemark("新会员开通有礼")
      .build());

    Assert.assertEquals(handler.lastPostWithSerialUrl, BASE_URL + "/v3/fund-app/mch-transfer/transfer-bills");
    Assert.assertFalse(handler.lastPostWithSerialBody.contains("authorization_info"));
    Assert.assertFalse(handler.lastPostWithSerialBody.contains("user_recv_style"));
    Assert.assertEquals(result.getPackageInfo(), "transfer-package");
  }

  /**
   * 验证发起转账时用户收款样式及类型按微信接口字段名发送。
   */
  public void shouldSendUserRecvStyleInTransferBillsRequest() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    transferService.transferBills(TransferBillsRequest.newBuilder()
      .appid("wxf636efh567hg4356")
      .outBillNo("plfk2020042014")
      .transferSceneId("1000")
      .openid("o-MYE42l80oelYMDE34nYD456Xoy")
      .transferAmount(100)
      .transferRemark("活动奖励")
      .userRecvStyle(TransferBillsRequest.UserRecvStyle.newBuilder()
        .type("RED_PACKET")
        .build())
      .build());

    JsonObject body = new Gson().fromJson(handler.lastPostWithSerialBody, JsonObject.class);
    Assert.assertEquals(handler.lastPostWithSerialUrl, BASE_URL + "/v3/fund-app/mch-transfer/transfer-bills");
    Assert.assertEquals(body.getAsJsonObject("user_recv_style").get("type").getAsString(), "RED_PACKET");
  }

  /**
   * 验证“发起转账并完成免确认收款授权”使用独立接口路径和授权参数.
   */
  public void shouldUseTransferBillsWithAuthorizationPathAndPayload() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    PreTransferWithAuthorizationResult result = transferService.transferBillsWithAuthorization(
      PreTransferWithAuthorizationRequest.newBuilder()
        .appid("wxf636efh567hg4356")
        .outBillNo("plfk2020042013")
        .transferSceneId("1000")
        .openid("o-MYE42l80oelYMDE34nYD456Xoy")
        .transferAmount(400000)
        .transferRemark("新会员开通有礼")
        .authorizationInfo(PreTransferWithAuthorizationRequest.AuthorizationInfo.newBuilder()
          .userDisplayName("wx_123456")
          .outAuthorizationNo("auth2020042013")
          .authorizationNotifyUrl("https://www.weixin.qq.com/wxpay/auth.php")
          .build())
        .build());

    Assert.assertEquals(handler.lastPostWithSerialUrl,
      BASE_URL + "/v3/fund-app/mch-transfer/transfer-bills/pre-transfer-with-authorization");
    Assert.assertTrue(handler.lastPostWithSerialBody.contains("\"authorization_info\""));
    Assert.assertTrue(handler.lastPostWithSerialBody.contains("\"out_authorization_no\":\"auth2020042013\""));
    Assert.assertEquals(result.getUserDisplayName(), "wx_123456");
    Assert.assertEquals(result.getOutAuthorizationNo(), "auth2020042013");
    Assert.assertEquals(result.getPackageInfo(), "pre-transfer-package");
  }

  /**
   * 验证转账并授权接口会在本地拦截缺失的免确认收款授权信息.
   */
  public void shouldRejectMissingAuthorizationInfo() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    try {
      transferService.transferBillsWithAuthorization(PreTransferWithAuthorizationRequest.newBuilder()
        .appid("wxf636efh567hg4356")
        .outBillNo("plfk2020042013")
        .build());
      Assert.fail("缺少authorizationInfo时应抛出WxPayException");
    } catch (WxPayException e) {
      Assert.assertTrue(e.getMessage().contains("authorizationInfo"));
    }
    Assert.assertNull(handler.lastPostWithSerialUrl);
  }

  /**
   * 验证免确认收款授权信息内部字段不能为空.
   */
  public void shouldRejectBlankAuthorizationInfoFields() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    try {
      transferService.transferBillsWithAuthorization(PreTransferWithAuthorizationRequest.newBuilder()
        .appid("wxf636efh567hg4356")
        .outBillNo("plfk2020042013")
        .authorizationInfo(PreTransferWithAuthorizationRequest.AuthorizationInfo.newBuilder()
          .userDisplayName("wx_123456")
          .outAuthorizationNo("")
          .authorizationNotifyUrl("https://www.weixin.qq.com/wxpay/auth.php")
          .build())
        .build());
      Assert.fail("authorizationInfo内部字段为空时应抛出WxPayException");
    } catch (WxPayException e) {
      Assert.assertTrue(e.getMessage().contains("outAuthorizationNo"));
    }
    Assert.assertNull(handler.lastPostWithSerialUrl);
  }

  /**
   * 验证“用户授权后转账”使用独立接口路径和授权单号参数.
   */
  public void shouldUseTransferBillsAfterAuthorizationPathAndPayload() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    TransferBillsAfterAuthorizationResult result = transferService.transferBillsAfterAuthorization(
      TransferBillsAfterAuthorizationRequest.newBuilder()
        .appid("wxf636efh567hg4356")
        .outBillNo("plfk2020042014")
        .transferSceneId("1000")
        .transferAmount(400000)
        .transferRemark("新会员开通有礼")
        .authorizationId("201202504101000123456789012")
        .outAuthorizationNo("auth2020042013")
        .build());

    Assert.assertEquals(handler.lastPostWithSerialUrl,
      BASE_URL + "/v3/fund-app/mch-transfer/transfer-bills/transfer");
    Assert.assertTrue(handler.lastPostWithSerialBody.contains("\"authorization_id\":\"201202504101000123456789012\""));
    Assert.assertTrue(handler.lastPostWithSerialBody.contains("\"out_authorization_no\":\"auth2020042013\""));
    Assert.assertFalse(handler.lastPostWithSerialBody.contains("\"openid\""));
    Assert.assertEquals(result.getState(), "SUCCESS");
    Assert.assertEquals(result.getTransferAmount(), Integer.valueOf(400000));
    Assert.assertEquals(result.getOpenid(), "o-MYE42l80oelYMDE34nYD456Xoy");
  }

  /**
   * 验证用户授权后转账至少需要一个授权单号标识.
   */
  public void shouldRejectMissingAuthorizationIdentifiers() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    try {
      transferService.transferBillsAfterAuthorization(TransferBillsAfterAuthorizationRequest.newBuilder()
        .appid("wxf636efh567hg4356")
        .outBillNo("plfk2020042014")
        .build());
      Assert.fail("缺少授权单号标识时应抛出WxPayException");
    } catch (WxPayException e) {
      Assert.assertTrue(e.getMessage().contains("authorizationId"));
    }
    Assert.assertNull(handler.lastPostWithSerialUrl);
  }

  /**
   * 验证“发起免确认收款授权”只创建授权申请，并返回用于调起授权页的 package_info.
   */
  public void shouldUseUserConfirmAuthorizationPathAndPayload() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    UserConfirmAuthorizationResult result = transferService.userConfirmAuthorization(
      UserConfirmAuthorizationRequest.newBuilder()
        .outAuthorizationNo("auth2020042013")
        .appid("wxf636efh567hg4356")
        .openid("o-MYE42l80oelYMDE34nYD456Xoy")
        .transferSceneId("1000")
        .userDisplayName("wx_123456")
        .userRecvPerception("现金奖励")
        .authorizationNotifyUrl("https://www.weixin.qq.com/wxpay/auth.php")
        .sceneInfo(UserConfirmAuthorizationRequest.SceneInfo.newBuilder()
          .clientIp("113.84.136.9")
          .deviceId("8d67f169fe104008cd20b72573a0c8c9")
          .deviceType("IOS")
          .build())
        .build());

    Assert.assertEquals(handler.lastPostUrl, BASE_URL + "/v3/fund-app/mch-transfer/user-confirm-authorization");
    Assert.assertTrue(handler.lastPostBody.contains("\"scene_info\""));
    Assert.assertTrue(handler.lastPostBody.contains("\"device_type\":\"IOS\""));
    Assert.assertEquals(result.getState(), "WAIT_USER_CONFIRM");
    Assert.assertEquals(result.getPackageInfo(), "authorization-package");
  }

  /**
   * 验证商户侧授权单号查询免确认收款授权结果接口路径和响应字段.
   */
  public void shouldGetUserConfirmAuthorizationByOutAuthorizationNo() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    UserConfirmAuthorizationResult result = transferService.getUserConfirmAuthorizationByOutAuthorizationNo(
      "auth2020042013", true);

    Assert.assertEquals(handler.lastGetUrl,
      BASE_URL + "/v3/fund-app/mch-transfer/user-confirm-authorization/out-authorization-no/auth2020042013"
        + "?is_display_authorization=true");
    Assert.assertEquals(result.getState(), "TAKING_EFFECT");
    Assert.assertEquals(result.getAuthorizationId(), "201202504101000123456789012");
    Assert.assertEquals(result.getTransferSceneId(), "1000");
    Assert.assertEquals(result.getPackageInfo(), "authorization-package");
  }

  /**
   * 验证解除免确认收款授权接口路径和关闭信息解析.
   */
  public void shouldCloseUserConfirmAuthorization() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    UserConfirmAuthorizationResult result = transferService.closeUserConfirmAuthorization("auth2020042013");

    Assert.assertEquals(handler.lastPostUrl,
      BASE_URL + "/v3/fund-app/mch-transfer/user-confirm-authorization/out-authorization-no/auth2020042013/close");
    Assert.assertEquals(handler.lastPostBody, "");
    Assert.assertEquals(result.getState(), "CLOSED");
    Assert.assertNotNull(result.getCloseInfo());
    Assert.assertEquals(result.getCloseInfo().getCloseReason(), "CLOSE_VIA_MCH_API");
  }

  /**
   * 验证查询和解除授权接口会拦截空的商户侧授权单号.
   */
  public void shouldRejectBlankOutAuthorizationNoForAuthorizationQueryAndClose() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    try {
      transferService.getUserConfirmAuthorizationByOutAuthorizationNo(" ", true);
      Assert.fail("查询授权结果缺少outAuthorizationNo时应抛出WxPayException");
    } catch (WxPayException e) {
      Assert.assertTrue(e.getMessage().contains("outAuthorizationNo"));
    }
    try {
      transferService.closeUserConfirmAuthorization("");
      Assert.fail("解除授权缺少outAuthorizationNo时应抛出WxPayException");
    } catch (WxPayException e) {
      Assert.assertTrue(e.getMessage().contains("outAuthorizationNo"));
    }
    Assert.assertNull(handler.lastGetUrl);
    Assert.assertNull(handler.lastPostUrl);
  }

  /**
   * 验证免确认收款授权结果通知会复用微信支付V3通知解析能力，并绑定正确的结果类型.
   */
  public void shouldParseUserAuthorizationNotifyResult() throws Exception {
    RequestCaptureHandler handler = new RequestCaptureHandler();
    TransferServiceImpl transferService = new TransferServiceImpl(handler.createWxPayService());

    UserAuthorizationNotifyResult result = transferService.parseUserAuthorizationNotifyResult("{\"id\":\"notify-id\"}", null);

    Assert.assertEquals(handler.lastNotifyResultType, UserAuthorizationNotifyResult.class);
    Assert.assertEquals(handler.lastNotifyDataType, UserAuthorizationNotifyResult.DecryptNotifyResult.class);
    Assert.assertEquals(result.getResult().getOutAuthorizationNo(), "auth2020042013");
    Assert.assertEquals(result.getResult().getAuthorizationId(), "201202504101000123456789012");
    Assert.assertEquals(result.getResult().getState(), "TAKING_EFFECT");
    Assert.assertEquals(result.getResult().getAuthorizeTime(), "2015-05-20T13:29:35.120+08:00");
  }

  /**
   * 验证商家转账回调与免确认收款授权关闭回调的真签名验签、GCM解密、新增字段映射及脱敏.
   */
  public void shouldVerifyDecryptTransferBillsAndAuthorizationCloseNotifications() throws Exception {
    String publicKeyId = "PUB_KEY_ID_TRANSFER_TEST";
    String apiV3Key = "0123456789abcdef0123456789abcdef";
    KeyPair wechatPayPair = generateRsaKeyPair();
    KeyPair wrongPair = generateRsaKeyPair();

    JsonObject billPlain = new JsonObject();
    billPlain.addProperty("mch_id", "1900001109");
    billPlain.addProperty("out_bill_no", "plfk2020042013");
    billPlain.addProperty("transfer_bill_no", "1330000071100999991182020050700019480001");
    billPlain.addProperty("state", "SUCCESS");
    billPlain.addProperty("transfer_amount", 2000);
    billPlain.addProperty("openid", "transfer_openid_secret");
    billPlain.addProperty("create_time", "2015-05-20T13:29:35+08:00");
    billPlain.addProperty("update_time", "2023-08-15T20:33:22+08:00");
    billPlain.addProperty("payment_method_type", "CFT");

    String nonce = "123456789012";
    String aad = "mch_payment";
    String billCipher = encryptAesGcm(billPlain.toString(), aad, nonce, apiV3Key);
    String billBody = buildNotifyJson("MCHTRANSFER.BILL.FINISHED", billCipher, nonce, aad);
    SignatureHeader billHeader = signNotify(billBody, wechatPayPair.getPrivate(), publicKeyId);
    SignatureHeader badBillHeader = signNotify(billBody, wrongPair.getPrivate(), publicKeyId);

    JsonObject closeInfo = new JsonObject();
    closeInfo.addProperty("close_time", "2025-05-20T14:00:00+08:00");
    closeInfo.addProperty("close_reason", "USER_CLOSE");

    JsonObject authPlain = new JsonObject();
    authPlain.addProperty("out_authorization_no", "auth2020042013");
    authPlain.addProperty("appid", "102022609");
    authPlain.addProperty("openid", "auth_openid_secret");
    authPlain.addProperty("user_display_name", "auth_nickname_secret");
    authPlain.addProperty("authorization_id", "201202504101000123456789012");
    authPlain.addProperty("state", "CLOSED");
    authPlain.addProperty("authorize_time", "2015-05-20T13:29:35.120+08:00");
    authPlain.add("close_info", closeInfo);

    String authCipher = encryptAesGcm(authPlain.toString(), aad, nonce, apiV3Key);
    String authBody = buildNotifyJson("MCHTRANSFER.AUTHORIZATION.CLOSED", authCipher, nonce, aad);
    SignatureHeader authHeader = signNotify(authBody, wechatPayPair.getPrivate(), publicKeyId);

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      WxPayConfig config = new WxPayConfig();
      config.setApiV3Key(apiV3Key);
      config.setPublicKeyId(publicKeyId);
      config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), publicKeyId));
      service.setConfig(config);

      TransferBillsNotifyResult billResult = service.getTransferService()
        .parseTransferBillsNotifyResult(billBody, billHeader);
      Assert.assertNotNull(billResult.getResult());
      Assert.assertEquals(billResult.getResult().getPaymentMethodType(), "CFT");
      Assert.assertEquals(billResult.getResult().getOpenid(), "transfer_openid_secret");
      Assert.assertFalse(billResult.toString().contains("transfer_openid_secret"));
      Assert.assertFalse(billResult.toString().contains(billCipher));

      Assert.assertThrows(WxPayException.class,
        () -> service.getTransferService().parseTransferBillsNotifyResult(billBody, badBillHeader));

      UserAuthorizationNotifyResult authResult = service.getTransferService()
        .parseUserAuthorizationNotifyResult(authBody, authHeader);
      Assert.assertNotNull(authResult.getResult());
      Assert.assertNotNull(authResult.getResult().getCloseInfo());
      Assert.assertEquals(authResult.getResult().getCloseInfo().getCloseTime(), "2025-05-20T14:00:00+08:00");
      Assert.assertEquals(authResult.getResult().getCloseInfo().getCloseReason(), "USER_CLOSE");
      Assert.assertEquals(authResult.getResult().getOpenid(), "auth_openid_secret");
      Assert.assertEquals(authResult.getResult().getUserDisplayName(), "auth_nickname_secret");
      Assert.assertFalse(authResult.toString().contains("auth_openid_secret"));
      Assert.assertFalse(authResult.toString().contains("auth_nickname_secret"));
      Assert.assertFalse(authResult.toString().contains(authCipher));

      byte[] rawCipher = Base64.getDecoder().decode(authCipher);
      rawCipher[0] ^= 0x01;
      String tamperedBody = buildNotifyJson("MCHTRANSFER.AUTHORIZATION.CLOSED",
        Base64.getEncoder().encodeToString(rawCipher), nonce, aad);
      SignatureHeader tamperedHeader = signNotify(tamperedBody, wechatPayPair.getPrivate(), publicKeyId);
      Assert.assertThrows(WxPayException.class,
        () -> service.getTransferService().parseUserAuthorizationNotifyResult(tamperedBody, tamperedHeader));
    }
  }

  private static String buildNotifyJson(String eventType, String ciphertext, String nonce, String associatedData) {
    JsonObject resource = new JsonObject();
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", ciphertext);
    resource.addProperty("nonce", nonce);
    resource.addProperty("associated_data", associatedData);
    resource.addProperty("original_type", "mch_payment");

    JsonObject notify = new JsonObject();
    notify.addProperty("id", "EV-TR-001");
    notify.addProperty("create_time", "2025-05-20T13:29:35+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", eventType);
    notify.addProperty("summary", "商家转账回调通知");
    notify.add("resource", resource);
    return notify.toString();
  }

  private static SignatureHeader signNotify(String body, PrivateKey privateKey, String publicKeyId) throws Exception {
    String timestamp = "1747718975";
    String signNonce = "nonce-tr-123";
    String msg = timestamp + "\n" + signNonce + "\n" + body + "\n";
    Signature sig = Signature.getInstance("SHA256withRSA");
    sig.initSign(privateKey);
    sig.update(msg.getBytes(StandardCharsets.UTF_8));
    return SignatureHeader.builder()
      .serial(publicKeyId)
      .timeStamp(timestamp)
      .nonce(signNonce)
      .signature(Base64.getEncoder().encodeToString(sig.sign()))
      .build();
  }

  private static String encryptAesGcm(String plaintext, String aad, String nonce, String apiV3Key) throws Exception {
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    SecretKeySpec key = new SecretKeySpec(apiV3Key.getBytes(StandardCharsets.UTF_8), "AES");
    GCMParameterSpec spec = new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8));
    cipher.init(Cipher.ENCRYPT_MODE, key, spec);
    if (aad != null) {
      cipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
    }
    return Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8)));
  }

  private static KeyPair generateRsaKeyPair() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    return generator.generateKeyPair();
  }

  /**
   * 通过动态代理拦截 WxPayService 请求，便于断言接口路径、请求体和响应解析.
   */
  private static class RequestCaptureHandler implements InvocationHandler {
    private String lastPostUrl;
    private String lastPostBody;
    private String lastPostWithSerialUrl;
    private String lastPostWithSerialBody;
    private String lastGetUrl;
    private Class<?> lastNotifyResultType;
    private Class<?> lastNotifyDataType;

    private WxPayService createWxPayService() {
      return (WxPayService) Proxy.newProxyInstance(
        WxPayService.class.getClassLoader(),
        new Class<?>[]{WxPayService.class},
        this
      );
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) {
      if ("getPayBaseUrl".equals(method.getName())) {
        return BASE_URL;
      }
      if ("getV3".equals(method.getName())) {
        this.lastGetUrl = (String) args[0];
        return "{\"out_authorization_no\":\"auth2020042013\",\"appid\":\"wxf636efh567hg4356\","
          + "\"openid\":\"o-MYE42l80oelYMDE34nYD456Xoy\",\"user_display_name\":\"wx_123456\","
          + "\"authorization_id\":\"201202504101000123456789012\",\"state\":\"TAKING_EFFECT\","
          + "\"authorize_time\":\"2015-05-20T13:29:35.120+08:00\",\"transfer_scene_id\":\"1000\","
          + "\"user_recv_perception\":\"现金奖励\",\"create_time\":\"2015-05-20T13:29:35.120+08:00\","
          + "\"package_info\":\"authorization-package\"}";
      }
      if ("postV3".equals(method.getName())) {
        this.lastPostUrl = (String) args[0];
        this.lastPostBody = (String) args[1];
        if (this.lastPostUrl.endsWith("/close")) {
          return "{\"out_authorization_no\":\"auth2020042013\",\"appid\":\"wxf636efh567hg4356\","
            + "\"openid\":\"o-MYE42l80oelYMDE34nYD456Xoy\",\"user_display_name\":\"wx_123456\","
            + "\"authorization_id\":\"201202504101000123456789012\",\"state\":\"CLOSED\","
            + "\"authorize_time\":\"2015-05-20T13:29:35.120+08:00\","
            + "\"close_info\":{\"close_time\":\"2015-05-20T13:29:35.120+08:00\","
            + "\"close_reason\":\"CLOSE_VIA_MCH_API\"}}";
        }
        return "{\"out_authorization_no\":\"auth2020042013\",\"state\":\"WAIT_USER_CONFIRM\","
          + "\"create_time\":\"2015-05-20T13:29:35.120+08:00\",\"package_info\":\"authorization-package\"}";
      }
      if ("postV3WithWechatpaySerial".equals(method.getName())) {
        this.lastPostWithSerialUrl = (String) args[0];
        this.lastPostWithSerialBody = (String) args[1];
        if (this.lastPostWithSerialUrl.endsWith("/pre-transfer-with-authorization")) {
          return "{\"out_bill_no\":\"plfk2020042013\",\"transfer_bill_no\":\"1330000071100999991182020050700019480001\","
            + "\"create_time\":\"2015-05-20T13:29:35.120+08:00\",\"state\":\"WAIT_USER_CONFIRM\","
            + "\"package_info\":\"pre-transfer-package\",\"user_display_name\":\"wx_123456\","
            + "\"out_authorization_no\":\"auth2020042013\"}";
        }
        if (this.lastPostWithSerialUrl.endsWith("/transfer-bills/transfer")) {
          return "{\"mch_id\":\"1900001109\",\"out_bill_no\":\"plfk2020042014\","
            + "\"transfer_bill_no\":\"1330000071100999991182020050700019480002\","
            + "\"appid\":\"wxf636efh567hg4356\",\"state\":\"SUCCESS\",\"transfer_amount\":400000,"
            + "\"transfer_remark\":\"新会员开通有礼\",\"openid\":\"o-MYE42l80oelYMDE34nYD456Xoy\","
            + "\"user_name\":\"张三\",\"create_time\":\"2015-05-20T13:29:35.120+08:00\","
            + "\"update_time\":\"2015-05-20T13:29:35.120+08:00\"}";
        }
        return "{\"out_bill_no\":\"plfk2020042013\",\"transfer_bill_no\":\"1330000071100999991182020050700019480001\","
          + "\"create_time\":\"2015-05-20T13:29:35.120+08:00\",\"state\":\"WAIT_USER_CONFIRM\","
          + "\"package_info\":\"transfer-package\"}";
      }
      if ("baseParseOrderNotifyV3Result".equals(method.getName())) {
        this.lastNotifyResultType = (Class<?>) args[2];
        this.lastNotifyDataType = (Class<?>) args[3];
        UserAuthorizationNotifyResult notifyResult = new UserAuthorizationNotifyResult();
        UserAuthorizationNotifyResult.DecryptNotifyResult decryptResult =
          new UserAuthorizationNotifyResult.DecryptNotifyResult();
        decryptResult.setOutAuthorizationNo("auth2020042013");
        decryptResult.setAppid("wxf636efh567hg4356");
        decryptResult.setOpenid("o-MYE42l80oelYMDE34nYD456Xoy");
        decryptResult.setUserDisplayName("wx_123456");
        decryptResult.setAuthorizationId("201202504101000123456789012");
        decryptResult.setState("TAKING_EFFECT");
        decryptResult.setAuthorizeTime("2015-05-20T13:29:35.120+08:00");
        notifyResult.setResult(decryptResult);
        return notifyResult;
      }
      if ("toString".equals(method.getName())) {
        return "MockWxPayService";
      }
      Class<?> returnType = method.getReturnType();
      if (boolean.class.equals(returnType)) {
        return false;
      }
      if (int.class.equals(returnType)) {
        return 0;
      }
      if (long.class.equals(returnType)) {
        return 0L;
      }
      if (double.class.equals(returnType)) {
        return 0D;
      }
      if (float.class.equals(returnType)) {
        return 0F;
      }
      if (short.class.equals(returnType)) {
        return (short) 0;
      }
      if (byte.class.equals(returnType)) {
        return (byte) 0;
      }
      if (char.class.equals(returnType)) {
        return (char) 0;
      }
      return null;
    }
  }
}
