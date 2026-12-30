package me.chanjar.weixin.cp.util.crypto;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.crypto.SHA1;
import me.chanjar.weixin.common.util.crypto.WxCryptUtil;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.UUID;

/**
 * 企业微信智能机器人 API 模式消息加解密工具.
 *
 * <p>机器人 API 模式使用机器人后台配置的 Token、EncodingAESKey，
 * 企业内部智能机器人场景中 ReceiveId 默认为空字符串 {@code ""}，与企业应用 access_token 无关。</p>
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101033">回调和回复的加解密方案</a></p>
 */
public class WxCpIntelligentRobotCryptUtil extends WxCryptUtil {

  /**
   * 构造企业内部智能机器人加解密工具（ReceiveId 默认为空字符串 {@code ""}）.
   *
   * @param token          机器人后台配置的 Token
   * @param encodingAesKey 机器人后台配置的 EncodingAESKey
   */
  public WxCpIntelligentRobotCryptUtil(String token, String encodingAesKey) {
    this(token, encodingAesKey, "");
  }

  /**
   * 构造智能机器人加解密工具.
   *
   * @param token          机器人后台配置的 Token
   * @param encodingAesKey 机器人后台配置的 EncodingAESKey
   * @param aiBotId        ReceiveId（企业内部智能机器人场景传空字符串 {@code ""} 或 {@code null}）
   */
  public WxCpIntelligentRobotCryptUtil(String token, String encodingAesKey, String aiBotId) {
    super(token, encodingAesKey, aiBotId == null ? "" : aiBotId);
  }

  /**
   * 解密机器人 API 模式的回调密文或 {@code {"encrypt": "..."}} JSON 信封.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101033">回调和回复的加解密方案</a></p>
   *
   * @param msgSignature         URL 查询参数 msg_signature
   * @param timestamp            URL 查询参数 timestamp
   * @param nonce                URL 查询参数 nonce
   * @param encryptedBodyOrCipher 回调请求体 JSON（{@code {"encrypt": "..."}}）或密文字符串
   * @return 解密后的明文 JSON 字符串
   */
  public String decryptJson(String msgSignature, String timestamp, String nonce, String encryptedBodyOrCipher) {
    if (StringUtils.isBlank(encryptedBodyOrCipher)) {
      throw new WxRuntimeException("加密消息内容不能为空");
    }
    String trimmed = encryptedBodyOrCipher.trim();
    String cipherText = trimmed;
    if (trimmed.startsWith("{")) {
      final JsonObject jsonObject;
      try {
        jsonObject = GsonParser.parse(trimmed);
      } catch (RuntimeException e) {
        throw new WxRuntimeException("回调加密 JSON 格式非法");
      }
      JsonElement encryptElement = jsonObject.get("encrypt");
      if (encryptElement == null || !encryptElement.isJsonPrimitive() || StringUtils.isBlank(encryptElement.getAsString())) {
        throw new WxRuntimeException("回调加密 JSON 缺少 encrypt 字段");
      }
      cipherText = encryptElement.getAsString();
    }
    return decrypt(msgSignature, timestamp, nonce, cipherText);
  }

  /**
   * 解密机器人 API 模式的回调密文.
   *
   * @param msgSignature     URL 查询参数 msg_signature
   * @param timestamp        URL 查询参数 timestamp
   * @param nonce            URL 查询参数 nonce
   * @param encryptedContent 密文字符串（encrypt 或 echostr 字段值）
   * @return 解密后的明文内容
   */
  public String decrypt(String msgSignature, String timestamp, String nonce, String encryptedContent) {
    if (StringUtils.isAnyBlank(msgSignature, timestamp, nonce, encryptedContent)) {
      throw new WxRuntimeException("加解密校验参数不能为空");
    }
    String signature = SHA1.gen(this.token, timestamp, nonce, encryptedContent);
    if (!MessageDigest.isEqual(
      signature.getBytes(StandardCharsets.UTF_8),
      msgSignature.getBytes(StandardCharsets.UTF_8))) {
      throw new WxRuntimeException("加密消息签名校验失败");
    }

    try {
      Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
      cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(this.aesKey, "AES"),
        new IvParameterSpec(Arrays.copyOfRange(this.aesKey, 0, 16)));
      byte[] bytes = me.chanjar.weixin.common.util.crypto.PKCS7Encoder.decode(
        cipher.doFinal(Base64.decodeBase64(encryptedContent)));
      if (bytes.length < 20) {
        throw new WxRuntimeException("解密后数据长度异常，可能为错误的密文或EncodingAESKey");
      }

      int plainTextLength = 0;
      for (int index = 16; index < 20; index++) {
        plainTextLength = (plainTextLength << 8) | (bytes[index] & 0xff);
      }
      int plainTextEnd = 20 + plainTextLength;
      if (plainTextLength < 0 || plainTextEnd > bytes.length) {
        throw new WxRuntimeException("解密后数据格式非法：消息长度不正确，可能为错误的密文或EncodingAESKey");
      }

      String receiverId = new String(Arrays.copyOfRange(bytes, plainTextEnd, bytes.length), StandardCharsets.UTF_8);
      if (!this.appidOrCorpid.equals(receiverId)) {
        throw new WxRuntimeException("智能机器人ID不正确，请核实！");
      }
      return new String(Arrays.copyOfRange(bytes, 20, plainTextEnd), StandardCharsets.UTF_8);
    } catch (WxRuntimeException e) {
      throw e;
    } catch (Exception e) {
      throw new WxRuntimeException(e);
    }
  }

  /**
   * 加密机器人 API 模式的 JSON 回复消息（历史兼容格式，包含 {@code msg_signature} 字段）.
   * <p>新接入被动回复请优先使用 {@link #encryptPassiveReply(String, String, String)}。</p>
   *
   * @param plainJson 回复明文 JSON
   * @param timestamp 时间戳
   * @param nonce     随机串
   * @return 加密 JSON 字符串
   */
  public String encrypt(String plainJson, String timestamp, String nonce) {
    String encryptedContent = encrypt(UUID.randomUUID().toString().replace("-", "").substring(0, 16), plainJson);
    JsonObject result = new JsonObject();
    result.addProperty("encrypt", encryptedContent);
    result.addProperty("msg_signature", SHA1.gen(this.token, timestamp, nonce, encryptedContent));
    result.addProperty("timestamp", timestamp);
    result.addProperty("nonce", nonce);
    return WxCpGsonBuilder.create().toJson(result);
  }

  /**
   * 按企业微信智能机器人官方文档格式加密被动回复 JSON（包含 {@code msgsignature} 与秒级 {@code timestamp}）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101033">加密与被动回复</a></p>
   *
   * @param plainJson 被动回复明文 JSON
   * @param timestamp 秒级时间戳（与回调请求或当前秒级时间一致）
   * @param nonce     随机串（需使用回调 URL 中的 nonce）
   * @return 符合官方规范的被动回复密文 JSON 字符串
   */
  public String encryptPassiveReply(String plainJson, String timestamp, String nonce) {
    if (StringUtils.isAnyBlank(plainJson, timestamp, nonce)) {
      throw new WxRuntimeException("被动回复加密参数不能为空");
    }
    String encryptedContent = encrypt(UUID.randomUUID().toString().replace("-", "").substring(0, 16), plainJson);
    JsonObject result = new JsonObject();
    result.addProperty("encrypt", encryptedContent);
    result.addProperty("msgsignature", SHA1.gen(this.token, timestamp, nonce, encryptedContent));
    try {
      result.addProperty("timestamp", Long.parseLong(timestamp));
    } catch (NumberFormatException e) {
      result.addProperty("timestamp", timestamp);
    }
    result.addProperty("nonce", nonce);
    return WxCpGsonBuilder.create().toJson(result);
  }

  /**
   * 解密 GET URL 有效性验证请求中的 echostr（调用前需确保查询参数已完成 URLDecode）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101033">验证URL有效性</a></p>
   *
   * @param msgSignature URL 查询参数 msg_signature
   * @param timestamp    URL 查询参数 timestamp
   * @param nonce        URL 查询参数 nonce
   * @param echoStr      URL 查询参数 echostr（已 URLDecode）
   * @return 解密后的明文响应内容（应原样返回且不加引号与换行）
   */
  public String verifyUrl(String msgSignature, String timestamp, String nonce, String echoStr) {
    return decrypt(msgSignature, timestamp, nonce, echoStr);
  }
}
