package example;

import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;

public final class MessageAdapter {
  public static String verify(WxMpService mp, String timestamp, String nonce, String signature, String echo) {
    if (!mp.checkSignature(timestamp, nonce, signature)) {
      throw new IllegalArgumentException("消息签名无效");
    }
    return echo;
  }

  public static String reply(WxMpService mp, Inbox inbox, String timestamp, String nonce, String signature, String xml) {
    verify(mp, timestamp, nonce, signature, null);
    WxMpXmlMessage in = WxMpXmlMessage.fromXml(xml);
    if (!inbox.account.equals(in.getToUser())) {
      throw new IllegalArgumentException("消息目标账号不匹配");
    }
    if (!"text".equals(in.getMsgType())) {
      return "success";
    }
    return WxMpXmlOutMessage.TEXT().content(inbox.reply(in.getFromUser(), in.getContent()))
        .fromUser(in.getToUser()).toUser(in.getFromUser()).build().toXml();
  }
}
