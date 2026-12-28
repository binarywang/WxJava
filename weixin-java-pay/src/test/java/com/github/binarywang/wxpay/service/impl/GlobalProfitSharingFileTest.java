package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.v3.WechatPayUploadHttpPost;
import com.github.binarywang.wxpay.v3.auth.Signer;
import com.github.binarywang.wxpay.v3.auth.WxPayCredentials;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestWrapper;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.RandomAccessFile;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.testng.Assert.*;

public class GlobalProfitSharingFileTest {
  private String multipart(HttpPost post) throws java.io.IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    post.getEntity().writeTo(bytes);
    return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
  }

  @Test
  public void signsExactMultipartMetadataAndReturnsFileId() throws Exception {
    final WechatPayUploadHttpPost[] sent = new WechatPayUploadHttpPost[1];
    GlobalPayTestClient client = new GlobalPayTestClient(null) {
      @Override
      public String postV3(String url, HttpPost post) {
        assertEquals(url, "https://apihk.mch.weixin.qq.com/v3/global/merchant-storage/file/upload");
        assertEquals(post.getURI().toString(), url);
        sent[0] = (WechatPayUploadHttpPost) post;
        return "{\"file_id\":\"test-file-id\"}";
      }
    };
    Path file = Files.createTempFile("合作关系", ".PDF");
    try {
      Files.write(file, "abc".getBytes(StandardCharsets.UTF_8));
      assertEquals(client.getGlobalProfitSharingService().uploadFile(file.toFile()), "test-file-id");
      String meta = sent[0].getMeta();
      JsonObject json = new Gson().fromJson(meta, JsonObject.class);
      assertEquals(json.get("filename").getAsString(), file.getFileName().toString());
      assertEquals(json.get("digest").getAsString(), "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
      assertEquals(json.entrySet().size(), 2);
      final String[] signed = new String[1];
      WxPayCredentials credentials = new WxPayCredentials("merchant", message -> {
        signed[0] = new String(message, StandardCharsets.UTF_8);
        return new Signer.SignatureResult("test-signature", "serial");
      });
      credentials.getToken(HttpRequestWrapper.wrap(sent[0]));
      assertTrue(signed[0].startsWith("POST\n/v3/global/merchant-storage/file/upload\n"));
      assertTrue(signed[0].endsWith("\n" + meta + "\n"));
      String multipart = multipart(sent[0]);
      assertTrue(multipart.contains("name=\"file\""));
      assertTrue(multipart.contains("name=\"meta\""));
      assertTrue(multipart.contains(meta));
      assertTrue(multipart.contains("abc"));
    } finally {
      Files.deleteIfExists(file);
    }
  }

  @Test(expectedExceptions = WxPayException.class, expectedExceptionsMessageRegExp = ".*5 MB.*")
  public void refusesOversizeFileBeforeSending() throws Exception {
    Path file = Files.createTempFile("oversize", ".png");
    try {
      try (RandomAccessFile content = new RandomAccessFile(file.toFile(), "rw")) {
        content.setLength(5 * 1024 * 1024 + 1);
      }
      new GlobalPayTestClient(null).getGlobalProfitSharingService().uploadFile(file.toFile());
    } finally {
      Files.deleteIfExists(file);
    }
  }

  @Test(expectedExceptions = WxPayException.class, expectedExceptionsMessageRegExp = ".*文件名.*")
  public void refusesUnsafeFilenameBeforeOpening() throws Exception {
    new GlobalPayTestClient(null).getGlobalProfitSharingService().uploadFile(new File("unsafe\rname.jpg"));
  }

  @Test
  public void preservesInvoiceMetadataAndFile() throws Exception {
    String meta = "{\"file_type\":\"PDF\"}";
    WechatPayUploadHttpPost invoice = new WechatPayUploadHttpPost.Builder(URI.create("https://example.com/invoice"))
      .withFapiaoFile("test.pdf", meta, new ByteArrayInputStream("invoice".getBytes(StandardCharsets.UTF_8)))
      .buildFapiaoFile();
    String body = multipart(invoice);
    assertEquals(invoice.getMeta(), meta);
    assertTrue(body.contains(meta));
    assertTrue(body.contains("invoice"));
  }
}
