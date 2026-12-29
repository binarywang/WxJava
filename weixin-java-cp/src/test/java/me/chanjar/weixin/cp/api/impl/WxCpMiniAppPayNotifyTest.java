package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.crypto.WxCryptUtil.EncryptContext;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayNotification;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import me.chanjar.weixin.cp.util.crypto.WxCpCryptUtil;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpMiniAppPayNotifyTest {
  private final byte[] key = new byte[32];
  private WxCpDefaultConfigImpl config;
  private WxCpMiniAppPayServiceImpl service;
  private static final String PAYMENT = "{\"appid\":\"app\",\"mchid\":\"001\",\"out_trade_no\":\"order1\","
      + "\"trade_state\":\"SUCCESS\",\"payer\":{\"openid\":\"buyer\"},"
      + "\"amount\":{\"total\":101,\"payer_total\":91},\"attach\":\"示例\"}";

  @BeforeMethod
  public void setUp() {
    new SecureRandom().nextBytes(key);
    config = new WxCpDefaultConfigImpl();
    config.setCorpId("corp");
    config.setToken("test-token");
    config.setAesKey(Base64.getEncoder().withoutPadding().encodeToString(key));
    WxCpService cp = mock(WxCpService.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    service = new WxCpMiniAppPayServiceImpl(cp);
  }

  private String resource(String message, String aad, boolean tamper) throws Exception {
    byte[] nonce = "test-nonce12".getBytes(UTF_8);
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, nonce));
    cipher.updateAAD(aad.getBytes(UTF_8));
    byte[] encrypted = cipher.doFinal(message.getBytes(UTF_8));
    if (tamper) {
      encrypted[0] ^= 1;
    }
    return Base64.getEncoder().encodeToString(encrypted);
  }

  private WxCpMiniAppPayNotification jsonEvent(String type, String event, String data, boolean tamper)
    throws Exception {
    JsonObject resource = new JsonObject();
    resource.addProperty("nonce", "test-nonce12");
    resource.addProperty("associated_data", "");
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", resource(data, "", tamper));
    JsonObject inner = new JsonObject();
    inner.addProperty("id", "event-id");
    inner.addProperty("notify_type", type);
    inner.addProperty("event_type", event);
    inner.addProperty("resource_type", "encrypt-resource");
    inner.add("resource", resource);
    EncryptContext context = new WxCpCryptUtil(config).encryptContext(inner.toString());
    JsonObject outer = new JsonObject();
    outer.addProperty("tousername", "corp");
    outer.addProperty("agentid", "3010115");
    outer.addProperty("encrypt", context.getEncrypt());
    return service.parseNotification(outer.toString(), context.getSignature(), context.getTimeStamp(), context.getNonce());
  }

  @Test
  public void paysWithJsonEnvelope() throws Exception {
    WxCpMiniAppPayNotification event = jsonEvent("NORMALPAY", "TRANSACTION.SUCCESS", PAYMENT, false);
    assertEquals(event.getId(), "event-id");
    assertEquals(event.getPayment().getAttach(), "示例");
    assertEquals(event.getPayment().getPayer().getOpenId(), "buyer");
    assertEquals(event.getPayment().getAmount().getPayerTotal().intValue(), 91);
  }

  @Test
  public void paysWithXmlEnvelopeAndAssociatedData() throws Exception {
    String inner = "<xml><notify_type>NORMALPAY</notify_type><event_type>TRANSACTION.SUCCESS</event_type>"
      + "<id>event-id</id><resource_type>encrypt-resource</resource_type>"
      + "<resource><algorithm>AEAD_AES_256_GCM</algorithm><nonce>test-nonce12</nonce>"
      + "<associated_data>transaction</associated_data><ciphertext><![CDATA["
      + resource(PAYMENT, "transaction", false) + "]]></ciphertext></resource></xml>";
    EncryptContext ctx = new WxCpCryptUtil(config).encryptContext(inner);
    String outer = "<xml><ToUserName>corp</ToUserName><AgentID>3010115</AgentID><Encrypt><![CDATA["
      + ctx.getEncrypt() + "]]></Encrypt></xml>";
    WxCpMiniAppPayNotification event = service.parseNotification(outer, ctx.getSignature(),
      ctx.getTimeStamp(), ctx.getNonce());
    assertEquals(event.getPayment().getMchId(), "001");
    assertEquals(event.getPayment().getAmount().getTotal().intValue(), 101);
    try {
      service.parseNotification(outer, "bad-signature", ctx.getTimeStamp(), ctx.getNonce());
      fail("Expected signature failure");
    } catch (WxRuntimeException ex) {
      assertFalse(ex.getMessage().contains(ctx.getEncrypt()));
    }
  }

  @Test(expectedExceptions = WxRuntimeException.class)
  public void rejectsModifiedResource() throws Exception {
    jsonEvent("NORMALPAY", "TRANSACTION.SUCCESS", PAYMENT, true);
  }

  @Test(expectedExceptions = WxRuntimeException.class)
  public void rejectsStaleRequest() {
    service.parseNotification("{}", "signature", "1", "nonce");
  }

  @DataProvider
  public Object[][] refundStates() {
    return new Object[][] {{"SUCCESS"}, {"ABNORMAL"}, {"CLOSED"}};
  }

  @Test(dataProvider = "refundStates")
  public void readsRefundOutcome(String status) throws Exception {
    String message = "{\"mchid\":\"001\",\"out_trade_no\":\"order1\",\"refund_id\":\"002\","
      + "\"out_refund_no\":\"refund@1\",\"refund_status\":\"STATUS\","
      + "\"amount\":{\"total\":101,\"refund\":51,\"payer_total\":91,\"payer_refund\":50}}";
    WxCpMiniAppPayNotification event = jsonEvent("REFUND", "REFUND." + status,
      message.replace("STATUS", status), false);
    assertNull(event.getPayment());
    assertEquals(event.getRefund().getRefundStatus(), status);
    assertEquals(event.getRefund().getMchId(), "001");
    assertEquals(event.getRefund().getOutRefundNo(), "refund@1");
    assertEquals(event.getRefund().getAmount().getPayerRefund().intValue(), 50);
  }

  @Test(expectedExceptions = WxRuntimeException.class)
  public void rejectsMismatchedRefundState() throws Exception {
    jsonEvent("REFUND", "REFUND.SUCCESS", "{\"refund_status\":\"CLOSED\"}", false);
  }

  @Test
  public void rejectsCombinePayNotification() throws Exception {
    String combineData = "{\"combine_out_trade_no\":\"combine-secret-order\"}";
    try {
      jsonEvent("COMBINEPAY", "TRANSACTION.SUCCESS", combineData, false);
      fail("Expected COMBINEPAY to be rejected");
    } catch (WxRuntimeException ex) {
      assertFalse(ex.getMessage().contains("combine-secret-order"));
    }
  }
}
