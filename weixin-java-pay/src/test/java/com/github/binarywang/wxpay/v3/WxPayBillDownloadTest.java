package com.github.binarywang.wxpay.v3;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.github.binarywang.wxpay.bean.ecommerce.FundBillRequest;
import com.github.binarywang.wxpay.bean.ecommerce.FundBillResult;
import com.github.binarywang.wxpay.bean.merchanttransfer.ElectronicBillResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceApacheHttpImpl;
import com.github.binarywang.wxpay.service.impl.WxPayServiceHttpComponentsImpl;
import com.github.binarywang.wxpay.service.impl.WxPayServiceJoddHttpImpl;
import com.github.binarywang.wxpay.v3.util.Sm2Provider;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import org.apache.commons.codec.binary.Hex;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpRequestWrapper;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.testng.Assert.*;

public class WxPayBillDownloadTest {
  private static final String BASE = "https://api.mch.weixin.qq.com";
  private static final String URL = BASE + "/v3/bill/downloadurl?token=test-private-download";
  private static final byte[] DATA = {0, -1, 1, 2};

  @Test
  public void signsDownloadWithoutBufferingTheFile() throws Exception {
    Reply response = new Reply(DATA, "application/octet-stream");
    AtomicBoolean checked = new AtomicBoolean();
    Credentials credentials = new Credentials() {
      @Override public String getSchema() { return "test"; }
      @Override public String getToken(HttpRequestWrapper request) { return "fixture"; }
    };
    SignatureExec exec = new SignatureExec(credentials, reply -> {
      checked.set(true);
      return true;
    }, (route, request, context, aware) -> {
      assertTrue(request.containsHeader("Authorization"));
      return request.getOriginal() instanceof WxPayV3DownloadHttpGet ? response : new Reply(DATA, "application/json");
    });
    try (CloseableHttpResponse result = exec.execute(null, HttpRequestWrapper.wrap(new WxPayV3DownloadHttpGet(URL)),
        HttpClientContext.create(), null)) {
      assertEquals(response.stream.available(), DATA.length);
      assertSame(result.getEntity().getContent(), response.stream);
      assertFalse(checked.get());
    }
    try (CloseableHttpResponse result = exec.execute(null, HttpRequestWrapper.wrap(new HttpGet(BASE + "/v3/bill/tradebill")),
        HttpClientContext.create(), null)) {
      assertTrue(checked.get());
      assertTrue(result.getEntity().isRepeatable());
    }
  }

  @Test
  public void callerClosesResponseAfterReadingEitherBillRoute() throws Exception {
    for (WxPayService service : clients()) {
      for (String url : new String[]{URL, BASE + "/v3/billdownload/file?token=test-private-download"}) {
        Reply reply = new Reply(DATA, "application/octet-stream");
        configure(service, reply, url);
        try (InputStream stream = service.downloadBill(url)) {
          assertEquals(reply.closes, 0);
          assertEquals(stream.read(), 0);
          assertEquals(stream.read(), 255);
          stream.close();
        }
        assertEquals(reply.closes, 1);
      }
    }
  }

  @Test
  public void closesJsonErrorsAndRedactsTemporaryUrls() throws Exception {
    for (WxPayService service : clients()) {
      Reply error = new Reply("{\"code\":\"NO_AUTH\",\"message\":\"test-private-message\"}"
        .getBytes(StandardCharsets.UTF_8), "application/json; charset=UTF-8");
      configure(service, error, URL);
      Logger logger = (Logger) LoggerFactory.getLogger(service.getClass());
      ListAppender<ILoggingEvent> logs = new ListAppender<>();
      logs.start();
      logger.addAppender(logs);
      try {
        try {
          service.downloadBill(URL);
          fail("Expected a bill error");
        } catch (WxPayException e) {
          assertEquals(e.getErrCode(), "NO_AUTH");
        }
        assertEquals(error.closes, 1);
        configure(service, new Reply(DATA, "application/octet-stream"), URL);
        try (InputStream stream = service.downloadBill(URL)) {
          assertEquals(stream.read(), 0);
        }
        assertFalse(logs.list.isEmpty());
        for (ILoggingEvent event : logs.list) {
          assertFalse(event.getFormattedMessage().contains("test-private"));
        }
      } finally {
        logger.detachAppender(logs);
        logs.stop();
      }
    }
  }

  private static WxPayService[] clients() {
    return new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()};
  }

  private static void configure(WxPayService service, Reply reply, String url) {
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId("test-public-key-id");
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) {
        assertEquals(request.getRequestLine().getMethod(), "GET");
        assertEquals(request.getRequestLine().getUri(), url);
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

  @Test
  public void appliesForEncryptedFilesThroughBothClientsWithoutLoggingTheQuery() throws Exception {
    String path = "/v3/bill/sub-merchant-fundflowbill";
    String query = "?sub_mchid=test-private%2B%26&bill_date=2026-01-03&account_type=DEPOSIT&algorithm=SM4_GCM";
    String body = "{\"download_bill_count\":2,\"download_bill_list\":["
      + "{\"bill_sequence\":2,\"hash_type\":\"SHA1\",\"hash_value\":\"hash\",\"download_url\":\"" + URL
      + "\",\"encrypt_key\":\"test-private-key\",\"nonce\":\"test-private-nonce\"},{\"bill_sequence\":1}]}";
    for (WxPayService service : clients()) {
      FundBillRequest request = FundBillRequest.builder().billDate("2026-01-03").accountType("DEPOSIT")
        .algorithm("SM4_GCM").tarType("GZIP").build();
      String expected = BASE + "/prefix" + path + query + "&tar_type=GZIP";
      Reply reply = new Reply(body.getBytes(StandardCharsets.UTF_8), "application/json");
      configure(service, reply, expected);
      service.getConfig().setApiHostUrlPath("/prefix");
      Logger logger = (Logger) LoggerFactory.getLogger(service.getClass());
      ListAppender<ILoggingEvent> logs = new ListAppender<>();
      logs.start();
      logger.addAppender(logs);
      try {
        FundBillResult result = service.applySubMerchantFundFlowBill("test-private+&", request);
        assertEquals(reply.closes, 1);
        assertEquals(result.getDownloadBillCount(), 2);
        FundBillResult.FundBill file = result.getDownloadBillList()[0];
        assertEquals(file.getBillSequence(), "2");
        assertEquals(file.getDownloadUrl(), URL);
        assertEquals(file.getHashType(), "SHA1");
        assertEquals(file.getHashValue(), "hash");
        assertEquals(file.getEncryptKey(), "test-private-key");
        assertEquals(file.getNonce(), "test-private-nonce");
        assertFalse(result.toString().contains("test-private"));
        assertFalse(logs.list.isEmpty());
        for (ILoggingEvent event : logs.list) {
          assertFalse(event.getFormattedMessage().contains("test-private"));
        }
      } finally {
        logger.detachAppender(logs);
        logs.stop();
      }
      request.setTarType(null);
      request.setAlgorithm("AEAD_AES_256_GCM");
      configure(service, new Reply("{\"download_bill_count\":0}".getBytes(StandardCharsets.UTF_8), "application/json"),
        BASE + path + query.replace("SM4_GCM", "AEAD_AES_256_GCM"));
      FundBillResult empty = service.applySubMerchantFundFlowBill("test-private+&", request);
      assertEquals(empty.getDownloadBillCount(), 0);
      assertNull(empty.getDownloadBillList());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresAnAlgorithmBeforeRequestingTheBill() throws Exception {
    FundBillRequest request = FundBillRequest.builder().billDate("2026-01-03").accountType("BASIC").build();
    new WxPayServiceApacheHttpImpl().applySubMerchantFundFlowBill("test", request);
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void unsupportedClientDoesNotReturnNull() throws Exception {
    new WxPayServiceJoddHttpImpl().applySubMerchantFundFlowBill("test", FundBillRequest.builder().build());
  }

  @Test
  public void downloadVerifiedElectronicBill() throws Exception {
    String[] urls = {BASE + "/v3/transferdownload/signfile?token=test%2Bdata%3D&x=1",
      "https://api2.mch.weixin.qq.com/v3/transferbilldownload/file?token=test%2Bvalue"};
    Path dir = Files.createTempDirectory("wx-receipt");
    Path target = dir.resolve("bill.pdf");
    try {
      for (WxPayService service : clients()) {
        for (String algorithm : new String[]{"SHA256", "SM3", "SHA1"}) {
          String url = urls["SHA1".equals(algorithm) ? 0 : 1];
          MessageDigest digest = "SM3".equals(algorithm) ? MessageDigest.getInstance("SM3", Sm2Provider.get())
            : MessageDigest.getInstance("SHA1".equals(algorithm) ? "SHA-1" : "SHA-256");
          String expected = Hex.encodeHexString(digest.digest(DATA)).toUpperCase(java.util.Locale.ROOT);
          ElectronicBillResult bill = ElectronicBillResult.builder().downloadUrl(url).signatureStatus("FINISHED")
            .hashType(algorithm).hashValue(expected).build();
          Reply reply = new Reply(DATA, "application/pdf");
          configure(service, reply, url);
          service.getMerchantTransferService().downloadElectronicBill(bill, target.toFile());
          assertEquals(Files.readAllBytes(target), DATA);
          assertEquals(reply.closes, 1);
        }
      }
    } finally {
      Files.deleteIfExists(target);
      Files.delete(dir);
    }
  }

  @Test
  public void failedReceiptValidationPreservesTargetAndClosesResponse() throws Exception {
    String url = BASE + "/v3/transferdownload/signfile?token=placeholder";
    Path dir = Files.createTempDirectory("wx-receipt");
    Path target = dir.resolve("existing.pdf");
    try {
      Files.write(target, DATA);
      for (byte[] bytes : new byte[][]{new byte[]{1}, new byte[0]}) {
        WxPayService service = new WxPayServiceApacheHttpImpl();
        Reply reply = new Reply(bytes, "application/pdf");
        configure(service, reply, url);
        ElectronicBillResult bill = ElectronicBillResult.builder().signatureStatus("FINISHED")
          .hashType("SHA256").hashValue(Hex.encodeHexString(MessageDigest.getInstance("SHA-256").digest()))
          .downloadUrl(url).build();
        try {
          service.getMerchantTransferService().downloadElectronicBill(bill, target.toFile());
          fail("Invalid receipt must be rejected");
        } catch (WxPayException e) {
          assertFalse(e.getMessage().contains("placeholder"));
        }
        assertEquals(Files.readAllBytes(target), DATA);
        assertEquals(reply.closes, 1);
      }
    } finally {
      Files.deleteIfExists(target);
      Files.delete(dir);
    }
  }
}
