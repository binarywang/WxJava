package me.chanjar.weixin.aispeech.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;
import me.chanjar.weixin.aispeech.api.WxAispeechDialogService;
import me.chanjar.weixin.aispeech.bean.dialog.AsyncTaskResult;
import me.chanjar.weixin.aispeech.bean.dialog.BotIntent;
import me.chanjar.weixin.aispeech.bean.dialog.DialogQueryRequest;
import me.chanjar.weixin.aispeech.bean.dialog.DialogResult;
import me.chanjar.weixin.aispeech.bean.dialog.PublishProgress;
import me.chanjar.weixin.aispeech.config.impl.WxAispeechDefaultConfigImpl;
import me.chanjar.weixin.aispeech.util.WxAispeechSignUtil;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * 微信智能对话服务（{@link WxAispeechDialogServiceImpl}）离线单元测试.
 */
public class WxAispeechDialogServiceImplTest {
  private static final String TOKEN = "test-dialog-token";
  private static final String APPID = "test-dialog-appid";
  private static final String AES_KEY = Base64.getEncoder().withoutPadding().encodeToString(new byte[32]);

  private HttpServer server;
  private WxAispeechServiceImpl service;
  private WxAispeechDialogService dialogService;
  private WxAispeechDefaultConfigImpl config;
  private volatile int responseStatus;
  private volatile String responseBody;
  private final AtomicReference<CapturedHttp> captured = new AtomicReference<>();

  @BeforeMethod
  public void setUp() throws Exception {
    responseStatus = 200;
    responseBody = "{\"code\":0,\"msg\":\"success\",\"request_id\":\"req-1\",\"data\":{}}";
    captured.set(null);
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      try {
        String body = IOUtils.toString(exchange.getRequestBody(), StandardCharsets.UTF_8);
        captured.set(new CapturedHttp(
          exchange.getRequestMethod(),
          exchange.getRequestURI().getRawPath(),
          exchange.getRequestHeaders().getFirst("X-APPID"),
          exchange.getRequestHeaders().getFirst("X-OPENAI-TOKEN"),
          exchange.getRequestHeaders().getFirst("timestamp"),
          exchange.getRequestHeaders().getFirst("nonce"),
          exchange.getRequestHeaders().getFirst("sign"),
          body));
        byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(responseStatus, bytes.length);
        exchange.getResponseBody().write(bytes);
      } finally {
        exchange.close();
      }
    });
    server.start();

    config = new WxAispeechDefaultConfigImpl();
    config.setAppid(APPID);
    config.setToken(TOKEN);
    config.setAesKey(AES_KEY);
    config.setDialogApiBaseUrl("http://127.0.0.1:" + server.getAddress().getPort());
    service = new WxAispeechServiceHttpClientImpl();
    service.setConfigStorage(config);
    dialogService = service.getDialogService();
  }

  @AfterMethod(alwaysRun = true)
  public void tearDown() {
    if (server != null) {
      server.stop(0);
    }
  }

  @Test
  public void testGetAccessTokenAndErrorHandling() throws Exception {
    responseBody = "{\"code\":0,\"data\":{\"access_token\":\"open-tok-001\"},\"msg\":\"success\",\"request_id\":\"req-tok\"}";
    String token = dialogService.getAccessToken(null, "admin_01");
    assertEquals(token, "open-tok-001");
    assertEquals(config.getOpenAiToken(), "open-tok-001");

    CapturedHttp http = captured.get();
    assertEquals(http.method, "POST");
    assertEquals(http.path, "/v2/token");
    assertEquals(http.xAppid, APPID);
    assertNull(http.openToken);
    assertEquals(http.sign, WxAispeechSignUtil.calcDialogSign(
      TOKEN, Long.parseLong(http.timestamp), http.nonce, http.body));
    JsonObject reqJson = JsonParser.parseString(http.body).getAsJsonObject();
    assertEquals(reqJson.get("account").getAsString(), "admin_01");

    // 响应缺少 access_token 应抛出受控异常而非 NPE
    responseBody = "{\"code\":0,\"data\":{},\"msg\":\"success\"}";
    WxErrorException missingTokenErr = expectThrows(WxErrorException.class,
      () -> dialogService.getAccessToken(APPID, null));
    assertTrue(missingTokenErr.getMessage().contains("access_token"));

    // HTTP 非 2xx 时异常消息不包含敏感回显
    responseStatus = 500;
    responseBody = "{\"secret_echo\":\"" + TOKEN + "\"}";
    WxErrorException httpErr = expectThrows(WxErrorException.class,
      () -> dialogService.getAccessToken(APPID, null));
    assertEquals(httpErr.getError().getErrorCode(), 500);
    assertFalse(httpErr.getMessage().contains(TOKEN));
  }

  @Test
  public void testImportPublishProgressAndAsyncFetch() throws Exception {
    config.setOpenAiToken("open-tok-002");

    // 1. 简单问答导入（含 answer_mode 与 disable_rec）
    responseBody = "{\"code\":0,\"data\":{\"task_id\":\"task-import-1\"},\"msg\":\"\",\"request_id\":\"req-imp\"}";
    BotIntent intent = new BotIntent();
    intent.setSkill("售前咨询");
    intent.setIntent("查询营业时间");
    intent.setDisable(false);
    intent.setQuestions(Arrays.asList("几点开门", "营业时间"));
    intent.setAnswers(Arrays.asList("9:00-18:00", "工作日 9:00-18:00"));
    intent.setAnswerMode(1);
    intent.setDisableRec(true);
    String importTaskId = dialogService.importBotJson(0, Collections.singletonList(intent));
    assertEquals(importTaskId, "task-import-1");
    CapturedHttp impHttp = captured.get();
    assertEquals(impHttp.path, "/v2/bot/import/json");
    assertEquals(impHttp.openToken, "open-tok-002");
    JsonObject impJson = JsonParser.parseString(impHttp.body).getAsJsonObject();
    assertEquals(impJson.get("mode").getAsInt(), 0);
    JsonObject firstIntent = impJson.getAsJsonArray("data").get(0).getAsJsonObject();
    assertEquals(firstIntent.get("answer_mode").getAsInt(), 1);
    assertTrue(firstIntent.get("disable_rec").getAsBoolean());

    // 2. 发布接口：优先返回 data.task_id，缺失时向后兼容回退 request_id
    responseBody = "{\"code\":0,\"data\":{\"task_id\":\"task-pub-1\"},\"msg\":\"success\",\"request_id\":\"req-pub\"}";
    assertEquals(dialogService.publishBot(), "task-pub-1");
    assertEquals(captured.get().path, "/v2/bot/publish");

    responseBody = "{\"code\":0,\"data\":{},\"msg\":\"success\",\"request_id\":\"req-pub-fallback\"}";
    assertEquals(dialogService.publishBot(), "req-pub-fallback");

    // 3. 发布进度查询
    responseBody = "{\"code\":0,\"data\":{\"end_time\":\"2026-12-31 10:00:00\",\"progress\":100,\"status\":1},\"msg\":\"success\"}";
    PublishProgress progress = dialogService.getPublishProgress("online");
    assertEquals(progress.getProgress(), Integer.valueOf(100));
    assertEquals(progress.getStatus(), Integer.valueOf(1));
    assertEquals(progress.getEndTime(), "2026-12-31 10:00:00");

    // 4. 异步任务进度查询（验证下划线字段反序列化与 success_skill_info 列表映射）
    responseBody = "{\"code\":0,\"data\":{\"state\":2,\"msg\":\"\",\"progress\":100,\"start\":1711088873,\"end\":1711088874,"
      + "\"total_count\":10,\"success_count\":9,\"fail_count\":1,\"replace_count\":2,\"success_upload_count\":7,"
      + "\"url\":\"\",\"success_skill_info\":[{\"id\":2098207,\"name\":\"AAA\",\"intents\":[{\"id\":47147532,\"name\":\"BBC\"}]}]},"
      + "\"msg\":\"success\",\"request_id\":\"req-fetch\"}";
    AsyncTaskResult taskResult = dialogService.queryAsyncTask("task-import-1");
    assertEquals(taskResult.getState(), Integer.valueOf(2));
    assertEquals(taskResult.getTotalCount(), Integer.valueOf(10));
    assertEquals(taskResult.getSuccessCount(), Integer.valueOf(9));
    assertEquals(taskResult.getFailCount(), Integer.valueOf(1));
    assertEquals(taskResult.getReplaceCount(), Integer.valueOf(2));
    assertEquals(taskResult.getSuccessUploadCount(), Integer.valueOf(7));
    assertNotNull(taskResult.getSuccessSkillInfoList());
    assertEquals(taskResult.getSuccessSkillInfoList().get(0).getName(), "AAA");
    assertEquals(taskResult.getSuccessSkillInfoList().get(0).getIntents().get(0).getName(), "BBC");
  }

  @Test
  public void testEncryptedDialogQueryAndToStringSanitization() throws Exception {
    config.setOpenAiToken("open-tok-003");
    String plainResponse = "{\"code\":0,\"msg\":\"success\",\"request_id\":\"req-q\","
      + "\"data\":{\"answer\":\"{\\\"image\\\":{\\\"url\\\":\\\"https://example.org/a.jpg\\\"}}\","
      + "\"answer_type\":\"image\",\"skill_name\":\"客服\",\"intent_name\":\"图片回复\","
      + "\"msg_id\":\"m1\",\"status\":\"GENERAL_FAQ\","
      + "\"slots\":[{\"name\":\"城市\",\"value\":\"北京\",\"norm\":\"北京市\"}]}}";
    responseBody = WxAispeechSignUtil.encryptAesCbcToBase64(plainResponse, AES_KEY);

    DialogQueryRequest request = new DialogQueryRequest();
    request.setQuery("查一下敏感问题");
    request.setEnv("online");
    request.setFirstPrioritySkills(Collections.singletonList("客服"));
    request.setUserName("敏感昵称");
    request.setAvatar("https://example.org/user-avatar.png");
    request.setUserid("user_sensitive_id");

    // 脱敏检查：请求与结果 Bean toString() 均不泄露用户隐私与消息明文
    String reqToString = request.toString();
    assertFalse(reqToString.contains("查一下敏感问题"));
    assertFalse(reqToString.contains("敏感昵称"));
    assertFalse(reqToString.contains("user-avatar.png"));
    assertFalse(reqToString.contains("user_sensitive_id"));

    DialogResult result = dialogService.query(request);
    CapturedHttp http = captured.get();
    assertEquals(http.path, "/v2/bot/query");
    assertFalse(http.body.contains("查一下敏感问题"));
    String decryptedReqBody = WxAispeechSignUtil.decryptAesCbcFromBase64(http.body, AES_KEY);
    assertTrue(decryptedReqBody.contains("查一下敏感问题"));

    assertEquals(result.getSkillName(), "客服");
    assertEquals(result.getIntentName(), "图片回复");
    assertEquals(result.getStatus(), "GENERAL_FAQ");
    assertNotNull(result.getRawAnswer());
    assertEquals(result.getRawAnswer().getAsJsonObject().getAsJsonObject("image").get("url").getAsString(),
      "https://example.org/a.jpg");
    assertFalse(result.toString().contains("https://example.org/a.jpg"));
    assertFalse(result.toString().contains("北京市"));
  }

  @Test
  public void testValidationErrors() {
    expectThrows(WxErrorException.class, () -> dialogService.query(null));
    expectThrows(WxErrorException.class, () -> dialogService.queryAsyncTask(" "));

    WxAispeechServiceImpl unconfigured = new WxAispeechServiceHttpClientImpl();
    expectThrows(WxErrorException.class, () -> unconfigured.getDialogService().publishBot());
  }

  private static class CapturedHttp {
    private final String method;
    private final String path;
    private final String xAppid;
    private final String openToken;
    private final String timestamp;
    private final String nonce;
    private final String sign;
    private final String body;

    private CapturedHttp(String method, String path, String xAppid, String openToken,
                         String timestamp, String nonce, String sign, String body) {
      this.method = method;
      this.path = path;
      this.xAppid = xAppid;
      this.openToken = openToken;
      this.timestamp = timestamp;
      this.nonce = nonce;
      this.sign = sign;
      this.body = body;
    }
  }
}
