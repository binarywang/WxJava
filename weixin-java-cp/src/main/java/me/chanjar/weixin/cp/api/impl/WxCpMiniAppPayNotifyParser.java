package me.chanjar.weixin.cp.api.impl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.XmlUtils;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayNotification;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import me.chanjar.weixin.cp.util.crypto.WxCpCryptUtil;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.Base64;

import static java.nio.charset.StandardCharsets.UTF_8;

/** 对外收款指令回调，先验证企业微信消息，再认证并解密业务资源。 */
final class WxCpMiniAppPayNotifyParser {
  private static final Gson GSON = WxCpGsonBuilder.create();

  private WxCpMiniAppPayNotifyParser() {
  }

  static WxCpMiniAppPayNotification parse(WxCpConfigStorage config, String body,
                                          String signature, String timestamp, String nonce) {
    try {
      long seconds = Long.parseLong(timestamp);
      long now = Instant.now().getEpochSecond();
      if (seconds < now - 300 || seconds > now + 300 || StringUtils.isBlank(nonce)
        || StringUtils.isBlank(signature) || StringUtils.isBlank(config.getToken())
        || StringUtils.isBlank(config.getCorpId())) {
        throw new IllegalArgumentException("回调参数无效");
      }
      JsonObject outer = read(body);
      boolean xml = body.trim().startsWith("<");
      String recipient = outer.get(xml ? "ToUserName" : "tousername").getAsString();
      if (!config.getCorpId().equals(recipient)) {
        throw new IllegalArgumentException("回调企业不匹配");
      }
      String encrypted = outer.get(xml ? "Encrypt" : "encrypt").getAsString();
      String plain = new WxCpCryptUtil(config).decryptContent(signature, timestamp, nonce, encrypted);
      JsonObject event = read(plain);
      if (StringUtils.isBlank(event.get("id").getAsString())
        || !"encrypt-resource".equals(event.get("resource_type").getAsString())) {
        throw new IllegalArgumentException("通知结构无效");
      }
      JsonObject detail = decrypt(config.getAesKey(), event.getAsJsonObject("resource"));
      event.remove("payment");
      event.remove("refund");
      String type = event.get("notify_type").getAsString();
      String eventType = event.get("event_type").getAsString();
      if ("NORMALPAY".equals(type) && "TRANSACTION.SUCCESS".equals(eventType)
        && "SUCCESS".equals(detail.get("trade_state").getAsString())) {
        event.add("payment", detail);
      } else if ("REFUND".equals(type) && ("REFUND.SUCCESS".equals(eventType)
        || "REFUND.ABNORMAL".equals(eventType) || "REFUND.CLOSED".equals(eventType))
        && eventType.equals("REFUND." + detail.get("refund_status").getAsString())) {
        event.add("refund", detail);
      } else {
        throw new IllegalArgumentException("不支持的通知或状态不匹配");
      }
      return GSON.fromJson(event, WxCpMiniAppPayNotification.class);
    } catch (GeneralSecurityException | RuntimeException ex) {
      // 密文、解密结果和底层异常可能含商户、付款人或密钥信息。
      throw new WxRuntimeException("小程序收款通知校验或解密失败");
    }
  }

  private static JsonObject read(String text) {
    if (text.trim().startsWith("<")) {
      return GSON.toJsonTree(XmlUtils.xml2Map(text)).getAsJsonObject();
    }
    return GSON.fromJson(text, JsonObject.class);
  }

  private static JsonObject decrypt(String aesKey, JsonObject resource) throws GeneralSecurityException {
    if (!"AEAD_AES_256_GCM".equals(resource.get("algorithm").getAsString())) {
      throw new IllegalArgumentException("不支持的资源加密算法");
    }
    byte[] key = Base64.getDecoder().decode(aesKey.replace(" ", ""));
    byte[] iv = resource.get("nonce").getAsString().getBytes(UTF_8);
    if (key.length != 32 || iv.length != 12) {
      throw new IllegalArgumentException("无效的资源加密参数");
    }
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
    if (resource.has("associated_data")) {
      cipher.updateAAD(resource.get("associated_data").getAsString().getBytes(UTF_8));
    }
    byte[] ciphertext = Base64.getDecoder().decode(resource.get("ciphertext").getAsString());
    return GSON.fromJson(new String(cipher.doFinal(ciphertext), UTF_8), JsonObject.class);
  }
}
