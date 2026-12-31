package me.chanjar.weixin.aispeech.util;

import java.nio.charset.StandardCharsets;
import me.chanjar.weixin.aispeech.bean.thirdapi.ThirdApiRequest;
import me.chanjar.weixin.aispeech.bean.thirdapi.ThirdApiResponse;
import org.testng.Assert;
import org.testng.annotations.Test;

public class WxAispeechSignUtilTest {

  @Test
  public void testCalcDialogSign() {
    String sign = WxAispeechSignUtil.calcDialogSign("token123", 1711520394L, "abcdefghijklmn", "{\"env\":\"online\"}");
    Assert.assertEquals(sign, "dfa822f53a8de6bd41e0ea1b8d23f3be");
  }

  @Test
  public void testCalcKnowledgeSignature() {
    String signature = WxAispeechSignUtil.calcKnowledgeSignature("secret-key", 1677652288L,
      "nonce-abc", "request-1", "{\"a\":1}");
    Assert.assertEquals(signature, "5a525e13c491e312bb72a08ea5c3d2b7902bfe29121cbf42c2613f656ea94532");
  }

  @Test
  public void testAesEncryptAndDecrypt() {
    String aesKey = java.util.Base64.getEncoder().withoutPadding().encodeToString(new byte[32]);
    String source = "{\"query\":\"你好\"}";

    String encrypted = WxAispeechSignUtil.encryptAesCbcToBase64(source, aesKey);
    String decrypted = WxAispeechSignUtil.decryptAesCbcFromBase64(encrypted, aesKey);

    Assert.assertEquals(decrypted, source);
  }

  @Test
  public void testThirdApiOfficialSampleVerifyAndCrypto() {
    // 来自官方 thirdapi.html 文档的真实示例参数与签名校验
    String token = "YV78Pyj1VvqdNGpMJ1pHic0bIBOWMv";
    Assert.assertTrue(WxAispeechSignUtil.verifyThirdApiSignature(
      token, 1704135845L, "限行", "查限行尾号", "北京限行尾号是多少",
      "96f439043e1f7d2bb38162e35406f173"));
    Assert.assertFalse(WxAispeechSignUtil.verifyThirdApiSignature(
      "wrong-token", 1704135845L, "限行", "查限行尾号", "北京限行尾号是多少",
      "96f439043e1f7d2bb38162e35406f173"));

    // 完整加解密请求、验签与脱敏测试（32字节合法AES密钥）
    String aesKey = java.util.Base64.getEncoder().withoutPadding()
      .encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));
    String plainReqJson = "{\"RequestId\":\"123123\",\"SessionId\":\"sess_1\",\"Query\":\"北京限行尾号是多少\","
      + "\"SkillName\":\"限行\",\"IntentName\":\"查限行尾号\","
      + "\"Slots\":[{\"SlotName\":\"from_loc\",\"SlotValue\":\"北京\",\"NormalizeValue\":\"{\\\"city\\\":\\\"北京市\\\"}\"}],"
      + "\"Timestamp\":1704135845,\"Signature\":\"96f439043e1f7d2bb38162e35406f173\","
      + "\"ThirdApiId\":1234,\"ThirdApiName\":\"车辆限行\",\"UserId\":\"97f7e892\"}";
    String encryptedBody = WxAispeechSignUtil.encryptAesCbcToBase64(plainReqJson, aesKey);

    ThirdApiRequest req = ThirdApiRequest.fromEncryptedBody(encryptedBody, aesKey);
    Assert.assertEquals(req.getSkillName(), "限行");
    Assert.assertEquals(req.getIntentName(), "查限行尾号");
    Assert.assertEquals(req.getQuery(), "北京限行尾号是多少");
    Assert.assertEquals(req.getTimestamp(), Long.valueOf(1704135845L));
    Assert.assertEquals(req.getSlots().get(0).getSlotName(), "from_loc");
    Assert.assertTrue(req.verifySignature(token));

    // 脱敏检验
    String reqStr = req.toString();
    Assert.assertFalse(reqStr.contains("北京限行尾号是多少"));
    Assert.assertFalse(reqStr.contains("97f7e892"));
    Assert.assertFalse(reqStr.contains("96f439043e1f7d2bb38162e35406f173"));

    ThirdApiResponse resp = ThirdApiResponse.text("今日限行尾号 4 和 9");
    String respEnc = resp.toEncryptedBody(aesKey + "=");
    String respPlain = WxAispeechSignUtil.decryptAesCbcFromBase64(respEnc, aesKey);
    Assert.assertTrue(respPlain.contains("今日限行尾号 4 和 9"));
    Assert.assertFalse(resp.toString().contains("今日限行尾号 4 和 9"));
  }
}
