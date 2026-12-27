package me.chanjar.weixin.mp.demo;

import com.sun.net.httpserver.HttpServer;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.test.DemoHttpHandler;
import me.chanjar.weixin.mp.api.WxMpMessageHandler;
import me.chanjar.weixin.mp.api.WxMpMessageRouter;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceHttpClientImpl;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;

public class WxMpDemoServer {

  private static WxMpConfigStorage wxMpConfigStorage;
  private static WxMpService wxMpService;
  private static WxMpMessageRouter wxMpMessageRouter;

  public static void main(String[] args) throws Exception {
    initWeixin();

    HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
    DemoHttpHandler.register(server,
      new WxMpEndpointHandler(wxMpConfigStorage, wxMpService, wxMpMessageRouter),
      new WxMpOAuth2Handler(wxMpService));
    server.start();
  }

  private static void initWeixin() {
    try (InputStream is1 = ClassLoader.getSystemResourceAsStream("test-config.xml")) {
      WxMpDemoInMemoryConfigStorage config = WxMpDemoInMemoryConfigStorage.fromXml(is1);

      wxMpConfigStorage = config;
      wxMpService = new WxMpServiceHttpClientImpl();
      wxMpService.setWxMpConfigStorage(config);

      WxMpMessageHandler logHandler = new DemoLogHandler();
      WxMpMessageHandler textHandler = new DemoTextHandler();
      WxMpMessageHandler imageHandler = new DemoImageHandler();
      WxMpMessageHandler oauth2handler = new DemoOAuth2Handler();
      DemoGuessNumberHandler guessNumberHandler = new DemoGuessNumberHandler();

      wxMpMessageRouter = new WxMpMessageRouter(wxMpService);
      wxMpMessageRouter.rule().handler(logHandler).next().rule()
        .msgType(WxConsts.XmlMsgType.TEXT).matcher(guessNumberHandler)
        .handler(guessNumberHandler).end().rule().async(false).content("哈哈")
        .handler(textHandler).end().rule().async(false).content("图片")
        .handler(imageHandler).end().rule().async(false).content("oauth")
        .handler(oauth2handler).end();
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
