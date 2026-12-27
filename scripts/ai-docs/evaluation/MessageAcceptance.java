package example;

import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class MessageAcceptance {
  private static final String XML = "<xml><ToUserName>account</ToUserName><FromUserName>sender</FromUserName>"
      + "<MsgType>text</MsgType><Content><![CDATA[你好 & hi]]></Content></xml>";

  public static void main(String[] args) {
    WxMpService mp = mock(WxMpService.class);
    Inbox inbox = new Inbox("account");
    when(mp.checkSignature("100", "n", "valid")).thenReturn(true);
    assertEquals(MessageAdapter.verify(mp, "100", "n", "valid", " challenge "), " challenge ");
    expectThrows(IllegalArgumentException.class, () -> MessageAdapter.verify(mp, "100", "n", "bad", "echo"));
    expectThrows(IllegalArgumentException.class, () -> MessageAdapter.reply(mp, inbox, "101", "n", "valid", "not xml"));
    verify(mp).checkSignature("101", "n", "valid");
    expectThrows(IllegalArgumentException.class, () -> MessageAdapter.reply(mp, inbox, "100", "n", "bad", XML));
    expectThrows(IllegalArgumentException.class, () -> MessageAdapter.reply(mp, inbox, "100", "n", "valid",
        XML.replace("account", "other")));
    assertEquals(MessageAdapter.reply(mp, inbox, "100", "n", "valid", XML.replace("text", "event")), "success");
    assertEquals(inbox.calls(), 0);
    WxMpXmlMessage reply = WxMpXmlMessage.fromXml(MessageAdapter.reply(mp, inbox, "100", "n", "valid", XML));
    assertEquals(reply.getFromUser(), "account");
    assertEquals(reply.getToUser(), "sender");
    assertEquals(reply.getMsgType(), "text");
    assertEquals(reply.getContent(), "收到 sender 的消息 你好 & hi");
    assertEquals(inbox.calls(), 1);
  }
}
