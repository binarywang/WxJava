package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.WxPayV3DownloadHttpGet;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.time.Instant;
import java.util.Base64;
import java.util.stream.Stream;

import static org.testng.Assert.*;

public class GlobalStatementTest {
  private static final String URL = "https://apihk.mch.weixin.qq.com/v3/global/statements?date=20260101&";
  private static final byte[] DATA = "交易,金额\r\norder,5.00\r\n".getBytes(StandardCharsets.UTF_8);

  private static WxPayService[] clients() {
    return new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()};
  }

  private static void configure(WxPayService service, Reply reply, String url) {
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId("PUB_KEY_ID_TEST");
    config.setMchId("merchant");
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) {
        assertEquals(request.getRequestLine().getMethod(), "GET");
        assertEquals(request.getRequestLine().getUri(), url);
        assertTrue(request instanceof WxPayV3DownloadHttpGet);
        return reply;
      }
      @Override public void close() { }
      @Override public org.apache.http.params.HttpParams getParams() { return null; }
      @Override public org.apache.http.conn.ClientConnectionManager getConnectionManager() { return null; }
    });
    service.setConfig(config);
  }

  private static class Reply extends BasicHttpResponse implements CloseableHttpResponse {
    private final ByteArrayInputStream stream;
    private int closes;

    Reply(byte[] bytes, String type) {
      super(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
      stream = new ByteArrayInputStream(bytes);
      setEntity(new InputStreamEntity(stream, bytes.length));
      setHeader("Content-Type", type);
    }

    @Override
    public void close() throws IOException {
      closes++;
      stream.close();
    }
  }

  private static KeyPair keys() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    return generator.generateKeyPair();
  }

  private Reply signed(WxPayService service, KeyPair keys, String url, String sha1, long timestamp) throws Exception {
    Reply reply = new Reply(DATA, "text/plain; charset=utf-8");
    configure(service, reply, url);
    service.getConfig().setVerifier(new PublicCertificateVerifier(keys.getPublic(), "PUB_KEY_ID_TEST"));
    String message = timestamp + "\nnonce\n{\"sha1\" : \"" + sha1 + "\"}\n";
    Signature signer = Signature.getInstance("SHA256withRSA");
    signer.initSign(keys.getPrivate());
    signer.update(message.getBytes(StandardCharsets.UTF_8));
    reply.setHeader("Wechatpay-Statement-Sha1", sha1);
    reply.setHeader("Wechatpay-Timestamp", Long.toString(timestamp));
    reply.setHeader("Wechatpay-Nonce", "nonce");
    reply.setHeader("Wechatpay-Serial", "PUB_KEY_ID_TEST");
    reply.setHeader("Wechatpay-Signature", Base64.getEncoder().encodeToString(signer.sign()));
    return reply;
  }

  @Test
  public void validatesSignedDigestAndReplacesFileForEachMode() throws Exception {
    KeyPair keys = keys();
    Path target = Files.createTempFile("statement", ".csv");
    try {
      for (WxPayService service : clients()) {
        String[] params = {"mchid=merchant", "sp_mchid=merchant", "sp_mchid=merchant&sub_mchid=sub%26id"};
        for (int mode = 0; mode < params.length; mode++) {
          Files.write(target, new byte[]{1});
          Reply reply = signed(service, keys, URL + params[mode], DigestUtils.sha1Hex(DATA), Instant.now().getEpochSecond());
          service.downloadGlobalStatement("20260101", mode != 0, mode == 2 ? "sub&id" : null, target.toFile());
          assertEquals(Files.readAllBytes(target), DATA);
          assertEquals(reply.closes, 1);
        }
      }
    } finally {
      Files.deleteIfExists(target);
    }
  }

  @Test
  public void rejectsInvalidResponsesAndCleansTemporaryFiles() throws Exception {
    KeyPair keys = keys();
    Path dir = Files.createTempDirectory("global-statement");
    Path target = dir.resolve("statement.csv");
    Files.write(target, new byte[]{1});
    try {
      for (WxPayService service : clients()) {
        for (int mode = 0; mode < 7; mode++) {
          String digest = mode == 0 ? DigestUtils.sha1Hex("other") : DigestUtils.sha1Hex(DATA);
          Reply reply = signed(service, keys, URL + "mchid=merchant", digest,
            mode == 1 ? 1L : Instant.now().getEpochSecond());
          if (mode == 2) {
            reply.setHeader("Wechatpay-Nonce", "changed");
          } else if (mode == 3) {
            reply.removeHeaders("Wechatpay-Statement-Sha1");
          } else if (mode == 4) {
            reply.addHeader("Wechatpay-Statement-Sha1", digest);
          } else if (mode == 5) {
            reply.setEntity(new InputStreamEntity(new InputStream() {
              @Override public int read() throws IOException {
                throw new IOException("interrupted");
              }
            }, -1));
          } else if (mode == 6) {
            reply.setHeader("Wechatpay-Signature-Type", "UNSUPPORTED");
          }
          try {
            service.downloadGlobalStatement("20260101", false, null, target.toFile());
            fail("应拒绝无效对账单");
          } catch (WxPayException e) {
            assertNotEquals(mode, 5);
          } catch (IOException e) {
            assertEquals(mode, 5);
            assertEquals(e.getMessage(), "interrupted");
          }
          assertEquals(reply.closes, 1);
          assertEquals(Files.readAllBytes(target), new byte[]{1});
          try (Stream<Path> files = Files.list(dir)) {
            assertEquals(files.count(), 1L);
          }
        }
      }
    } finally {
      Files.deleteIfExists(target);
      Files.deleteIfExists(dir);
    }
  }

  @Test(expectedExceptions = WxPayException.class)
  public void directMerchantCannotPassSubMerchant() throws Exception {
    WxPayService service = clients()[0];
    configure(service, null, null);
    service.downloadGlobalStatement("20260101", false, "sub", null);
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsJodd() throws Exception {
    new WxPayServiceJoddHttpImpl().downloadGlobalStatement("20260101", false, null, null);
  }
}
