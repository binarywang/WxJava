package me.chanjar.weixin.cp.util.crypto;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class WxCpIntelligentRobotCryptUtilTest {
  private static final String TOKEN = "test-token";
  private static final String AES_KEY = "abcdefghijklmnopqrstuvwxyz0123456789ABCDEFA";
  private static final String AI_BOT_ID = "aibot-123";
  private static final String TIMESTAMP = "1710000000";
  private static final String NONCE = "test-nonce";

  @Test
  public void encryptShouldProduceDecryptableJsonEnvelope() {
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(TOKEN, AES_KEY, AI_BOT_ID);
    String plainJson = "{\"msgtype\":\"text\",\"text\":{\"content\":\"hello\"}}";

    JsonObject encrypted = GsonParser.parse(cryptUtil.encrypt(plainJson, TIMESTAMP, NONCE));

    assertEquals(encrypted.get("timestamp").getAsString(), TIMESTAMP);
    assertEquals(encrypted.get("nonce").getAsString(), NONCE);
    assertEquals(cryptUtil.decrypt(encrypted.get("msg_signature").getAsString(), TIMESTAMP, NONCE,
      encrypted.get("encrypt").getAsString()), plainJson);
  }

  @Test
  public void encryptPassiveReplyShouldFollowOfficialProtocolWithEmptyReceiveId() {
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(TOKEN, AES_KEY);
    String plainJson = "{\"msgtype\":\"stream\",\"stream\":{\"id\":\"s1\",\"finish\":true,\"content\":\"hi\"}}";

    JsonObject encrypted = GsonParser.parse(cryptUtil.encryptPassiveReply(plainJson, TIMESTAMP, NONCE));

    assertTrue(encrypted.has("msgsignature"));
    assertFalse(encrypted.has("msg_signature"));
    assertTrue(encrypted.get("timestamp").getAsJsonPrimitive().isNumber());
    assertEquals(encrypted.get("timestamp").getAsLong(), 1710000000L);
    assertEquals(encrypted.get("nonce").getAsString(), NONCE);

    String envelope = "{\"encrypt\":\"" + encrypted.get("encrypt").getAsString() + "\"}";
    assertEquals(cryptUtil.decryptJson(encrypted.get("msgsignature").getAsString(), TIMESTAMP, NONCE, envelope),
      plainJson);
  }

  @Test
  public void verifyUrlShouldDecryptEchoStrWithEmptyReceiveId() {
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(TOKEN, AES_KEY);
    String echoPlain = "echo_plain_12345";
    JsonObject encrypted = GsonParser.parse(cryptUtil.encryptPassiveReply(echoPlain, TIMESTAMP, NONCE));

    String actual = cryptUtil.verifyUrl(
      encrypted.get("msgsignature").getAsString(), TIMESTAMP, NONCE, encrypted.get("encrypt").getAsString());
    assertEquals(actual, echoPlain);
  }

  @Test(expectedExceptions = WxRuntimeException.class)
  public void decryptJsonShouldRejectMissingEncryptField() {
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(TOKEN, AES_KEY);
    cryptUtil.decryptJson("sig", TIMESTAMP, NONCE, "{\"other\":\"x\"}");
  }

  @Test(expectedExceptions = WxRuntimeException.class)
  public void decryptShouldRejectMessageForAnotherRobot() {
    String plainJson = "{\"msgtype\":\"text\"}";
    WxCpIntelligentRobotCryptUtil source = new WxCpIntelligentRobotCryptUtil(TOKEN, AES_KEY, AI_BOT_ID);
    JsonObject encrypted = GsonParser.parse(source.encrypt(plainJson, TIMESTAMP, NONCE));
    WxCpIntelligentRobotCryptUtil otherRobot = new WxCpIntelligentRobotCryptUtil(TOKEN, AES_KEY, "aibot-456");

    otherRobot.decrypt(encrypted.get("msg_signature").getAsString(), TIMESTAMP, NONCE,
      encrypted.get("encrypt").getAsString());
  }

  @Test(expectedExceptions = WxRuntimeException.class)
  public void decryptJsonShouldRejectMalformedJson() {
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(TOKEN, AES_KEY);
    cryptUtil.decryptJson("sig", TIMESTAMP, NONCE, "{not-valid-json");
  }

  @Test(expectedExceptions = WxRuntimeException.class)
  public void decryptShouldRejectWrongSignature() {
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(TOKEN, AES_KEY);
    JsonObject encrypted = GsonParser.parse(cryptUtil.encryptPassiveReply("{\"msgtype\":\"text\"}", TIMESTAMP, NONCE));
    cryptUtil.decrypt("wrong-signature", TIMESTAMP, NONCE, encrypted.get("encrypt").getAsString());
  }
}
