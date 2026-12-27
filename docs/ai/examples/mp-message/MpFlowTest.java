import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class MpFlowTest {
  private static final String XML = "<xml><ToUserName>app</ToUserName>"
      + "<FromUserName>sender</FromUserName><MsgType>text</MsgType><Content>hi</Content></xml>";

  private String verifyUrl(WxMpService service, String signature, String echo) {
    if (!service.checkSignature("100", "nonce", signature)) {
      throw new IllegalArgumentException("URL 校验失败");
    }
    return echo;
  }

  @Test
  public void verifyAndRoute() {
    WxMpService service = mock(WxMpService.class);
    when(service.checkSignature("100", "nonce", "valid")).thenReturn(true);
    assertEquals(verifyUrl(service, "valid", "challenge"), "challenge");
    String reply = MpMessage.reply(service, "100", "nonce", "valid", XML);
    WxMpXmlMessage response = WxMpXmlMessage.fromXml(reply);
    assertEquals(response.getFromUser(), "app");
    assertEquals(response.getToUser(), "sender");
    assertEquals(response.getContent(), "已收到");
    assertEquals(MpMessage.reply(service, "100", "nonce", "valid", XML.replace("text", "event")), "success");
  }

  @Test
  public void rejectBeforeParsing() {
    WxMpService service = mock(WxMpService.class);
    expectThrows(IllegalArgumentException.class, () -> verifyUrl(service, "bad", "challenge"));
    expectThrows(IllegalArgumentException.class,
        () -> MpMessage.reply(service, "100", "nonce", "bad", "not xml"));
  }
}
