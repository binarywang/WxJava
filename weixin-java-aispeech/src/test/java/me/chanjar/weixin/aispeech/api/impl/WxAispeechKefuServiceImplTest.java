package me.chanjar.weixin.aispeech.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import java.io.StringReader;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.parsers.DocumentBuilderFactory;
import me.chanjar.weixin.aispeech.api.WxAispeechKefuService;
import me.chanjar.weixin.aispeech.bean.kefu.KefuReceiveMessage;
import me.chanjar.weixin.aispeech.bean.kefu.KefuResult;
import me.chanjar.weixin.aispeech.bean.kefu.KefuSendMessageRequest;
import me.chanjar.weixin.aispeech.bean.kefu.KefuSendMessageResult;
import me.chanjar.weixin.aispeech.bean.kefu.KefuStateResult;
import me.chanjar.weixin.aispeech.config.impl.WxAispeechDefaultConfigImpl;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.crypto.WxCryptUtil;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

public class WxAispeechKefuServiceImplTest {
  private static final byte[] KEY = new byte[32];
  private static final String TOKEN = "test-token";
  private static final String PLATFORM_APPID = "test-platform-appid";
  private static final String ACCOUNT_APPID = "test-account-appid";
  private static final String OPENID = "test-openid";

  private HttpServer server;
  private WxAispeechKefuService kefuService;
  private WxAispeechDefaultConfigImpl config;
  private volatile int responseStatus;
  private volatile String responseBody;
  private volatile CapturedRequest captured;

  @BeforeMethod
  public void startServer() throws Exception {
    responseStatus = 200;
    responseBody = "{\"errcode\":0}";
    captured = null;
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      try {
        captured = new CapturedRequest(exchange.getRequestMethod(), exchange.getRequestURI().getRawPath(),
          exchange.getRequestHeaders().getFirst("Content-Type"), exchange.getRequestHeaders().getFirst("sign"),
          IOUtils.toString(exchange.getRequestBody(), StandardCharsets.UTF_8));
        byte[] response = responseBody.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(responseStatus, response.length);
        exchange.getResponseBody().write(response);
      } finally {
        exchange.close();
      }
    });
    server.start();

    config = new WxAispeechDefaultConfigImpl();
    assertEquals(config.getKefuApiBaseUrl(), "https://chatbot.weixin.qq.com");
    config.setKefuApiBaseUrl("http://127.0.0.1:" + server.getAddress().getPort() + "/");
    config.setAppid(PLATFORM_APPID);
    config.setToken(TOKEN);
    config.setAesKey(Base64.getEncoder().withoutPadding().encodeToString(KEY));
    WxAispeechServiceImpl service = new WxAispeechServiceHttpClientImpl();
    service.setConfigStorage(config);
    kefuService = service.getKefuService();
    assertSame(service.getKefuService(), kefuService);
  }

  @AfterMethod(alwaysRun = true)
  public void stopServer() {
    if (server != null) {
      server.stop(0);
    }
  }

  @Test
  public void shouldSendEncryptedMessageWithAllFields() throws Exception {
    responseBody = "{\"errcode\":0,\"msg\":\"成功\"}";
    KefuSendMessageRequest request = new KefuSendMessageRequest();
    request.setAppid(ACCOUNT_APPID);
    request.setOpenid(OPENID);
    request.setMsg("您好 <a href=\"https://example.org/?a=1&b=2\">链接</a> ]]>");
    request.setChannel(0);
    request.setEvent("waiterEnter");
    request.setKefuName("客服昵称");
    request.setKefuAvatar("https://example.org/avatar.png");
    request.setAnswerNodeName("人工支持");

    KefuSendMessageResult result = kefuService.sendMessage(request);

    assertEquals(result.getErrCode(), Integer.valueOf(0));
    assertEquals(result.getMsg().getAsString(), "成功");
    Element xml = verifyRequest("/openapi/sendmsg/" + TOKEN);
    assertEquals(value(xml, "appid"), ACCOUNT_APPID);
    assertEquals(value(xml, "openid"), OPENID);
    assertEquals(value(xml, "msg"), request.getMsg());
    assertEquals(value(xml, "channel"), "0");
    assertEquals(value(xml, "event"), "waiterEnter");
    assertEquals(value(xml, "kefuname"), "客服昵称");
    assertEquals(value(xml, "kefuavatar"), "https://example.org/avatar.png");
    assertEquals(value(xml, "ans_node_name"), "人工支持");
    assertFalse(request.toString().contains(OPENID));
  }

  @Test
  public void shouldSupportRichTextAndOmitOptionalFields() throws Exception {
    responseBody = "{\"code\":0,\"msg\":[\"成功\"]}";
    config.setToken("test/token?value");
    KefuSendMessageRequest request = new KefuSendMessageRequest();
    request.setOpenid(OPENID);
    request.setChannel(7);
    request.setMsg("{\"multimsg\":[\"您好\",{\"image\":{\"media_id\":\"test-image\"}}]}");

    KefuSendMessageResult result = kefuService.sendMessage(request);
    Element xml = verifyRequest("/openapi/sendmsg/test%2Ftoken%3Fvalue");
    String firstBody = captured.body;
    kefuService.sendMessage(request);

    assertEquals(result.getMsg().getAsJsonArray().get(0).getAsString(), "成功");
    assertEquals(xml.getElementsByTagName("appid").getLength(), 0);
    assertEquals(xml.getElementsByTagName("event").getLength(), 0);
    assertEquals(value(xml, "msg"), request.getMsg());
    assertNotEquals(captured.body, firstBody);
  }

  @Test
  public void shouldGetDefaultAndDetailedState() throws Exception {
    responseBody = "{\"errcode\":0,\"kefustate\":\"off\"}";
    KefuStateResult simpleResult = kefuService.getState(ACCOUNT_APPID, OPENID, null);
    Element simpleXml = verifyRequest("/openapi/kefustate/get/" + TOKEN);
    assertEquals(value(simpleXml, "appid"), ACCOUNT_APPID);
    assertEquals(value(simpleXml, "openid"), OPENID);
    assertEquals(simpleXml.getElementsByTagName("type").getLength(), 0);
    assertEquals(simpleResult.getKefuState(), "off");
    assertNull(simpleResult.getStatus());

    responseBody = "{\"errcode\":0,\"kefustate\":\"on\",\"status\":\"personserving\"}";
    KefuStateResult detailedResult = kefuService.getState(ACCOUNT_APPID, OPENID, "all");
    Element detailedXml = verifyRequest("/openapi/kefustate/get/" + TOKEN);
    assertEquals(value(detailedXml, "type"), "all");
    assertEquals(detailedResult.getKefuState(), "on");
    assertEquals(detailedResult.getStatus(), "personserving");
  }

  @Test
  public void shouldChangeStateWithDocumentedParameter() throws Exception {
    responseBody = "{\"errcode\":0,\"errmsg\":\"\"}";
    KefuResult result = kefuService.changeState(ACCOUNT_APPID, OPENID, "needperson");

    assertEquals(result.getErrCode(), Integer.valueOf(0));
    assertEquals(result.getErrMsg(), "");
    Element xml = verifyRequest("/openapi/kefustate/change/" + TOKEN);
    assertEquals(value(xml, "appid"), ACCOUNT_APPID);
    assertEquals(value(xml, "openid"), OPENID);
    assertEquals(value(xml, "kefustate"), "needperson");
  }

  @Test
  public void shouldKeepSensitiveResponseDataOutOfErrors() {
    responseBody = "{\"errcode\":1001,\"errmsg\":\"test-token test-openid\"}";
    WxErrorException apiError = expectThrows(WxErrorException.class,
      () -> kefuService.getState(ACCOUNT_APPID, OPENID, "all"));
    assertEquals(apiError.getError().getErrorCode(), 1001);
    assertFalse(apiError.getMessage().contains(TOKEN));
    assertFalse(apiError.getMessage().contains(OPENID));

    responseStatus = 500;
    WxErrorException httpError = expectThrows(WxErrorException.class,
      () -> kefuService.changeState(ACCOUNT_APPID, OPENID, "complete"));
    assertEquals(httpError.getError().getErrorCode(), 500);
    assertFalse(httpError.getMessage().contains(TOKEN));
    assertFalse(httpError.getMessage().contains(OPENID));

    responseStatus = 200;
    responseBody = "\"test-token test-openid\"";
    WxErrorException parseError = expectThrows(WxErrorException.class,
      () -> kefuService.getState(ACCOUNT_APPID, OPENID, "all"));
    assertFalse(parseError.getMessage().contains(TOKEN));
    assertNull(parseError.getCause());
  }

  @Test
  public void shouldRejectInvalidConfigurationBeforePosting() {
    config.setAesKey("invalid-test-key");
    WxErrorException error = expectThrows(WxErrorException.class,
      () -> kefuService.getState(ACCOUNT_APPID, OPENID, "simple"));
    assertTrue(error.getMessage().contains("EncodingAESKey"));
    assertFalse(error.getMessage().contains(config.getAesKey()));
    assertNull(captured);
  }

  @Test
  public void shouldDecryptAndParseReceiveMessageWithSanitizedToString() throws Exception {
    String plainXml = "<xml>"
      + "<userid>user_open_009</userid>"
      + "<appid>" + ACCOUNT_APPID + "</appid>"
      + "<content><msg>人工客服请问在吗</msg></content>"
      + "<event>customerStuffEnter</event>"
      + "<from>0</from>"
      + "<kfstate>1</kfstate>"
      + "<channel>0</channel>"
      + "<assessment>1</assessment>"
      + "<createtime>1711001766</createtime>"
      + "<customerInfo><name>客服小美</name><avatar>https://example.org/kf.png</avatar><openid>kf_open_01</openid></customerInfo>"
      + "</xml>";
    String encrypted = new WxCryptUtil(TOKEN, config.getAesKey(), PLATFORM_APPID).encrypt("nonce01234567890", plainXml);
    JsonObject envelope = new JsonObject();
    envelope.addProperty("encrypted", encrypted);

    KefuReceiveMessage message = kefuService.parseReceiveMessage(envelope.toString());
    assertEquals(message.getUserId(), "user_open_009");
    assertEquals(message.getAppId(), ACCOUNT_APPID);
    assertEquals(message.getContentMsg(), "人工客服请问在吗");
    assertEquals(message.getEvent(), "customerStuffEnter");
    assertEquals(message.getFrom(), Integer.valueOf(0));
    assertEquals(message.getKfState(), Integer.valueOf(1));
    assertEquals(message.getChannel(), Integer.valueOf(0));
    assertEquals(message.getAssessment(), Integer.valueOf(1));
    assertEquals(message.getCreateTime(), Long.valueOf(1711001766L));
    assertEquals(message.getCustomerInfo().getName(), "客服小美");
    assertEquals(message.getCustomerInfo().getOpenid(), "kf_open_01");

    String safeStr = message.toString();
    assertFalse(safeStr.contains("user_open_009"));
    assertFalse(safeStr.contains("人工客服请问在吗"));
    assertFalse(safeStr.contains("客服小美"));
    assertFalse(safeStr.contains("kf_open_01"));
    assertFalse(safeStr.contains("kf.png"));
  }

  private Element verifyRequest(String expectedPath) throws Exception {
    CapturedRequest request = captured;
    assertEquals(request.method, "POST");
    assertEquals(request.path, expectedPath);
    assertTrue(request.contentType.startsWith("application/json"));
    assertNull(request.signature);
    assertFalse(request.body.contains(OPENID));
    JsonObject envelope = JsonParser.parseString(request.body).getAsJsonObject();
    assertEquals(envelope.size(), 1);

    Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
    cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(KEY, "AES"), new IvParameterSpec(KEY, 0, 16));
    byte[] plaintext = cipher.doFinal(Base64.getDecoder().decode(envelope.get("encrypt").getAsString()));
    ByteBuffer frames = ByteBuffer.wrap(plaintext);
    frames.position(16);
    byte[] xmlBytes = new byte[frames.getInt()];
    frames.get(xmlBytes);
    byte[] appidBytes = new byte[PLATFORM_APPID.length()];
    frames.get(appidBytes);
    assertEquals(new String(appidBytes, StandardCharsets.UTF_8), PLATFORM_APPID);
    assertEquals(plaintext.length % 32, 0);
    int padding = frames.remaining();
    assertTrue(padding > 0 && padding <= 32);
    byte[] expectedPadding = new byte[padding];
    Arrays.fill(expectedPadding, (byte) padding);
    assertEquals(Arrays.copyOfRange(plaintext, frames.position(), plaintext.length), expectedPadding);
    String xml = new String(xmlBytes, StandardCharsets.UTF_8);
    Element root = DocumentBuilderFactory.newInstance().newDocumentBuilder()
      .parse(new InputSource(new StringReader(xml))).getDocumentElement();
    assertEquals(root.getTagName(), "xml");
    return root;
  }

  private static String value(Element root, String name) {
    return root.getElementsByTagName(name).item(0).getTextContent();
  }

  private static class CapturedRequest {
    private final String method;
    private final String path;
    private final String contentType;
    private final String signature;
    private final String body;

    private CapturedRequest(String method, String path, String contentType, String signature, String body) {
      this.method = method;
      this.path = path;
      this.contentType = contentType;
      this.signature = signature;
      this.body = body;
    }
  }
}
