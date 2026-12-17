package com.github.binarywang.wxpay.config;

import com.sun.net.httpserver.HttpServer;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Date;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

/**
 * <pre>
 *  Created by BinaryWang on 2017/6/18.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxPayConfigTest {
  private static final String TEST_MCH_ID = "123";

  private Path tempP12File;
  private String base64P12;
  private HttpServer certServer;
  private String certHttpUrl;

  @BeforeClass
  public void setUpCertFixtures() throws Exception {
    byte[] p12Bytes = createPkcs12Bytes(TEST_MCH_ID.toCharArray());
    this.tempP12File = Files.createTempFile("wxpay-test-cert-", ".p12");
    Files.write(this.tempP12File, p12Bytes);
    this.base64P12 = Base64.getEncoder().encodeToString(p12Bytes);

    this.certServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    this.certServer.createContext("/cert.p12", exchange -> {
      exchange.sendResponseHeaders(200, p12Bytes.length);
      try (OutputStream out = exchange.getResponseBody()) {
        out.write(p12Bytes);
      }
    });
    this.certServer.start();
    this.certHttpUrl = "http://127.0.0.1:" + this.certServer.getAddress().getPort() + "/cert.p12";
  }

  @AfterClass(alwaysRun = true)
  public void cleanUpCertFixtures() throws Exception {
    if (this.certServer != null) {
      this.certServer.stop(0);
    }
    if (this.tempP12File != null) {
      Files.deleteIfExists(this.tempP12File);
    }
  }

  @Test
  public void testInitSSLContext_classpath() throws Exception {
    WxPayConfig payConfig = new WxPayConfig();
    payConfig.setMchId(TEST_MCH_ID);
    payConfig.setKeyPath(this.tempP12File.toAbsolutePath().toString());
    assertNotNull(payConfig.initSSLContext());
  }

  @Test
  public void testInitSSLContext_http() throws Exception {
    WxPayConfig payConfig = new WxPayConfig();
    payConfig.setMchId(TEST_MCH_ID);
    payConfig.setKeyPath(this.certHttpUrl);
    assertNotNull(payConfig.initSSLContext());
  }

  @Test
  public void testInitSSLContext() throws Exception {
    this.testInitSSLContext_classpath();
    this.testInitSSLContext_http();
  }

  @Test
  @SuppressWarnings("ResultOfMethodCallIgnored")
  public void testHashCode() {
    new WxPayConfig().hashCode();
  }

  @Test
  public void testApiHostUrlPath() {
    WxPayConfig payConfig = new WxPayConfig();
    payConfig.setApiHostUrl("http://10.0.0.1:3128/");
    payConfig.setApiHostUrlPath("api-weixin/");
    assertEquals(payConfig.getApiHostUrl(), "http://10.0.0.1:3128");
    assertEquals(payConfig.getApiHostUrlPath(), "/api-weixin");
    assertEquals(payConfig.getApiHostWithPathPrefix(), "http://10.0.0.1:3128/api-weixin");
  }

  @Test
  public void testInitSSLContext_base64() throws Exception {
    WxPayConfig payConfig = new WxPayConfig();
    payConfig.setMchId(TEST_MCH_ID);
    payConfig.setKeyString(this.base64P12);
    assertNotNull(payConfig.initSSLContext());
  }

  private static byte[] createPkcs12Bytes(char[] password) throws Exception {
    KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
    keyPairGenerator.initialize(2048);
    KeyPair keyPair = keyPairGenerator.generateKeyPair();

    long now = System.currentTimeMillis();
    X500Name subject = new X500Name("CN=wxpay-test");
    X509Certificate certificate = new JcaX509CertificateConverter().getCertificate(
      new JcaX509v3CertificateBuilder(subject, BigInteger.valueOf(now),
        new Date(now - 86400_000L), new Date(now + 86400_000L), subject, keyPair.getPublic())
        .build(new JcaContentSignerBuilder("SHA256withRSA").build(keyPair.getPrivate())));

    KeyStore keyStore = KeyStore.getInstance("PKCS12");
    keyStore.load(null, null);
    keyStore.setKeyEntry("wxpay-test", keyPair.getPrivate(), password, new Certificate[]{certificate});
    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      keyStore.store(out, password);
      return out.toByteArray();
    }
  }
}
