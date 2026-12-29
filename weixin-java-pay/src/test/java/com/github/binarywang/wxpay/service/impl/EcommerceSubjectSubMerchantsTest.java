package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.ecommerce.SubjectSubMerchantQueryRequest;
import com.github.binarywang.wxpay.bean.ecommerce.SubjectSubMerchantQueryResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.HttpVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.testng.annotations.Test;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 平台收付通查询主体下特约商户单元测试.
 */
public class EcommerceSubjectSubMerchantsTest {

  @Test
  public void querySubjectSubMerchantsEncryptsCertNumberAndPreservesInput() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();

    String respJson = "{"
      + "\"data\":[{\"sub_mchid\":\"1900000109\",\"merchant_shortname\":\"腾讯科技有限公司\",\"sign_time\":\"2018-06-08T10:34:56+08:00\"}],"
      + "\"offset\":0,"
      + "\"limit\":20,"
      + "\"total_count\":100"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> serialRef = new AtomicReference<>();

      WxPayConfig config = new WxPayConfig();
      config.setPublicKeyId("PUB_KEY_ID_TEST");
      config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), "PUB_KEY_ID_TEST"));
      config.setApiV3HttpClient(new CloseableHttpClient() {
        @Override
        protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
          methodRef.set(request.getRequestLine().getMethod());
          uriRef.set(request.getRequestLine().getUri());
          Header serial = request.getFirstHeader("Wechatpay-Serial");
          serialRef.set(serial == null ? null : serial.getValue());
          return new JsonResponse(200, respJson);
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

      SubjectSubMerchantQueryRequest request = SubjectSubMerchantQueryRequest.newBuilder()
        .organizationType("SUBJECT_TYPE_ENTERPRISE")
        .certNumber("91440300MA5TEST001")
        .limit(20L)
        .offset(0L)
        .build();

      SubjectSubMerchantQueryResult result = service.getEcommerceService().querySubjectSubMerchants(request);

      assertEquals(methodRef.get(), "GET");
      assertEquals(serialRef.get(), "PUB_KEY_ID_TEST");
      assertTrue(uriRef.get().startsWith(
        "https://api.mch.weixin.qq.com/v3/ecommerce/subject-sub-merchants?organization_type=SUBJECT_TYPE_ENTERPRISE&cert_number="));
      assertTrue(uriRef.get().endsWith("&limit=20&offset=0"));

      Matcher m = Pattern.compile("cert_number=([^&]+)").matcher(uriRef.get());
      assertTrue(m.find());
      String cipherCert = URLDecoder.decode(m.group(1), StandardCharsets.UTF_8.name());
      assertNotEquals(cipherCert, "91440300MA5TEST001");
      assertEquals(RsaCryptoUtil.decryptOAEP(cipherCert, wechatPayPair.getPrivate()), "91440300MA5TEST001");

      assertEquals(request.getCertNumber(), "91440300MA5TEST001");
      assertFalse(request.toString().contains("91440300MA5TEST001"));
      assertEquals(result.getTotalCount(), Long.valueOf(100L));
      assertEquals(result.getData().get(0).getSubMchid(), "1900000109");
      assertEquals(result.getData().get(0).getMerchantShortname(), "腾讯科技有限公司");
    }

    try {
      new WxPayServiceApacheHttpImpl().getEcommerceService().querySubjectSubMerchants(
        SubjectSubMerchantQueryRequest.newBuilder()
          .organizationType("SUBJECT_TYPE_ENTERPRISE")
          .certNumber("123456")
          .limit(201L)
          .build());
      fail("超限 limit 应被拒绝");
    } catch (WxPayException expected) {
      // expected
    }
  }

  private static class JsonResponse extends BasicHttpResponse implements CloseableHttpResponse {
    JsonResponse(int statusCode, String json) {
      super(HttpVersion.HTTP_1_1, statusCode, "OK");
      setHeader("Content-Type", "application/json; charset=UTF-8");
      setEntity(new StringEntity(json, StandardCharsets.UTF_8));
    }

    @Override
    public Locale getLocale() {
      return Locale.CHINA;
    }

    @Override
    public void close() {
    }
  }
}
