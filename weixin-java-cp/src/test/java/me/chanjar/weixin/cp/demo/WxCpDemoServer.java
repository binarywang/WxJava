package me.chanjar.weixin.cp.demo;

import com.sun.net.httpserver.HttpServer;
import me.chanjar.weixin.common.test.DemoHttpHandler;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpServiceImpl;
import me.chanjar.weixin.cp.bean.message.WxCpXmlOutMessage;
import me.chanjar.weixin.cp.bean.message.WxCpXmlOutTextMessage;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import me.chanjar.weixin.cp.constant.WxCpConsts;
import me.chanjar.weixin.cp.message.WxCpMessageHandler;
import me.chanjar.weixin.cp.message.WxCpMessageRouter;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;

/**
 * The type Wx cp demo server.
 */
public class WxCpDemoServer {

  private static WxCpConfigStorage wxCpConfigStorage;
  private static WxCpService wxCpService;
  private static WxCpMessageRouter wxCpMessageRouter;

  /**
   * The entry point of application.
   *
   * @param args the input arguments
   * @throws Exception the exception
   */
  public static void main(String[] args) throws Exception {
    initWeixin();

    HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
    DemoHttpHandler.register(server,
      new WxCpEndpointHandler(wxCpConfigStorage, wxCpService, wxCpMessageRouter),
      new WxCpOAuth2Handler(wxCpService));
    server.start();
  }

  private static void initWeixin() throws IOException {
    try (InputStream is1 = ClassLoader
      .getSystemResourceAsStream("test-config.xml")) {
      WxCpDemoInMemoryConfigStorage config = WxCpDemoInMemoryConfigStorage
        .fromXml(is1);

      wxCpConfigStorage = config;
      wxCpService = new WxCpServiceImpl();
      wxCpService.setWxCpConfigStorage(config);

      WxCpMessageHandler handler = (wxMessage, context, wxService, sessionManager) -> {
        WxCpXmlOutTextMessage m = WxCpXmlOutMessage.TEXT().content("测试加密消息")
          .fromUser(wxMessage.getToUserName())
          .toUser(wxMessage.getFromUserName()).build();
        return m;
      };

      WxCpMessageHandler oauth2handler = (wxMessage, context, wxService, sessionManager) -> {
        String href = "<a href=\""
          + wxService.getOauth2Service().buildAuthorizationUrl(wxCpConfigStorage.getOauth2redirectUri(), null)
          + "\">测试oauth2</a>";
        return WxCpXmlOutMessage.TEXT().content(href)
          .fromUser(wxMessage.getToUserName())
          .toUser(wxMessage.getFromUserName()).build();
      };

      wxCpMessageRouter = new WxCpMessageRouter(wxCpService);
      wxCpMessageRouter.rule()
        .async(false)
        .content("哈哈") // 拦截内容为“哈哈”的消息
        .handler(handler)
        .end()
        .rule()
        .async(false)
        .content("oauth")
        .handler(oauth2handler)
        .end()
        .rule()
        .event(WxCpConsts.EventType.CHANGE_CONTACT)
        .handler((wxMessage, context, wxCpService, sessionManager) -> {
          System.out.println("通讯录发生变更");
          return null;
        })
        .end();

    }
  }
}
