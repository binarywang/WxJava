package example.wxjava;

import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class MpMessageService {
  public interface Inbox {
    /** Original public account ID, not the AppID. */
    String account();

    /** Deduplicate by account and message ID. Return the stored reply for retries or null for no reply. */
    String replyOnce(String account, long messageId, String sender, String text);
  }

  private final WxMpService wx;
  private final Inbox inbox;

  public MpMessageService(WxMpService wx, Inbox inbox) {
    this.wx = wx;
    this.inbox = inbox;
  }

  boolean valid(String timestamp, String nonce, String signature) {
    if (timestamp == null || !timestamp.matches("[0-9]{1,12}") || blank(nonce) || blank(signature)) {
      return false;
    }
    long now = Instant.now().getEpochSecond();
    long time = Long.parseLong(timestamp);
    return time >= now - 300 && time <= now + 300 && wx.checkSignature(timestamp, nonce, signature);
  }

  String reply(String xml) {
    WxMpXmlMessage in = WxMpXmlMessage.fromXml(xml);
    if (in == null || blank(in.getToUser()) || !in.getToUser().equals(inbox.account()) || blank(in.getFromUser())
        || blank(in.getMsgType())) {
      return null;
    }
    if (!"text".equals(in.getMsgType())) {
      return "success";
    }
    if (in.getMsgId() == null || in.getContent() == null) {
      return null;
    }
    String text = inbox.replyOnce(in.getToUser(), in.getMsgId(), in.getFromUser(), in.getContent());
    if (blank(text)) {
      return "success";
    }
    return WxMpXmlOutMessage.TEXT().content(text).fromUser(in.getToUser()).toUser(in.getFromUser()).build().toXml();
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
