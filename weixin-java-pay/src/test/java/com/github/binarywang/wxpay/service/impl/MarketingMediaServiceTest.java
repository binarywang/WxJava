package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.media.MarketingImageUploadResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.v3.WechatPayUploadHttpPost;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.apache.commons.codec.digest.DigestUtils;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.testng.Assert.*;

public class MarketingMediaServiceTest {
  private static final String URL = "https://example.test/card.png";
  private static final String RESPONSE = "{\"media_url\":\"" + URL + "\"}";
  private static final int MAX_SIZE = 2 * 1024 * 1024;
  private static final byte[] CONTENT = "image-content".getBytes(StandardCharsets.UTF_8);

  private void checkUpload(ProductCouponTestClient client, MarketingImageUploadResult result, String name) {
    client.check("POST", "/v3/marketing/favor/media/image-upload", null);
    WechatPayUploadHttpPost post = (WechatPayUploadHttpPost) client.upload;
    assertTrue(post.getEntity().getContentType().getValue().startsWith("multipart/form-data"));
    assertTrue(post.getFirstHeader("Accept").getValue().startsWith("application/json"));
    JsonObject meta = new Gson().fromJson(post.getMeta(), JsonObject.class);
    assertEquals(meta.get("filename").getAsString(), name);
    assertEquals(meta.get("sha256").getAsString(), DigestUtils.sha256Hex(CONTENT));
    assertTrue(client.multipart.contains("name=\"meta\""));
    assertTrue(client.multipart.contains(post.getMeta()));
    assertTrue(client.multipart.contains("name=\"file\""));
    assertTrue(client.multipart.contains("image-content"));
    assertEquals(result.getMediaUrl(), URL);
  }

  @Test
  public void uploadsFile() throws Exception {
    Path file = Files.createTempFile("card", ".jpg");
    try {
      Files.write(file, CONTENT);
      ProductCouponTestClient client = new ProductCouponTestClient(RESPONSE);
      checkUpload(client, client.getMarketingMediaService().imageUploadV3(file.toFile()), file.getFileName().toString());
    } finally {
      Files.deleteIfExists(file);
    }
  }

  @Test
  public void uploadsStreamWithoutClosingIt() throws Exception {
    ByteArrayInputStream input = new ByteArrayInputStream(CONTENT) {
      @Override
      public void close() {
        fail("调用方负责关闭图片流");
      }
    };
    ProductCouponTestClient client = new ProductCouponTestClient(RESPONSE);
    checkUpload(client, client.getMarketingMediaService().imageUploadV3(input, "会员.PNG"), "会员.PNG");
  }

  @Test
  public void acceptsExactSizeLimit() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient(RESPONSE);
    ByteArrayInputStream input = new ByteArrayInputStream(new byte[MAX_SIZE]);
    assertEquals(client.getMarketingMediaService().imageUploadV3(input, "card.bmp").getMediaUrl(), URL);
  }

  @Test
  public void stopsReadingAfterFirstExcessByte() throws Exception {
    ProductCouponTestClient client = new ProductCouponTestClient(RESPONSE);
    ByteArrayInputStream input = new ByteArrayInputStream(new byte[MAX_SIZE + 10]);
    try {
      client.getMarketingMediaService().imageUploadV3(input, "card.png");
      fail("图片过大时应该拒绝上传");
    } catch (WxPayException expected) {
      assertEquals(input.available(), 9);
      assertNull(client.upload);
    }
  }

  @DataProvider
  public Object[][] invalidFiles() {
    return new Object[][]{
      {"empty.jpg", new byte[0]}, {"card.gif", CONTENT}, {"card\".jpg", CONTENT},
      {"card\r\n.png", CONTENT}, {"card\\.bmp", CONTENT}, {new String(new char[125]).replace('\0', 'x') + ".jpg", CONTENT}
    };
  }

  @Test(dataProvider = "invalidFiles", expectedExceptions = WxPayException.class)
  public void rejectsInvalidFiles(String name, byte[] data) throws Exception {
    new ProductCouponTestClient(RESPONSE).getMarketingMediaService()
      .imageUploadV3(new ByteArrayInputStream(data), name);
  }
}
