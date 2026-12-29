package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import org.apache.http.Header;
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
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.testng.Assert.*;

/**
 * 消费者投诉 2.0 商户反馈图片请求接口单元测试.
 */
public class ComplaintDownloadImageTest {
  private static final String MEDIA_ID = "ChsyMDAwMDAwMjAyNDExMDgxNTAyMjQ4MTU1MTgYBSCIk8y5BigBMAE4AQ==";
  private static final String ENCODED_PATH =
    "https://api.mch.weixin.qq.com/v3/merchant-service/images/"
      + "ChsyMDAwMDAwMjAyNDExMDgxNTAyMjQ4MTU1MTgYBSCIk8y5BigBMAE4AQ%3D%3D";

  @Test
  public void downloadsImageBytesAndClosesResponseOnBothClients() throws Exception {
    byte[] expectedBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      MockResponse reply = new MockResponse(200, expectedBytes, "image/png");
      configure(service, reply, ENCODED_PATH);

      try (InputStream stream = service.getComplaintsService().downloadResponseImage(MEDIA_ID)) {
        assertEquals(reply.closes, 0);
        byte[] actual = readAll(stream);
        assertEquals(actual, expectedBytes);
      }
      assertEquals(reply.closes, 1);
    }
  }

  @Test
  public void closesResponseWhenWechatReturnsJsonError() throws Exception {
    byte[] errorJson = "{\"code\":\"PARAM_ERROR\",\"message\":\"无效的media_id\"}"
      .getBytes(StandardCharsets.UTF_8);
    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      MockResponse reply = new MockResponse(400, errorJson, "application/json; charset=UTF-8");
      configure(service, reply, ENCODED_PATH);
      try {
        service.getComplaintsService().downloadResponseImage(MEDIA_ID);
        fail("预期应抛出 WxPayException");
      } catch (WxPayException e) {
        assertEquals(e.getErrCode(), "PARAM_ERROR");
      }
      assertEquals(reply.closes, 1);
    }
  }

  @Test
  public void rejectsInvalidMediaId() {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    String tooLong = new String(new char[257]).replace('\0', 'a');
    for (String invalid : new String[]{null, "", "   ", ".", "..", tooLong}) {
      try {
        service.getComplaintsService().downloadResponseImage(invalid);
        fail("非法 mediaId 应当被拒绝: " + invalid);
      } catch (WxPayException expected) {
        assertNotNull(expected.getMessage());
      }
    }
  }

  private static void configure(WxPayService service, MockResponse reply, String expectedUrl) {
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId("PUB_KEY_ID_TEST");
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) {
        assertEquals(request.getRequestLine().getMethod(), "GET");
        assertEquals(request.getRequestLine().getUri(), expectedUrl);
        Header[] acceptHeaders = request.getHeaders("Accept");
        assertEquals(acceptHeaders.length, 1);
        assertEquals(acceptHeaders[0].getValue(), "*/*");
        return reply;
      }

      @Override
      public void close() {
      }

      @Override
      public org.apache.http.params.HttpParams getParams() {
        return null;
      }

      @Override
      public org.apache.http.conn.ClientConnectionManager getConnectionManager() {
        return null;
      }
    });
    service.setConfig(config);
  }

  private static byte[] readAll(InputStream input) throws IOException {
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    byte[] buffer = new byte[1024];
    int len;
    while ((len = input.read(buffer)) != -1) {
      output.write(buffer, 0, len);
    }
    return output.toByteArray();
  }

  private static class MockResponse extends BasicHttpResponse implements CloseableHttpResponse {
    private final ByteArrayInputStream stream;
    private int closes;

    MockResponse(int statusCode, byte[] bytes, String contentType) {
      super(new ProtocolVersion("HTTP", 1, 1), statusCode, statusCode == 200 ? "OK" : "Bad Request");
      this.stream = new ByteArrayInputStream(bytes);
      setEntity(new InputStreamEntity(this.stream, bytes.length));
      setHeader("Content-Type", contentType);
    }

    @Override
    public void close() throws IOException {
      closes++;
      stream.close();
    }
  }
}
