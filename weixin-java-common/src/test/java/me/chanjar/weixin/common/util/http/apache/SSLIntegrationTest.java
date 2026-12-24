package me.chanjar.weixin.common.util.http.apache;

import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Date;

/**
 * 集成测试 - 验证SSL配置可以正常访问本地HTTPS服务
 */
public class SSLIntegrationTest {

  private static final char[] KEY_STORE_PASSWORD = "wxjava".toCharArray();

  private HttpsServer httpsServer;
  private String httpsUrl;

  @BeforeClass
  public void startLocalHttpsServer() throws Exception {
    KeyStore keyStore = createSelfSignedKeyStore();
    KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
    keyManagerFactory.init(keyStore, KEY_STORE_PASSWORD);

    SSLContext sslContext = SSLContext.getInstance("TLS");
    sslContext.init(keyManagerFactory.getKeyManagers(), null, null);

    this.httpsServer = HttpsServer.create(new InetSocketAddress(0), 0);
    this.httpsServer.setHttpsConfigurator(new HttpsConfigurator(sslContext));
    this.httpsServer.createContext("/", exchange -> {
      byte[] body = "ok".getBytes(StandardCharsets.UTF_8);
      exchange.sendResponseHeaders(200, body.length);
      try (OutputStream out = exchange.getResponseBody()) {
        out.write(body);
      }
    });
    this.httpsServer.start();
    this.httpsUrl = "https://localhost:" + this.httpsServer.getAddress().getPort() + "/";
  }

  @AfterClass(alwaysRun = true)
  public void stopLocalHttpsServer() {
    if (this.httpsServer != null) {
      this.httpsServer.stop(0);
    }
  }

  @Test
  public void testHTTPSConnectionWithModernTLS() throws Exception {
    DefaultApacheHttpClientBuilder builder = newApacheBuilder();
    builder.setSkipServerCertificateVerification(true);

    HttpGet httpGet = new HttpGet(this.httpsUrl);
    try (CloseableHttpClient client = builder.build();
         CloseableHttpResponse response = client.execute(httpGet)) {
      Assert.assertNotNull(response, "Should be able to establish HTTPS connection");
      Assert.assertNotNull(response.getStatusLine(), "Should receive a status response");
      Assert.assertEquals(response.getStatusLine().getStatusCode(), 200);
    }
  }

  @Test
  public void testCustomTLSConfiguration() throws Exception {
    DefaultApacheHttpClientBuilder builder = newApacheBuilder();
    builder.setSkipServerCertificateVerification(true);
    builder.supportedProtocols(new String[]{"TLSv1.2", "TLSv1.3"});

    HttpGet httpGet = new HttpGet(this.httpsUrl);
    try (CloseableHttpClient client = builder.build();
         CloseableHttpResponse response = client.execute(httpGet)) {
      Assert.assertNotNull(response, "Should be able to establish HTTPS connection with TLS 1.2/1.3");
      Assert.assertEquals(response.getStatusLine().getStatusCode(), 200);
    }
  }

  private DefaultApacheHttpClientBuilder newApacheBuilder() throws Exception {
    Constructor<DefaultApacheHttpClientBuilder> constructor =
      DefaultApacheHttpClientBuilder.class.getDeclaredConstructor();
    constructor.setAccessible(true);
    return constructor.newInstance();
  }

  private KeyStore createSelfSignedKeyStore() throws Exception {
    KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
    keyPairGenerator.initialize(2048);
    KeyPair keyPair = keyPairGenerator.generateKeyPair();

    long now = System.currentTimeMillis();
    X500Name subject = new X500Name("CN=localhost");
    X509Certificate certificate = new JcaX509CertificateConverter().getCertificate(
      new JcaX509v3CertificateBuilder(subject, BigInteger.valueOf(now),
        new Date(now - 86400_000L), new Date(now + 86400_000L), subject, keyPair.getPublic())
        .build(new JcaContentSignerBuilder("SHA256withRSA").build(keyPair.getPrivate())));

    KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
    keyStore.load(null, null);
    keyStore.setKeyEntry("wxjava-test", keyPair.getPrivate(), KEY_STORE_PASSWORD,
      new Certificate[]{certificate});
    return keyStore;
  }
}
