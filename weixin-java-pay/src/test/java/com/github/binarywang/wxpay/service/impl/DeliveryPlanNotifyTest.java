package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.deliveryplan.DeliveryPlanNotifyResult;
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

public class DeliveryPlanNotifyTest {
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

  private String body(String event, String type, String data, boolean associated) throws Exception {
    String nonce = UUID.randomUUID().toString().substring(0, 12);
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES"),
      new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8)));
    if (associated) {
      cipher.updateAAD("test".getBytes(StandardCharsets.UTF_8));
    }
    String encrypted = Base64.getEncoder().encodeToString(cipher.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    return "{\"id\":\"notice\",\"event_type\":\"" + event + "\",\"resource_type\":\"encrypt-resource\","
      + "\"resource\":{\"algorithm\":\"AEAD_AES_256_GCM\",\"original_type\":\"" + type + "\","
      + (associated ? "\"associated_data\":\"test\"," : "")
      + "\"nonce\":\"" + nonce + "\",\"ciphertext\":\"" + encrypted + "\"}}";
  }

  private SignatureHeader sign(String body) throws Exception {
    String timestamp = Long.toString(System.currentTimeMillis() / 1000);
    Signature signature = Signature.getInstance("SHA256withRSA");
    signature.initSign(pair.getPrivate());
    signature.update((timestamp + "\nnonce\n" + body + "\n").getBytes(StandardCharsets.UTF_8));
    return new SignatureHeader(timestamp, "nonce", Base64.getEncoder().encodeToString(signature.sign()), "PUB_KEY_ID_TEST");
  }

  private static final String DATA = "{\"plan_id\":\"001\",\"plan_state\":\"CREATED\",\"audit_state\":\"PASSED\","
    + "\"change_reason\":\"审核通过\",\"modify_time\":\"2027-01-01T00:00:00.120+08:00\"}";

  @Test
  public void verifiesWithAndWithoutAssociatedData() throws Exception {
    for (boolean associated : new boolean[]{true, false}) {
      String data = body("DELIVERY_PLAN.CHANGE", "delivery_plan", DATA, associated);
      DeliveryPlanNotifyResult notice = client.getDeliveryPlanService().parseStatusNotification(data, sign(data));
      assertEquals(notice.getRawData().getId(), "notice");
      assertEquals(notice.getResult().getPlanId(), "001");
      assertEquals(notice.getResult().getAuditState(), "PASSED");
      assertEquals(notice.getResult().getChangeReason(), "审核通过");
      assertEquals(notice.getResult().getModifyTime(), "2027-01-01T00:00:00.120+08:00");
    }
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresSignature() throws Exception {
    client.getDeliveryPlanService().parseStatusNotification("{}", null);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsModifiedBody() throws Exception {
    String data = body("DELIVERY_PLAN.CHANGE", "delivery_plan", DATA, true);
    client.getDeliveryPlanService().parseStatusNotification(data + " ", sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsUnrelatedEvent() throws Exception {
    String data = body("TRANSACTION.SUCCESS", "delivery_plan", DATA, true);
    client.getDeliveryPlanService().parseStatusNotification(data, sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsUnrelatedResource() throws Exception {
    String data = body("DELIVERY_PLAN.CHANGE", "transaction", DATA, true);
    client.getDeliveryPlanService().parseStatusNotification(data, sign(data));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsMissingResource() throws Exception {
    client.getDeliveryPlanService().parseStatusNotification("{}", sign("{}"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsIncompletePlan() throws Exception {
    String data = body("DELIVERY_PLAN.CHANGE", "delivery_plan", "{}", true);
    client.getDeliveryPlanService().parseStatusNotification(data, sign(data));
  }
}
