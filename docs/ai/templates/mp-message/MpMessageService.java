package example.wxjava;

import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.regex.Pattern;

@Service
public class MpMessageService {
  private static final Pattern ENCODING_AES_KEY = Pattern.compile("[A-Za-z0-9+/]{43}=?");

  public interface Inbox {
    /** Original public account ID, not the AppID. */
    String account();

    /** Override for secure deployments so missing configuration cannot enable plaintext. */
    default boolean requireEncryption() {
      return false;
    }

    /** Deduplicate by account and message ID. Return the stored reply for retries or null for no reply. */
    String replyOnce(String account, long messageId, String sender, String text);

    /** Deduplicate subscribe events by account, sender and CreateTime. Return null to skip the welcome. */
    default String welcomeOnce(String account, String sender, long createTime) {
      return null;
    }
  }

  private final WxMpService wx;
  private final Inbox inbox;

  public MpMessageService(WxMpService wx, Inbox inbox) {
    this.wx = wx;
    this.inbox = inbox;
  }

  WxMpConfigStorage encryptionConfig() {
    WxMpConfigStorage config = wx.getWxMpConfigStorage();
    String key = config == null ? null : config.getAesKey();
    if (!blank(key)) {
      // WxMpCryptUtil strips ASCII spaces and accepts standard Base64 with or without padding.
      if (!ENCODING_AES_KEY.matcher(key.replace(" ", "")).matches()) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
      }
      return config;
    }
    if (inbox.requireEncryption()) {
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
    }
    return null;
  }

  boolean valid(String timestamp, String nonce, String signature) {
    return timely(timestamp, nonce, signature) && wx.checkSignature(timestamp, nonce, signature);
  }

  boolean timely(String timestamp, String nonce, String signature) {
    if (timestamp == null || !timestamp.matches("[0-9]{1,12}") || blank(nonce) || blank(signature)) {
      return false;
    }
    long now = Instant.now().getEpochSecond();
    long time = Long.parseLong(timestamp);
    return time >= now - 300 && time <= now + 300;
  }

  String reply(WxMpXmlMessage in, WxMpConfigStorage encryption) {
    if (in == null || blank(in.getToUser()) || !in.getToUser().equals(inbox.account()) || blank(in.getFromUser())
        || blank(in.getMsgType())) {
      return null;
    }
    String text;
    if ("event".equals(in.getMsgType()) && "subscribe".equals(in.getEvent())) {
      if (in.getCreateTime() == null || in.getCreateTime() <= 0) {
        return null;
      }
      text = inbox.welcomeOnce(in.getToUser(), in.getFromUser(), in.getCreateTime());
    } else if ("text".equals(in.getMsgType())) {
      if (in.getMsgId() == null || in.getContent() == null) {
        return null;
      }
      text = inbox.replyOnce(in.getToUser(), in.getMsgId(), in.getFromUser(), in.getContent());
    } else {
      return "success";
    }
    if (blank(text)) {
      return "success";
    }
    WxMpXmlOutMessage out = WxMpXmlOutMessage.TEXT().content(text)
        .fromUser(in.getToUser()).toUser(in.getFromUser()).build();
    return encryption == null ? out.toXml() : out.toEncryptedXml(encryption);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
