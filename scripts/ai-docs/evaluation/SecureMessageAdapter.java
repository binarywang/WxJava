package example;

import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;

public final class SecureMessageAdapter {
  public static String reply(WxMpService mp, SecureInbox inbox, String type, String timestamp,
                             String nonce, String msgSignature, String xml) {
    WxMpConfigStorage config = mp.getWxMpConfigStorage();
    if (!"aes".equals(type) || config == null || blank(config.getAesKey()) || blank(timestamp)
        || blank(nonce) || blank(msgSignature) || blank(xml)) {
      throw new IllegalArgumentException("缺少加密配置或回调参数");
    }
    WxMpXmlMessage in = WxMpXmlMessage.fromEncryptedXml(xml, config, timestamp, nonce, msgSignature);
    if (blank(in.getToUser()) || !in.getToUser().equals(inbox.account) || blank(in.getFromUser())) {
      throw new IllegalArgumentException("收发方无效");
    }
    String text;
    if ("text".equals(in.getMsgType())) {
      if (in.getMsgId() == null || in.getContent() == null) {
        throw new IllegalArgumentException("文本消息不完整");
      }
      text = inbox.replyOnce(in.getMsgId(), in.getFromUser(), in.getContent());
    } else if ("event".equals(in.getMsgType()) && "subscribe".equals(in.getEvent())) {
      if (in.getCreateTime() == null || in.getCreateTime() <= 0) {
        throw new IllegalArgumentException("缺少关注时间");
      }
      text = inbox.welcomeOnce(in.getFromUser(), in.getCreateTime());
    } else {
      return "success";
    }
    return WxMpXmlOutMessage.TEXT().content(text).fromUser(in.getToUser()).toUser(in.getFromUser())
        .build().toEncryptedXml(config);
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
