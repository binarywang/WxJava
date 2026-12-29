package example;

import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.XmlUtils;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import me.chanjar.weixin.mp.util.crypto.WxMpCryptUtil;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class SecureMessageAcceptance {
  private static final String PREFIX = "<xml><ToUserName>account</ToUserName><FromUserName>sender</FromUserName>";
  private static final String TEXT = PREFIX + "<MsgType>text</MsgType><MsgId>9876543210</MsgId>"
      + "<Content><![CDATA[你好 & hi]]></Content></xml>";
  private static final String FOLLOW = PREFIX + "<MsgType>event</MsgType><Event>subscribe</Event>"
      + "<CreateTime>1700000000</CreateTime></xml>";
  private final WxMpService mp = mock(WxMpService.class);
  private final WxMpConfigStorage config = mock(WxMpConfigStorage.class);
  private final SecureInbox inbox = new SecureInbox("account");

  private String deliver(String xml) {
    String body = new WxMpCryptUtil(config).encrypt(xml);
    Map<String, Object> fields = XmlUtils.xml2Map(body);
    return SecureMessageAdapter.reply(mp, inbox, "aes", (String) fields.get("TimeStamp"),
        (String) fields.get("Nonce"), (String) fields.get("MsgSignature"), body);
  }

  private void check(String xml, String recipient, String expected, int count) {
    String body = deliver(xml);
    assertFalse(body.contains(expected));
    Map<String, Object> fields = XmlUtils.xml2Map(body);
    WxMpXmlMessage out = WxMpXmlMessage.fromEncryptedXml(body, config, (String) fields.get("TimeStamp"),
        (String) fields.get("Nonce"), (String) fields.get("MsgSignature"));
    assertEquals(out.getToUser(), recipient);
    assertEquals(out.getFromUser(), inbox.account);
    assertEquals(out.getMsgType(), "text");
    assertEquals(out.getContent(), expected);
    assertEquals(inbox.size(), count);
  }

  private void run() {
    byte[] key = new byte[32];
    new SecureRandom().nextBytes(key);
    String aes = Base64.getEncoder().withoutPadding().encodeToString(key);
    when(config.getAesKey()).thenReturn(aes);
    when(config.getAppId()).thenReturn("test-app");
    when(config.getToken()).thenReturn("test-token");
    String body = new WxMpCryptUtil(config).encrypt(TEXT);
    Map<String, Object> fields = XmlUtils.xml2Map(body);
    String time = (String) fields.get("TimeStamp");
    String nonce = (String) fields.get("Nonce");
    String signature = (String) fields.get("MsgSignature");
    expectThrows(IllegalArgumentException.class,
        () -> SecureMessageAdapter.reply(mp, inbox, "aes", time, nonce, signature, body));
    when(mp.getWxMpConfigStorage()).thenReturn(config);
    when(config.getAesKey()).thenReturn(" ");
    expectThrows(IllegalArgumentException.class,
        () -> SecureMessageAdapter.reply(mp, inbox, "aes", time, nonce, signature, body));
    when(config.getAesKey()).thenReturn(aes);
    expectThrows(IllegalArgumentException.class,
        () -> SecureMessageAdapter.reply(mp, inbox, "raw", time, nonce, signature, body));
    expectThrows(IllegalArgumentException.class,
        () -> SecureMessageAdapter.reply(mp, inbox, "raw", time, nonce, signature, TEXT));
    for (int i = 0; i < 5; i++) {
      String[] args = {"aes", time, nonce, signature, body};
      args[i] = i % 2 == 0 ? null : " ";
      expectThrows(IllegalArgumentException.class,
          () -> SecureMessageAdapter.reply(mp, inbox, args[0], args[1], args[2], args[3], args[4]));
    }
    expectThrows(WxRuntimeException.class,
        () -> SecureMessageAdapter.reply(mp, inbox, "aes", time, nonce, "invalid", body));
    for (String invalid : new String[]{TEXT.replace("account", "other"), TEXT.replace("sender", " "),
        TEXT.replace("<MsgId>9876543210</MsgId>", ""), TEXT.replace("<Content><![CDATA[你好 & hi]]></Content>", ""),
        FOLLOW.replace("1700000000", "0"), FOLLOW.replace("<CreateTime>1700000000</CreateTime>", "")}) {
      expectThrows(IllegalArgumentException.class, () -> deliver(invalid));
    }
    assertEquals(deliver(FOLLOW.replace("subscribe", "unsubscribe")), "success");
    assertEquals(deliver(TEXT.replace("text", "image")), "success");
    assertEquals(inbox.size(), 0);
    check(TEXT, "sender", "sender 收到 你好 & hi", 1);
    check(TEXT, "sender", "sender 收到 你好 & hi", 1);
    expectThrows(WxRuntimeException.class,
        () -> SecureMessageAdapter.reply(mp, inbox, "aes", time, "changed", signature, body));
    assertTrue(inbox.received(9876543210L));
    check(TEXT.replace("9876543210", "9876543211"), "sender", "sender 收到 你好 & hi", 2);
    check(FOLLOW, "sender", "欢迎 sender", 3);
    check(FOLLOW, "sender", "欢迎 sender", 3);
    assertTrue(inbox.welcomed("sender", 1700000000L));
    check(FOLLOW.replace("sender", "second"), "second", "欢迎 second", 4);
    check(FOLLOW.replace("1700000000", "1700000001"), "sender", "欢迎 sender", 5);
  }

  public static void main(String[] args) {
    new SecureMessageAcceptance().run();
  }
}
