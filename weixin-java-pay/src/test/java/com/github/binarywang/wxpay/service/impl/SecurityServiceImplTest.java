package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.notify.SecurityEchoNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.security.SecurityEchoRequest;
import com.github.binarywang.wxpay.bean.security.SecurityEchoResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.http.Header;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

/**
 * 微信支付公钥/签名验签与加解密自测（POST /v3/security/echo 及回调）单元测试.
 */
public class SecurityServiceImplTest {
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_0123456789ABCDEF";
  private static final String API_V3_KEY = "0123456789abcdef0123456789abcdef";

  @Test
  public void echoEncryptsRequestWithWechatPayPublicKeyAndDecryptsResponseWithMerchantKey() throws Exception {
    KeyPair merchantPair = generateRsaKeyPair();
    KeyPair wechatPayPair = generateRsaKeyPair();

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> capturedMethod = new AtomicReference<>();
      AtomicReference<String> capturedUri = new AtomicReference<>();
      AtomicReference<String> capturedSerial = new AtomicReference<>();
      AtomicReference<String> capturedBody = new AtomicReference<>();

      WxPayConfig config = new WxPayConfig();
      config.setPublicKeyId(PUBLIC_KEY_ID);
      config.setPrivateKey(merchantPair.getPrivate());
      config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
      config.setApiV3HttpClient(new CloseableHttpClient() {
        @Override
        protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
          capturedMethod.set(request.getRequestLine().getMethod());
          capturedUri.set(request.getRequestLine().getUri());
          Header serialHeader = request.getFirstHeader("Wechatpay-Serial");
          capturedSerial.set(serialHeader == null ? null : serialHeader.getValue());
          if (request instanceof HttpEntityEnclosingRequest) {
            capturedBody.set(EntityUtils.toString(((HttpEntityEnclosingRequest) request).getEntity(), StandardCharsets.UTF_8));
          }
          try {
            JsonObject reqJson = new JsonParser().parse(capturedBody.get()).getAsJsonObject();
            String cipherFromClient = reqJson.get("encrypted_echo_message").getAsString();
            // 验证客户端用微信支付公钥加密的内容可由微信支付私钥解密
            String decryptedByServer = RsaCryptoUtil.decryptOAEP(cipherFromClient, wechatPayPair.getPrivate());
            assertEquals(decryptedByServer, "secret-payload");

            // 服务端用商户公钥加密回显字段返回
            String encryptedForMerchant = encryptOaepWithPublicKey("secret-payload", merchantPair.getPublic());
            JsonObject resp = new JsonObject();
            resp.addProperty("echo_message", reqJson.get("echo_message").getAsString());
            resp.addProperty("encrypted_echo_message", encryptedForMerchant);
            return new JsonResponse(200, resp.toString());
          } catch (Exception e) {
            throw new IOException(e);
          }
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

      SecurityEchoRequest request = SecurityEchoRequest.newBuilder()
        .notifyUrl("https://example.com/wxpay/echo-notify")
        .echoMessage("hello")
        .encryptedEchoMessage("secret-payload")
        .build();
      SecurityEchoResult result = service.getSecurityService().echo(request);

      assertEquals(capturedMethod.get(), "POST");
      assertEquals(capturedUri.get(), "https://api.mch.weixin.qq.com/v3/security/echo");
      assertEquals(capturedSerial.get(), PUBLIC_KEY_ID);
      assertEquals(result.getEchoMessage(), "hello");
      assertEquals(result.getEncryptedEchoMessage(), "secret-payload");
      // 原请求对象中的明文未被覆盖修改
      assertEquals(request.getEncryptedEchoMessage(), "secret-payload");
      // toString() 不得泄露回显敏感字段
      assertFalse(request.toString().contains("secret-payload"));
      assertFalse(result.toString().contains("secret-payload"));
    }
  }

  @Test
  public void echoWithoutEncryptedFieldWorks() throws Exception {
    KeyPair wechatPayPair = generateRsaKeyPair();
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId(PUBLIC_KEY_ID);
    config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        String body = EntityUtils.toString(((HttpEntityEnclosingRequest) request).getEntity(), StandardCharsets.UTF_8);
        JsonObject reqJson = new JsonParser().parse(body).getAsJsonObject();
        assertFalse(reqJson.has("encrypted_echo_message"));
        assertFalse(reqJson.has("notify_url"));
        JsonObject resp = new JsonObject();
        resp.addProperty("echo_message", reqJson.get("echo_message").getAsString());
        return new JsonResponse(200, resp.toString());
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

    SecurityEchoResult result = service.getSecurityService().echo(
      SecurityEchoRequest.newBuilder().echoMessage("plain-only").build());
    assertEquals(result.getEchoMessage(), "plain-only");
    assertNull(result.getEncryptedEchoMessage());
  }

  @Test
  public void parseEchoNotifyVerifiesSignatureAndDecryptsSecretField() throws Exception {
    KeyPair merchantPair = generateRsaKeyPair();
    KeyPair wechatPayPair = generateRsaKeyPair();

    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setApiV3Key(API_V3_KEY);
    config.setPrivateKey(merchantPair.getPrivate());
    config.setPublicKeyId(PUBLIC_KEY_ID);
    config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
    service.setConfig(config);

    String encryptedEcho = encryptOaepWithPublicKey("callback-secret", merchantPair.getPublic());
    JsonObject plainResource = new JsonObject();
    plainResource.addProperty("echo_message", "hello world");
    plainResource.addProperty("encrypt_echo_message", encryptedEcho);

    String nonce = "123456789012";
    String associatedData = "security";
    String ciphertext = encryptAesGcm(plainResource.toString(), associatedData, nonce, API_V3_KEY);

    JsonObject resource = new JsonObject();
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", ciphertext);
    resource.addProperty("nonce", nonce);
    resource.addProperty("associated_data", associatedData);
    resource.addProperty("original_type", "security");

    JsonObject notify = new JsonObject();
    notify.addProperty("id", "EV-2018022511223320873");
    notify.addProperty("create_time", "2025-05-20T13:29:35+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", "SECURITY_ECHO.SUCCESS");
    notify.addProperty("summary", "回调通知成功");
    notify.add("resource", resource);
    String notifyBody = notify.toString();

    String timestamp = "1747718975";
    String signNonce = "nonce-123";
    String signMessage = timestamp + "\n" + signNonce + "\n" + notifyBody + "\n";
    Signature sig = Signature.getInstance("SHA256withRSA");
    sig.initSign(wechatPayPair.getPrivate());
    sig.update(signMessage.getBytes(StandardCharsets.UTF_8));
    String signature = Base64.getEncoder().encodeToString(sig.sign());

    SignatureHeader header = SignatureHeader.builder()
      .serial(PUBLIC_KEY_ID)
      .timeStamp(timestamp)
      .nonce(signNonce)
      .signature(signature)
      .build();

    SecurityEchoNotifyResult parsed = service.getSecurityService().parseEchoNotifyResult(notifyBody, header);
    assertEquals(parsed.getRawData().getEventType(), "SECURITY_ECHO.SUCCESS");
    assertEquals(parsed.getResult().getEchoMessage(), "hello world");
    assertEquals(parsed.getResult().getEncryptEchoMessage(), "callback-secret");
    // toString() 不得泄露回调解密后的敏感回显字段
    assertFalse(parsed.toString().contains("callback-secret"));
    assertFalse(parsed.getResult().toString().contains("callback-secret"));
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void joddClientRejectsSecurityService() {
    new WxPayServiceJoddHttpImpl().getSecurityService();
  }

  @Test
  public void parseEchoNotifyWithNullHeaderLazyLoadsPrivateKeyFromStringAndPath() throws Exception {
    KeyPair merchantPair = generateRsaKeyPair();
    KeyPair wechatPayPair = generateRsaKeyPair();

    String encryptedEcho = encryptOaepWithPublicKey("lazy-secret", merchantPair.getPublic());
    JsonObject plainResource = new JsonObject();
    plainResource.addProperty("echo_message", "hello lazy");
    plainResource.addProperty("encrypt_echo_message", encryptedEcho);

    String nonce = "123456789012";
    String associatedData = "security";
    String ciphertext = encryptAesGcm(plainResource.toString(), associatedData, nonce, API_V3_KEY);

    JsonObject resource = new JsonObject();
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", ciphertext);
    resource.addProperty("nonce", nonce);
    resource.addProperty("associated_data", associatedData);
    resource.addProperty("original_type", "security");

    JsonObject notify = new JsonObject();
    notify.addProperty("id", "EV-LAZY-001");
    notify.addProperty("create_time", "2025-05-20T13:29:35+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", "SECURITY_ECHO.SUCCESS");
    notify.addProperty("summary", "回调通知成功");
    notify.add("resource", resource);
    String notifyBody = notify.toString();

    String privateKeyPem = toPem("PRIVATE KEY", merchantPair.getPrivate().getEncoded());
    String publicKeyPem = toPem("PUBLIC KEY", wechatPayPair.getPublic().getEncoded());

    // 场景1：仅配置 privateKeyString 且未配置公钥/verifier，privateKey 初始为 null
    WxPayService stringService = new WxPayServiceApacheHttpImpl();
    WxPayConfig stringConfig = new WxPayConfig();
    stringConfig.setApiV3Key(API_V3_KEY);
    stringConfig.setPrivateKeyString(privateKeyPem);
    stringService.setConfig(stringConfig);
    assertNull(stringConfig.getPrivateKey());

    SecurityEchoNotifyResult fromString = stringService.getSecurityService().parseEchoNotifyResult(notifyBody, null);
    assertEquals(fromString.getResult().getEchoMessage(), "hello lazy");
    assertEquals(fromString.getResult().getEncryptEchoMessage(), "lazy-secret");
    assertNotNull(stringConfig.getPrivateKey());

    // 场景2：配置 privateKeyPath 与完整公钥参数（初始 privateKey 与 verifier 均为 null），通过 getVerifier() 触发懒加载
    Path tempKeyFile = Files.createTempFile("wxpay-test-key-", ".pem");
    try {
      Files.write(tempKeyFile, privateKeyPem.getBytes(StandardCharsets.UTF_8));
      WxPayService pathService = new WxPayServiceApacheHttpImpl();
      WxPayConfig pathConfig = new WxPayConfig();
      pathConfig.setMchId("1900000001");
      pathConfig.setApiV3Key(API_V3_KEY);
      pathConfig.setPublicKeyId(PUBLIC_KEY_ID);
      pathConfig.setPublicKeyString(publicKeyPem);
      pathConfig.setPrivateKeyPath(tempKeyFile.toAbsolutePath().toString());
      pathService.setConfig(pathConfig);
      assertNull(pathConfig.getPrivateKey());

      SecurityEchoNotifyResult fromPath = pathService.getSecurityService().parseEchoNotifyResult(notifyBody, null);
      assertEquals(fromPath.getResult().getEchoMessage(), "hello lazy");
      assertEquals(fromPath.getResult().getEncryptEchoMessage(), "lazy-secret");
      assertNotNull(pathConfig.getPrivateKey());
    } finally {
      Files.deleteIfExists(tempKeyFile);
    }
  }

  @Test
  public void rejectsMissingEchoMessageOrMissingVerifier() {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    service.setConfig(new WxPayConfig());
    try {
      service.getSecurityService().echo(new SecurityEchoRequest());
      fail("缺少 echoMessage 应抛出异常");
    } catch (WxPayException expected) {
      assertNotNull(expected.getMessage());
    }
    try {
      service.getSecurityService().echo(
        SecurityEchoRequest.newBuilder().echoMessage("hi").encryptedEchoMessage("secret").build());
      fail("缺少 verifier 应抛出异常");
    } catch (WxPayException expected) {
      assertNotNull(expected.getMessage());
    }
  }

  private static KeyPair generateRsaKeyPair() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    return generator.generateKeyPair();
  }

  private static String toPem(String type, byte[] derBytes) {
    String base64 = Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(derBytes);
    return "-----BEGIN " + type + "-----\n" + base64 + "\n-----END " + type + "-----\n";
  }

  private static String encryptOaepWithPublicKey(String plain, PublicKey publicKey) throws Exception {
    Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-1AndMGF1Padding");
    cipher.init(Cipher.ENCRYPT_MODE, publicKey);
    return Base64.getEncoder().encodeToString(cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8)));
  }

  private static String encryptAesGcm(String plaintext, String associatedData, String nonce, String key) throws Exception {
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
    GCMParameterSpec spec = new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8));
    cipher.init(Cipher.ENCRYPT_MODE, keySpec, spec);
    cipher.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
    return Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8)));
  }

  private static class JsonResponse extends BasicHttpResponse implements CloseableHttpResponse {
    JsonResponse(int statusCode, String json) {
      super(new ProtocolVersion("HTTP", 1, 1), statusCode, "OK");
      setEntity(new StringEntity(json, StandardCharsets.UTF_8));
      setHeader("Content-Type", "application/json; charset=UTF-8");
    }

    @Override
    public void close() {
    }
  }
}
