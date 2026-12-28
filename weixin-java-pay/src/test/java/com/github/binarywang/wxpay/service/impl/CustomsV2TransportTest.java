package com.github.binarywang.wxpay.service.impl;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.github.binarywang.wxpay.bean.customs.CustomsV2DeclarationRequest;
import com.github.binarywang.wxpay.bean.customs.CustomsV2DeclarationResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.SignUtils;
import com.google.common.io.ByteStreams;
import com.sun.net.httpserver.HttpServer;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

public class CustomsV2TransportTest {
  @Test
  public void sendsSignedXmlWithoutRetainingIdentityOrSignature() throws Exception {
    String key = "test-merchant-key";
    String content = "<return_code>SUCCESS</return_code><result_code>SUCCESS</result_code>"
      + "<appid>app</appid><mch_id>merchant</mch_id><state>SUCCESS</state><out_trade_no>private-order</out_trade_no>";
    String sign = SignUtils.createSign(CustomsV2DeclarationResult.fromXML("<xml>" + content + "</xml>",
      CustomsV2DeclarationResult.class).toMap(), key);
    AtomicReference<String> received = new AtomicReference<>();
    AtomicReference<String> response = new AtomicReference<>("<xml>" + content + "<sign>" + sign + "</sign></xml>");
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/proxy/cgi-bin/mch/customs/customdeclareorder", exchange -> {
      try {
        received.set(new String(ByteStreams.toByteArray(exchange.getRequestBody()), StandardCharsets.UTF_8));
        byte[] bytes = response.get().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/xml; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
      } finally {
        exchange.close();
      }
    });
    server.start();
    try {
      for (WxPayService client : new WxPayService[]{new WxPayServiceApacheHttpImpl(),
        new WxPayServiceHttpComponentsImpl(), new WxPayServiceJoddHttpImpl()}) {
        WxPayConfig config = new WxPayConfig();
        config.setApiHostUrl("http://127.0.0.1:" + server.getAddress().getPort());
        config.setApiHostUrlPath("/proxy");
        config.setMchId("merchant");
        config.setAppId("app");
        config.setMchKey(key);
        config.setIfSaveApiData(true);
        client.setConfig(config);
        Logger logger = (Logger) LoggerFactory.getLogger(client.getClass());
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
          CustomsV2DeclarationRequest request = new CustomsV2DeclarationRequest().setCustoms("NINGBO")
            .setMchCustomsNo("registration").setOutTradeNo("private-order").setTransactionId("tx")
            .setName("测试姓名").setCertType("IDCARD").setCertId("private-id");
          received.set(null);
          response.set("<xml>" + content + "<sign>" + sign + "</sign></xml>");
          assertEquals(client.getCustomDeclarationV2Service().declare(request).getState(), "SUCCESS");
          assertTrue(received.get().contains("测试姓名"));
          assertTrue(received.get().contains("private-id"));
          assertTrue(received.get().contains(request.getSign()));
          assertNull(client.getWxApiData());
          response.set("<xml>" + content + "<sign>invalid</sign></xml>");
          try {
            client.getCustomDeclarationV2Service().declare(request);
            fail("必须拒绝无效的应答签名");
          } catch (WxPayException expected) {
            assertTrue(expected.getMessage().contains("校验"));
          }
          assertNull(client.getWxApiData());
          for (ILoggingEvent event : appender.list) {
            String text = event.getFormattedMessage();
            assertFalse(text.contains("测试姓名") || text.contains("private-id") || text.contains("private-order")
              || text.contains(sign) || text.contains(request.getSign()));
          }
        } finally {
          logger.detachAppender(appender);
          appender.stop();
        }
      }
    } finally {
      server.stop(0);
    }
  }
}
