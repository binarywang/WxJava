package com.github.binarywang.wxpay.service.impl;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.github.binarywang.wxpay.bean.request.WxAppEntrustRequest;
import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import com.github.binarywang.wxpay.bean.result.WxAppEntrustResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.SignUtils;
import com.github.binarywang.wxpay.util.XmlConfig;
import com.google.common.io.ByteStreams;
import com.sun.net.httpserver.HttpServer;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

public class WxAppEntrustTest {
  private static final String KEY = "test-merchant-key";
  private static final String PATH = "pages/index/index?sign_scene=app&pre_entrustweb_id=test-private-id";

  private WxAppEntrustRequest request() {
    return new WxAppEntrustRequest().setContractCode("contract1").setPlanId("0001")
      .setRequestSerial(Long.MAX_VALUE).setContractDisplayAccount("测试<&>账号")
      .setNotifyUrl("https://example.com/notify");
  }

  private WxPayConfig config() {
    WxPayConfig config = new WxPayConfig();
    config.setAppId("app");
    config.setMchId("merchant");
    config.setSubMchId("unused");
    config.setSubAppId("unused");
    config.setMchKey(KEY);
    config.setIfSaveApiData(true);
    return config;
  }

  private String response(String type, boolean mini, String appId, boolean signed, boolean hasId) {
    String body = "<return_code>SUCCESS</return_code><result_code>SUCCESS</result_code><appid>" + appId
      + "</appid><mch_id>merchant</mch_id><nonce_str>test-nonce</nonce_str>"
      + (hasId ? "<pre_entrustweb_id>test-private-id</pre_entrustweb_id>" : "")
      + (mini ? "<miniprogram_username>gh_test</miniprogram_username><miniprogram_path><![CDATA["
        + PATH + "]]></miniprogram_path>" : "");
    String sign = SignUtils.createSign(BaseWxPayResult.fromXML("<xml>" + body + "</xml>",
      WxAppEntrustResult.class).toMap(), type, KEY, new String[0]);
    return "<xml>" + body + (signed ? "<sign>" + sign + "</sign>" : "") + "</xml>";
  }

  @Test
  public void handlesBothLaunchModesAndSignatureTypesOnAllClients() throws Exception {
    boolean previous = XmlConfig.fastMode;
    AtomicReference<String> sent = new AtomicReference<>();
    AtomicReference<String> reply = new AtomicReference<>();
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/proxy/papay/preentrustweb", exchange -> {
      try {
        sent.set(new String(ByteStreams.toByteArray(exchange.getRequestBody()), StandardCharsets.UTF_8));
        byte[] bytes = reply.get().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/xml; charset=UTF-8");
        exchange.sendResponseHeaders("POST".equals(exchange.getRequestMethod()) ? 200 : 405, bytes.length);
        exchange.getResponseBody().write(bytes);
      } finally {
        exchange.close();
      }
    });
    server.start();
    try {
      for (WxPayService client : new WxPayService[]{new WxPayServiceApacheHttpImpl(),
        new WxPayServiceHttpComponentsImpl(), new WxPayServiceJoddHttpImpl()}) {
        WxPayConfig config = config();
        config.setApiHostUrl("http://127.0.0.1:" + server.getAddress().getPort());
        config.setApiHostUrlPath("/proxy");
        client.setConfig(config);
        Logger logger = (Logger) LoggerFactory.getLogger(client.getClass());
        ListAppender<ILoggingEvent> logs = new ListAppender<>();
        logs.start();
        logger.addAppender(logs);
        try {
          for (boolean fast : new boolean[]{true, false}) {
            XmlConfig.fastMode = fast;
            for (boolean mini : new boolean[]{true, false}) {
              String type = mini ? "HMAC-SHA256" : "MD5";
              config.setSignType(mini ? type : null);
              reply.set(response(type, mini, "app", true, true));
              WxAppEntrustRequest request = request().setReturnApp(mini ? "Y" : null);
              WxAppEntrustResult result = client.getWxEntrustPapService().appSign(request);
              Map<String, String> fields = BaseWxPayResult.fromXML(sent.get(), WxAppEntrustResult.class).toMap();
              assertTrue(SignUtils.checkSign(fields, type, KEY));
              assertEquals(fields.get("appid"), "app");
              assertEquals(fields.get("mch_id"), "merchant");
              assertEquals(fields.get("contract_display_account"), "测试<&>账号");
              assertEquals(fields.get("request_serial"), Long.toString(Long.MAX_VALUE));
              assertEquals(fields.get("version"), "1.0");
              assertTrue(fields.get("timestamp").matches("[0-9]{10}"));
              assertEquals(fields.get("return_app"), mini ? "Y" : null);
              assertEquals(fields.get("sign_type"), mini ? type : null);
              assertFalse(fields.containsKey("sub_mch_id") || fields.containsKey("sub_appid") || fields.containsKey("nonce_str"));
              assertEquals(result.getPreEntrustWebId(), "test-private-id");
              if (mini) {
                assertEquals(result.getMiniProgramUsername(), "gh_test");
                assertEquals(result.getMiniProgramPath(), PATH);
              } else {
                assertTrue(result.getMiniProgramUsername() == null || result.getMiniProgramUsername().isEmpty());
              }
              assertNull(client.getWxApiData());
              assertFalse(result.toString().contains("test-private-id"));
              assertFalse(request.toString().contains("测试"));
              for (ILoggingEvent event : logs.list) {
                String message = event.getFormattedMessage();
                assertFalse(message.contains("test-private-id") || message.contains("contract1")
                  || message.contains(request.getSign()));
              }
            }
          }
        } finally {
          logger.detachAppender(logs);
          logs.stop();
        }
      }
    } finally {
      XmlConfig.fastMode = previous;
      server.stop(0);
    }
  }

  @Test
  public void rejectsUnsignedMismatchedOrIncompleteResponses() throws Exception {
    for (String xml : new String[]{response("MD5", true, "app", false, true),
      response("MD5", false, "other", true, true), response("MD5", false, "app", true, false),
      response("MD5", false, "app", true, true).replace("test-private-id", "changed")}) {
      WxPayService client = new WxPayServiceImpl() {
        @Override public String post(String url, String body, boolean useKey, String mimeType) {
          assertFalse(useKey);
          assertEquals(mimeType, "text/xml");
          return xml;
        }
      };
      client.setConfig(config());
      try {
        client.getWxEntrustPapService().appSign(request());
        fail("应拒绝未验签、商户信息不匹配或缺少预签约 ID 的应答");
      } catch (WxPayException e) {
        assertNotNull(e.getMessage());
      }
    }
  }

  @Test
  public void checksRequestBeforeSigning() throws Exception {
    for (WxAppEntrustRequest bad : new WxAppEntrustRequest[]{request().setRequestSerial(0L),
      request().setContractCode("bad-1"), request().setTimestamp("123"), request().setReturnApp("N"),
      request().setContractDisplayAccount("\uD83D\uDE00"), request().setNotifyUrl("https://example.com?a=b")}) {
      try {
        bad.checkAndSign(config());
        fail("应拒绝无效预签约参数");
      } catch (WxPayException expected) {
        assertNull(bad.getSign());
      }
    }
  }
}
