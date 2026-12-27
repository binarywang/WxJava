package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalPapayContractNotifyResult;
import com.github.binarywang.wxpay.bean.global.GlobalPapayTransactionNotifyResult;
import com.github.binarywang.wxpay.bean.global.GlobalRefundNotifyResult;
import com.github.binarywang.wxpay.bean.global.GlobalTransactionNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.Base64;
import java.util.UUID;

import static org.testng.Assert.*;

public class GlobalPayNotifyTest {
  private final WxPayServiceImpl client = new WxPayServiceImpl();
  private KeyPair pair;
  private String key;

  @BeforeClass
  public void init() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    pair = generator.generateKeyPair();
    key = UUID.randomUUID().toString().replace("-", "");
    WxPayConfig config = new WxPayConfig();
    config.setApiV3Key(key);
    config.setVerifier(new PublicCertificateVerifier(pair.getPublic(), "PUB_KEY_ID_TEST"));
    client.setConfig(config);
  }

  private String body(String event, String data) throws Exception {
    String nonce = UUID.randomUUID().toString().substring(0, 12);
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES"),
      new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8)));
    cipher.updateAAD("test".getBytes(StandardCharsets.UTF_8));
    String encrypted = Base64.getEncoder().encodeToString(cipher.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    return "{\"id\":\"notice\",\"event_type\":\"" + event + "\",\"resource_type\":\"encrypt-resource\","
      + "\"resource\":{\"algorithm\":\"AEAD_AES_256_GCM\",\"associated_data\":\"test\","
      + "\"nonce\":\"" + nonce + "\",\"ciphertext\":\"" + encrypted + "\"}}";
  }

  private SignatureHeader sign(String body) throws Exception {
    String timestamp = Long.toString(System.currentTimeMillis() / 1000);
    Signature signature = Signature.getInstance("SHA256withRSA");
    signature.initSign(pair.getPrivate());
    signature.update((timestamp + "\nnonce\n" + body + "\n").getBytes(StandardCharsets.UTF_8));
    return new SignatureHeader(timestamp, "nonce", Base64.getEncoder().encodeToString(signature.sign()), "PUB_KEY_ID_TEST");
  }

  @Test
  public void readsSignAndTerminateNotifications() throws Exception {
    for (String type : new String[]{"PAPAY.SIGN", "PAPAY.TERMINATE"}) {
      String data = body(type, "{\"contract_id\":\"01\",\"plan_id\":17,\"out_contract_code\":\"c1\","
        + "\"openid\":\"user\",\"contract_expire_time\":\"2027-01-01T00:00:00+08:00\","
        + "\"operate_time\":\"2026-01-01T00:00:00+08:00\",\"contract_termination_mode\":\"USER\"}");
      GlobalPapayContractNotifyResult event = client.getGlobalPapayService().parseContractNotify(data, sign(data));
      assertEquals(event.getRawData().getEventType(), type);
      assertEquals(event.getRawData().getId(), "notice");
      assertEquals(event.getResult().getPlanId().intValue(), 17);
      assertEquals(event.getResult().getContractId(), "01");
      assertEquals(event.getResult().getContractTerminationMode(), "USER");
      assertEquals(event.getResult().getContractExpireTime(), "2027-01-01T00:00:00+08:00");
    }
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresSignedNotification() throws Exception {
    client.getGlobalPapayService().parseContractNotify(body("PAPAY.SIGN", "{}"), null);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsChangedBody() throws Exception {
    String data = body("PAPAY.SIGN", "{\"contract_id\":\"c\"}");
    client.getGlobalPapayService().parseContractNotify(data + " ", sign(data));
  }

  @Test
  public void readsPaymentWithContractAndPartnerPayer() throws Exception {
    String data = body("TRANSACTION.SUCCESS", "{\"contract_id\":\"01\",\"trade_state\":\"SUCCESS\","
      + "\"sub_mchid\":\"sub\",\"transaction_id\":\"tx\",\"payer\":{\"sp_openid\":\"user\"},"
      + "\"amount\":{\"currency\":\"HKD\",\"total\":45},\"promotion_detail\":[{\"wechatpay_contribute_amount\":7}]}");
    GlobalPapayTransactionNotifyResult event = client.getGlobalPapayService().parseTransactionNotify(data, sign(data));
    assertEquals(event.getResult().getSubMchId(), "sub");
    assertEquals(event.getResult().getContractId(), "01");
    assertEquals(event.getResult().getPayer().getSpOpenId(), "user");
    assertEquals(event.getResult().getAmount().getTotal().longValue(), 45L);
    assertEquals(event.getResult().getPromotionDetail().get(0).getWxpayContributeAmount().longValue(), 7L);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsOrdinaryPaymentsWithoutContract() throws Exception {
    String data = body("TRANSACTION.SUCCESS", "{\"transaction_id\":\"tx\"}");
    client.getGlobalPapayService().parseTransactionNotify(data, sign(data));
  }

  @Test
  public void readsBothRefundEvents() throws Exception {
    for (String status : new String[]{"SUCCESS", "CLOSED"}) {
      String data = body("REFUND." + status, "{\"refund_id\":\"r1\",\"out_refund_no\":\"local\","
        + "\"refund_status\":\"" + status + "\",\"amount\":{\"total\":30,\"refund\":20,\"payer_refund\":16,"
        + "\"settlement_currency\":\"HKD\",\"exchange_rate\":{\"rate\":125000000}}}");
      GlobalRefundNotifyResult event = client.getGlobalRefundService().parseRefundNotify(data, sign(data));
      assertEquals(event.getResult().getRefundId(), "r1");
      assertEquals(event.getResult().getRefundStatus(), status);
      assertEquals(event.getResult().getAmount().getSettlementCurrency(), "HKD");
      assertEquals(event.getResult().getAmount().getExchangeRate().getRate().longValue(), 125000000L);
    }
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsSignedEventOfWrongType() throws Exception {
    String data = body("PAPAY.SIGN", "{\"contract_id\":\"c\"}");
    client.getGlobalRefundService().parseRefundNotify(data, sign(data));
  }

  @Test
  public void ordinaryNotificationUsesIdInsteadOfPapayTransactionId() throws Exception {
    String data = body("TRANSACTION.SUCCESS", "{\"id\":\"global-1\",\"mchid\":\"merchant\",\"appid\":\"app\","
      + "\"out_trade_no\":\"order\",\"trade_state\":\"SUCCESS\",\"amount\":{\"total\":180,\"currency\":\"HKD\"}}");
    GlobalTransactionNotifyResult notice = client.getGlobalTransactionService().parseTransactionNotify(data, sign(data));
    assertEquals(notice.getResult().getId(), "global-1");
    assertEquals(notice.getResult().getOutTradeNo(), "order");
    assertEquals(notice.getResult().getAmount().getTotal().longValue(), 180L);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsPapayNotificationsInOrdinaryHandler() throws Exception {
    String data = body("TRANSACTION.SUCCESS", "{\"transaction_id\":\"tx\",\"contract_id\":\"c\"}");
    client.getGlobalTransactionService().parseTransactionNotify(data, sign(data));
  }
}
