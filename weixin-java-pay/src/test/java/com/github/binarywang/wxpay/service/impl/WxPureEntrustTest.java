package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.request.WxMaEntrustRequest;
import com.github.binarywang.wxpay.bean.request.WxMpEntrustRequest;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.util.SignUtils;
import com.github.binarywang.wxpay.util.XmlConfig;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.Map;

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
}
