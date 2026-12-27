package com.github.binarywang.wxpay.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.apache.http.client.methods.HttpPost;
import org.testng.Assert;

class ProductCouponTestClient extends WxPayServiceImpl {
  private final String response;
  private String method;
  private String url;
  private String body;
  HttpPost upload;
  String multipart;

  ProductCouponTestClient(String response) {
    this.response = response;
  }

  @Override
  public String getPayBaseUrl() {
    return "https://pay.example";
  }

  @Override
  public String postV3(String url, String body) {
    return record("POST", url, body);
  }

  @Override
  public String postV3(String url, HttpPost post) {
    this.upload = post;
    try {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      post.getEntity().writeTo(bytes);
      this.multipart = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    return record("POST", url, null);
  }

  @Override
  public String patchV3(String url, String body) {
    return record("PATCH", url, body);
  }

  @Override
  public String getV3(String url) {
    return record("GET", url, null);
  }

  private String record(String method, String url, String body) {
    this.method = method;
    this.url = url;
    this.body = body;
    return response;
  }

  void check(String verb, String path, String expectedBody) {
    Assert.assertEquals(method, verb);
    Assert.assertEquals(url, getPayBaseUrl() + path);
    Assert.assertEquals(body, expectedBody);
  }
}
