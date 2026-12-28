package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.request.WxH5EntrustRequest;
import com.github.binarywang.wxpay.bean.request.WxMaEntrustRequest;
import com.github.binarywang.wxpay.bean.request.WxMpEntrustRequest;
import com.github.binarywang.wxpay.bean.result.WxH5EntrustResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.SignUtils;
import com.github.binarywang.wxpay.util.XmlConfig;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpServer;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.testng.annotations.Test;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

public class WxPureEntrustTest {
  private static final String KEY = "test-merchant-key";
  private static final String NOTIFY = "https://example.com/notify";
  private static final String ACCOUNT = "中文 +&%";
  private static final String OUTER = "id +&%";

  private WxPayConfig config() {
    WxPayConfig config = new WxPayConfig();
    config.setAppId("app");
    config.setMchId("merchant");
    config.setMchKey(KEY);
    config.setSignType("HMAC-SHA256");
    config.setSubMchId("not-sent");
    config.setSubAppId("not-sent");
    return config;
  }

  private Map<String, String> query(URI uri) throws Exception {
    Map<String, String> result = new HashMap<>();
    for (String pair : uri.getRawQuery().split("&")) {
      String[] parts = pair.split("=", 2);
      assertNull(result.put(parts[0], URLDecoder.decode(parts[1], "UTF-8")));
    }
    return result;
  }

  @Test
  public void signsExactlyThePublicAccountParametersSent() throws Exception {
    boolean previous = XmlConfig.fastMode;
    try {
      for (boolean fast : new boolean[]{true, false}) {
        XmlConfig.fastMode = fast;
        WxPayServiceImpl client = new WxPayServiceImpl();
        client.setConfig(config());
        WxMpEntrustRequest request = WxMpEntrustRequest.newBuilder().planId("1234").contractCode("order1")
          .contractDisplayAccount(ACCOUNT).requestSerial(1000L).timestamp("1710000000").version("1.0")
          .notifyUrl(NOTIFY).outerId(OUTER).returnWeb(0).build();
        for (int value : new int[]{0, 1}) {
          request.setReturnWeb(value);
          URI uri = URI.create(client.getWxEntrustPapService().mpSign(request));
          assertEquals(uri.getPath(), "/papay/entrustweb");
          Map<String, String> sent = query(uri);
          assertEquals(sent.get("contract_display_account"), ACCOUNT);
          assertEquals(sent.get("notify_url"), NOTIFY);
          assertEquals(sent.get("return_web"), value == 1 ? "1" : null);
          assertEquals(sent.get("outerid"), OUTER);
          assertFalse(sent.containsKey("sign_type") || sent.containsKey("sub_appid") || sent.containsKey("sub_mch_id"));
          assertTrue(SignUtils.checkSign(sent, "MD5", KEY));
          assertEquals(request.getSign(), sent.get("sign"));
        }
      }
    } finally {
      XmlConfig.fastMode = previous;
    }
  }

  @Test
  public void returnsMiniProgramExtraDataWithoutMutatingNotifyUrlOnRetry() throws Exception {
    WxPayServiceImpl client = new WxPayServiceImpl();
    client.setConfig(config());
    WxMaEntrustRequest request = WxMaEntrustRequest.newBuilder().planId("001").contractCode("order1")
      .contractDisplayAccount(ACCOUNT).requestSerial(123L).timestamp("1710000000").version("1.0")
      .notifyUrl(NOTIFY).outerId(OUTER).build();
    String json = client.getWxEntrustPapService().maSign(request);
    assertEquals(client.getWxEntrustPapService().maSign(request), json);
    assertEquals(request.getNotifyUrl(), NOTIFY);
    JsonObject extra = GsonParser.parse(json);
    assertEquals(extra.get("outerid").getAsString(), OUTER);
    assertEquals(extra.get("plan_id").getAsString(), "001");
    assertFalse(extra.has("outer_id") || extra.has("version") || extra.has("sign_type") || extra.has("sub_mch_id"));
    assertTrue(extra.getAsJsonPrimitive("request_serial").isNumber());
    assertTrue(extra.getAsJsonPrimitive("timestamp").isNumber());
    Map<String, String> raw = new HashMap<>();
    extra.entrySet().forEach(entry -> raw.put(entry.getKey(), entry.getValue().getAsString()));
    raw.put("notify_url", URLDecoder.decode(raw.get("notify_url"), "UTF-8"));
    assertEquals(raw.get("notify_url"), NOTIFY);
    assertTrue(SignUtils.checkSign(raw, "MD5", KEY));
  }

  private WxH5EntrustRequest h5Request() {
    return WxH5EntrustRequest.newBuilder().planId("1234").contractCode("order1")
      .contractDisplayAccount(ACCOUNT).requestSerial(1000L).timestamp("1710000000").version("1.0")
      .notifyUrl(NOTIFY).outerId(OUTER).clientIp("2001:db8::1").returnAppid("return-app").build();
  }

  @Test
  public void usesV2GetWithoutApiV3CredentialsOnAllClients() throws Exception {
    AtomicReference<URI> sent = new AtomicReference<>();
    AtomicReference<String> response = new AtomicReference<>();
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/prefix/papay/h5entrustweb", exchange -> {
      try {
        sent.set(exchange.getRequestURI());
        byte[] bytes = response.get().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/xml; charset=UTF-8");
        boolean valid = "GET".equals(exchange.getRequestMethod()) && !exchange.getRequestHeaders().containsKey("Authorization");
        exchange.sendResponseHeaders(valid ? 200 : 400, bytes.length);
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
        config.setSignType(null);
        config.setIfSaveApiData(true);
        config.setApiHostUrl("http://127.0.0.1:" + server.getAddress().getPort());
        config.setApiHostUrlPath("/prefix");
        client.setConfig(config);
        for (String type : new String[]{null, "MD5", "HMAC-SHA256"}) {
          WxH5EntrustRequest request = h5Request();
          request.setSignType(type);
          response.set("<xml><return_code>SUCCESS</return_code><result_code>SUCCESS</result_code>"
            + "<result_msg>受理</result_msg><redirect_url><![CDATA[https://example.com/?a=1&b=2]]></redirect_url></xml>");
          WxH5EntrustResult result = client.getWxEntrustPapService().h5Sign(request);
          Map<String, String> fields = query(sent.get());
          assertEquals(fields.get("clientip"), "2001:db8::1");
          assertEquals(fields.get("return_appid"), "return-app");
          assertEquals(fields.get("contract_display_account"), ACCOUNT);
          assertEquals(fields.get("outerid"), OUTER);
          assertEquals(fields.get("notify_url"), NOTIFY);
          assertEquals(fields.get("sign_type"), "MD5".equals(type) ? "MD5" : null);
          assertTrue(SignUtils.checkSign(fields, type == null ? "HMAC-SHA256" : type, KEY));
          assertEquals(result.getRedirectUrl(), "https://example.com/?a=1&b=2");
          assertEquals(result.getResultMsg(), "受理");
          assertNull(client.getWxApiData());
        }
        response.set("<xml><return_code>SUCCESS</return_code><result_code>FAIL</result_code>"
          + "<result_msg>INVALID</result_msg></xml>");
        try {
          client.getWxEntrustPapService().h5Sign(h5Request());
          fail("业务失败必须抛出异常");
        } catch (WxPayException expected) {
          assertNull(client.getWxApiData());
        }
      }
    } finally {
      server.stop(0);
    }
  }
}
