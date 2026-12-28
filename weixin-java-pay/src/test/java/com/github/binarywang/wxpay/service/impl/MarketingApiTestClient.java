package com.github.binarywang.wxpay.service.impl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.testng.Assert.*;

/** 记录营销接口实际传给 APIv3 客户端的请求，禁止测试发送网络请求。 */
class MarketingApiTestClient extends WxPayServiceApacheHttpImpl {
  private static final String BASE = "https://api.test/custom";
  private static final Gson GSON = new Gson();
  private String expectedMethod;
  private String expectedPath;
  private String response;
  JsonObject body;
  String key;

  @Override
  public String getPayBaseUrl() {
    return BASE;
  }

  void expect(String method, String path, String result) {
    expectedMethod = method;
    expectedPath = path;
    response = result;
    body = null;
    key = null;
  }

  private String receive(String method, String url, String data) {
    assertEquals(method, expectedMethod);
    assertEquals(url, BASE + expectedPath);
    body = GSON.fromJson(data, JsonObject.class);
    return response;
  }

  @Override
  public String postV3(String url, HttpPost post) {
    assertEquals(post.getURI().toString(), url);
    key = post.getFirstHeader("Idempotency-Key").getValue();
    try {
      return receive("POST", url, EntityUtils.toString(post.getEntity(), StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new AssertionError(e);
    }
  }

  @Override
  public String getV3(String url) {
    return receive("GET", url, null);
  }

  @Override
  public String postV3(String url, String data) {
    return receive("POST", url, data);
  }

  @Override
  public String patchV3(String url, String data) {
    return receive("PATCH", url, data);
  }

  @Override
  public String postV3WithWechatpaySerial(String url, String data) {
    return receive("POST_SERIAL", url, data);
  }

  @Override
  public String getV3WithWechatPaySerial(String url) {
    return receive("GET_SERIAL", url, null);
  }

  @Override
  public String deleteV3(String url) {
    return receive("DELETE", url, null);
  }
}
