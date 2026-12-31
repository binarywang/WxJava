package me.chanjar.weixin.open.api.impl;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenMpService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.WxOpenAuthorizerAccessToken;
import me.chanjar.weixin.open.bean.WxOpenComponentAccessToken;
import me.chanjar.weixin.open.bean.WxOpenCreateResult;
import me.chanjar.weixin.open.bean.WxOpenGetResult;
import me.chanjar.weixin.open.bean.WxOpenMaCodeTemplate;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizationInfo;
import me.chanjar.weixin.open.bean.result.WxAmpLinkResult;
import me.chanjar.weixin.open.bean.result.WxOpenAuthorizerInfoResult;
import me.chanjar.weixin.open.bean.result.WxOpenAuthorizerListResult;
import me.chanjar.weixin.open.bean.result.WxOpenAuthorizerOptionResult;
import me.chanjar.weixin.open.bean.result.WxOpenQueryAuthResult;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.result.WxOpenThirdpartyJumpDomainResult;
import me.chanjar.weixin.open.bean.result.WxOpenThirdpartyServerDomainResult;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.mockito.ArgumentCaptor;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台核心（令牌、授权管理、账号关联、域名、模板、OpenAPI、OAuth2）深度审计单元测试.
 */
public class WxOpenBatch1CoreAuditTest {
  private static final String COMP_APPID = "wxcomp123";
  private static final String COMP_SECRET = "SECRET_COMP_VALUE";
  private static final String COMP_TICKET = "TICKET_COMP_VALUE";
  private static final String COMP_TOKEN = "COMP_TOKEN_VALUE";
  private static final String AUTH_REFRESH_TOKEN = "AUTH_REFRESH_VALUE";
  private static final String AUTH_ACCESS_TOKEN = "AUTH_ACCESS_VALUE";

  private static final class CapturingOpenService extends WxOpenServiceImpl {
    @SuppressWarnings("unchecked")
    final RequestExecutor<String, String> executor = mock(RequestExecutor.class);

    @Override
    public void initHttp() {
    }

    @Override
    public String get(String url, String queryParam) throws WxErrorException {
      return execute(executor, url, queryParam);
    }

    @Override
    public String post(String url, String postData) throws WxErrorException {
      return execute(executor, url, postData);
    }
  }

  private CapturingOpenService createService() {
    CapturingOpenService service = new CapturingOpenService();
    WxOpenInMemoryConfigStorage config = new WxOpenInMemoryConfigStorage();
    config.setComponentAppId(COMP_APPID);
    config.setComponentAppSecret(COMP_SECRET);
    config.setComponentVerifyTicket(COMP_TICKET);
    config.updateComponentAccessToken(COMP_TOKEN, 7200);
    service.setWxOpenConfigStorage(config);
    return service;
  }

  @Test
  public void testSensitiveEndpointsMatchedAndLogsRedacted() throws Exception {
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.API_START_PUSH_TICKET));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.API_CREATE_PREAUTHCODE_URL));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.API_AUTHORIZER_TOKEN_URL));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.API_GET_AUTHORIZER_INFO_URL));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.API_GET_AUTHORIZER_LIST));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.COMPONENT_CLEAR_QUOTA_URL));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest("https://api.weixin.qq.com/sns/oauth2/access_token?appid=1"));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest("https://api.weixin.qq.com/sns/oauth2/component/access_token?appid=1"));
    assertFalse(WxOpenServiceAbstractImpl.isSensitiveRequest("https://api.weixin.qq.com/cgi-bin/other/normal"));

    try (LogCapture logs = new LogCapture()) {
      CapturingOpenService service = createService();
      when(service.executor.execute(eq(WxOpenComponentService.API_START_PUSH_TICKET), anyString(), eq(WxType.Open)))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
      service.getWxOpenComponentService().startPushTicket();

      when(service.executor.execute(eq(WxOpenComponentService.COMPONENT_CLEAR_QUOTA_URL), anyString(), eq(WxType.Open)))
        .thenThrow(new WxErrorException(new WxError(40001, "invalid secret " + COMP_SECRET)));
      try {
        service.getWxOpenComponentService().clearQuotaV2();
        fail("预期抛出脱敏异常");
      } catch (WxErrorException e) {
        assertEquals(e.getError().getErrorCode(), 40001);
        assertFalse(e.getMessage().contains(COMP_SECRET));
        assertNull(e.getCause());
      }
      logs.assertSafe(COMP_SECRET, COMP_TICKET, COMP_TOKEN, AUTH_REFRESH_TOKEN, AUTH_ACCESS_TOKEN);
    }
  }

  @Test
  public void testClearQuotaV2WithoutAndWithAppId() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenInMemoryConfigStorage config = new WxOpenInMemoryConfigStorage();
    config.setComponentAppId(COMP_APPID);
    config.setComponentAppSecret(COMP_SECRET);
    when(openService.getWxOpenConfigStorage()).thenReturn(config);
    WxOpenComponentServiceImpl component = new WxOpenComponentServiceImpl(openService);

    when(openService.post(eq(WxOpenComponentService.COMPONENT_CLEAR_QUOTA_URL), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxOpenResult selfRes = component.clearQuotaV2();
    assertTrue(selfRes.isSuccess());
    ArgumentCaptor<String> selfBody = ArgumentCaptor.forClass(String.class);
    verify(openService).post(eq(WxOpenComponentService.COMPONENT_CLEAR_QUOTA_URL), selfBody.capture());
    assertFalse(selfBody.getValue().contains("\"appid\""));
    assertTrue(selfBody.getValue().contains("\"appsecret\":\"" + COMP_SECRET + "\""));

    WxOpenResult authRes = component.clearQuotaV2("wxauth123");
    assertTrue(authRes.isSuccess());
    ArgumentCaptor<String> authBody = ArgumentCaptor.forClass(String.class);
    verify(openService, org.mockito.Mockito.times(2))
      .post(eq(WxOpenComponentService.COMPONENT_CLEAR_QUOTA_URL), authBody.capture());
    assertTrue(authBody.getAllValues().get(1).contains("\"appid\":\"wxauth123\""));
  }

  @Test
  public void testTokenAndAuthBeansDeserializationAndSanitization() throws Exception {
    WxOpenComponentAccessToken compToken = WxOpenComponentAccessToken.fromJson(
      "{\"component_access_token\":\"" + COMP_TOKEN + "\",\"expires_in\":7200}");
    assertEquals(compToken.getComponentAccessToken(), COMP_TOKEN);
    assertFalse(compToken.toString().contains(COMP_TOKEN));

    WxOpenAuthorizerAccessToken authToken = WxOpenAuthorizerAccessToken.fromJson(
      "{\"authorizer_access_token\":\"" + AUTH_ACCESS_TOKEN + "\",\"authorizer_refresh_token\":\"" + AUTH_REFRESH_TOKEN + "\",\"expires_in\":7200}");
    assertEquals(authToken.getAuthorizerAccessToken(), AUTH_ACCESS_TOKEN);
    assertFalse(authToken.toString().contains(AUTH_ACCESS_TOKEN));
    assertFalse(authToken.toString().contains(AUTH_REFRESH_TOKEN));

    WxOpenQueryAuthResult queryAuth = WxOpenGsonBuilder.create().fromJson(
      "{\"authorization_info\":{\"authorizer_appid\":\"wxauth1\",\"authorizer_access_token\":\"" + AUTH_ACCESS_TOKEN
        + "\",\"expires_in\":7200,\"authorizer_refresh_token\":\"" + AUTH_REFRESH_TOKEN + "\",\"func_info\":[]}}",
      WxOpenQueryAuthResult.class);
    WxOpenAuthorizationInfo info = queryAuth.getAuthorizationInfo();
    assertEquals(info.getAuthorizerAccessToken(), AUTH_ACCESS_TOKEN);
    assertFalse(info.toString().contains(AUTH_ACCESS_TOKEN));
    assertFalse(info.toString().contains(AUTH_REFRESH_TOKEN));

    String authorizerInfoJson = "{"
      + "\"authorizer_info\":{"
      + "\"nick_name\":\"测试账号\","
      + "\"user_name\":\"gh_sensitive_id\","
      + "\"principal_name\":\"某敏感主体有限公司\","
      + "\"alias\":\"wx_alias_secret\","
      + "\"channels_info\":{\"id\":1},"
      + "\"store_info\":{\"id\":2},"
      + "\"talent_info\":{\"id\":3},"
      + "\"supplier_info\":{\"id\":4},"
      + "\"MiniProgramInfo\":{\"network\":{\"RequestDomain\":[\"https://a.com\"],\"UDPDomain\":[\"udp://u.com\"],\"TCPDomain\":[\"tcp://t.com\"]}}"
      + "},"
      + "\"authorization_info\":{\"authorizer_appid\":\"wxauth1\",\"authorizer_refresh_token\":\"" + AUTH_REFRESH_TOKEN + "\",\"func_info\":[]}"
      + "}";
    WxOpenAuthorizerInfoResult infoResult = WxOpenGsonBuilder.create().fromJson(authorizerInfoJson, WxOpenAuthorizerInfoResult.class);
    assertEquals(infoResult.getAuthorizerInfo().getChannelsInfo().getId(), Integer.valueOf(1));
    assertEquals(infoResult.getAuthorizerInfo().getStoreInfo().getId(), Integer.valueOf(2));
    assertEquals(infoResult.getAuthorizerInfo().getTalentInfo().getId(), Integer.valueOf(3));
    assertEquals(infoResult.getAuthorizerInfo().getSupplierInfo().getId(), Integer.valueOf(4));
    assertEquals(infoResult.getAuthorizerInfo().getMiniProgramInfo().getNetwork().getUdpDomain(), Arrays.asList("udp://u.com"));
    assertEquals(infoResult.getAuthorizerInfo().getMiniProgramInfo().getNetwork().getTcpDomain(), Arrays.asList("tcp://t.com"));
    String infoStr = infoResult.toString();
    assertFalse(infoStr.contains("gh_sensitive_id"));
    assertFalse(infoStr.contains("某敏感主体有限公司"));
    assertFalse(infoStr.contains("wx_alias_secret"));
    assertFalse(infoStr.contains(AUTH_REFRESH_TOKEN));

    WxOpenAuthorizerListResult emptyListResult = WxOpenGsonBuilder.create().fromJson("{}", WxOpenAuthorizerListResult.class);
    assertEquals(emptyListResult.getTotalCount(), 0);
    assertTrue(emptyListResult.getList().isEmpty());

    WxOpenAuthorizerListResult listResult = WxOpenGsonBuilder.create().fromJson(
      "{\"total_count\":1,\"list\":[{\"authorizer_appid\":\"wxauth1\",\"refresh_token\":\"" + AUTH_REFRESH_TOKEN + "\",\"auth_time\":1700000000}]}",
      WxOpenAuthorizerListResult.class);
    assertEquals(listResult.getTotalCount(), 1);
    assertFalse(listResult.toString().contains(AUTH_REFRESH_TOKEN));
    WxOpenAuthorizerListResult deserialized = roundTripSerialize(listResult);
    assertEquals(deserialized.getTotalCount(), 1);
  }

  @Test
  public void testGetAuthorizerAccessTokenKeepsExistingRefreshTokenIfBlankAndSanitizesError() throws Exception {
    try (LogCapture logs = new LogCapture()) {
      CapturingOpenService service = createService();
      WxOpenInMemoryConfigStorage config = (WxOpenInMemoryConfigStorage) service.getWxOpenConfigStorage();
      config.setAuthorizerRefreshToken("wxauth1", AUTH_REFRESH_TOKEN);
      when(service.executor.execute(
        eq(WxOpenComponentService.API_AUTHORIZER_TOKEN_URL + "?component_access_token=" + COMP_TOKEN),
        anyString(), eq(WxType.Open)))
        .thenReturn("{\"authorizer_access_token\":\"" + AUTH_ACCESS_TOKEN + "\",\"expires_in\":7200}");

      String token = service.getWxOpenComponentService().getAuthorizerAccessToken("wxauth1", true);
      assertEquals(token, AUTH_ACCESS_TOKEN);
      assertEquals(config.getAuthorizerRefreshToken("wxauth1"), AUTH_REFRESH_TOKEN);
      logs.assertSafe(COMP_SECRET, COMP_TICKET, COMP_TOKEN, AUTH_REFRESH_TOKEN, AUTH_ACCESS_TOKEN);
    }
  }

  @Test
  public void testThirdpartyDomainAndTemplateContracts() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenInMemoryConfigStorage config = new WxOpenInMemoryConfigStorage();
    config.setComponentAppId(COMP_APPID);
    config.updateComponentAccessToken(COMP_TOKEN, 7200);
    when(openService.getWxOpenConfigStorage()).thenReturn(config);
    WxOpenComponentServiceImpl component = new WxOpenComponentServiceImpl(openService);

    String serverUrl = WxOpenComponentService.API_MODIFY_WXA_SERVER_DOMAIN + "?component_access_token=" + COMP_TOKEN;
    when(openService.post(serverUrl, "{\"action\":\"set\",\"wxa_server_domain\":\"a.com;b.com\",\"is_modify_published_together\":true}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"published_wxa_server_domain\":\"a.com;b.com\",\"testing_wxa_server_domain\":\"a.com;b.com\"}");

    WxOpenThirdpartyServerDomainResult serverResult = component.modifyWxaServerDomain("set", "a.com;b.com", true);
    assertTrue(serverResult.isSuccess());
    assertEquals(serverResult.getPublishedWxaServerDomain(), "a.com;b.com");
    assertEquals(serverResult.getTestingWxaServerDomain(), "a.com;b.com");

    String jumpUrl = WxOpenComponentService.API_MODIFY_WXA_JUMP_DOMAIN + "?component_access_token=" + COMP_TOKEN;
    when(openService.post(jumpUrl, "{\"action\":\"add\",\"wxa_jump_h5_domain\":\"www.qq.com;wx.qq.com\"}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"testing_wxa_jump_h5_domain\":\"www.qq.com;wx.qq.com\"}");
    String rawJumpResp = component.modifyWxaJumpDomain("add", Arrays.asList("www.qq.com", "wx.qq.com"));
    assertTrue(rawJumpResp.contains("testing_wxa_jump_h5_domain"));

    when(openService.post(jumpUrl, "{\"action\":\"set\",\"wxa_jump_h5_domain\":\"wx.qq.com\",\"is_modify_published_together\":false}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"testing_wxa_jump_h5_domain\":\"wx.qq.com\",\"invalid_wxa_jump_h5_domain\":\"bad.qq.com\"}");
    WxOpenThirdpartyJumpDomainResult jumpResult = component.modifyWxaJumpDomainInfo("set", "wx.qq.com", false);
    assertTrue(jumpResult.isSuccess());
    assertEquals(jumpResult.getTestingWxaJumpH5Domain(), "wx.qq.com");
    assertEquals(jumpResult.getInvalidWxaJumpH5Domain(), "bad.qq.com");

    String tplUrl = WxOpenComponentService.GET_TEMPLATE_LIST_URL + "?template_type=1&access_token=" + COMP_TOKEN;
    when(openService.get(tplUrl, null)).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"template_list\":[{\"template_id\":47,\"developer\":\"敏感微信昵称\",\"template_type\":1,"
        + "\"category_list\":[{\"address\":\"pages/index\",\"tag\":\"tag1\",\"first_class\":\"工具\",\"second_class\":\"效率\",\"first_id\":287,\"second_id\":616,\"title\":\"首页\"}]}]}");
    List<WxOpenMaCodeTemplate> templates = component.getTemplateList(1);
    assertEquals(templates.size(), 1);
    assertEquals(templates.get(0).getCategoryList().size(), 1);
    assertEquals(templates.get(0).getCategoryList().get(0).getFirstClass(), "工具");
    assertFalse(templates.get(0).toString().contains("敏感微信昵称"));
  }

  @Test
  public void testAmpLinkAndOpenAccountAndOAuth2() throws Exception {
    String ampJson = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"wxopens\":{\"items\":[{\"status\":1,\"appid\":\"wx123\",\"username\":\"gh_secret\",\"nickname\":\"测试\",\"source\":\"SOURCE_NORMAL\","
      + "\"copy_verify_status\":1,\"email\":\"secret@example.com\",\"func_infos\":[{\"id\":1,\"status\":1,\"name\":\"微信认证\"}]}]}"
      + "}";
    WxAmpLinkResult ampResult = WxOpenGsonBuilder.create().fromJson(ampJson, WxAmpLinkResult.class);
    assertEquals(ampResult.getWxOpen().getItems().get(0).getSource(), "SOURCE_NORMAL");
    assertEquals(ampResult.getWxOpen().getItems().get(0).getCopyVerifyStatus(), Integer.valueOf(1));
    assertEquals(ampResult.getWxOpen().getItems().get(0).getFuncInfo().size(), 1);
    assertFalse(ampResult.toString().contains("secret@example.com"));
    assertFalse(ampResult.toString().contains("gh_secret"));
    assertFalse(ampResult.getWxOpen().getItems().get(0).toString().contains("secret@example.com"));
    assertFalse(ampResult.getWxOpen().getItems().get(0).toString().contains("gh_secret"));
    assertEquals(roundTripSerialize(ampResult).getWxOpen().getItems().get(0).getAppid(), "wx123");

    WxOpenCreateResult createResult = WxOpenCreateResult.fromJson("{\"errcode\":\"0\",\"errmsg\":\"ok\",\"open_appid\":\"wxopen_secret\"}");
    assertFalse(createResult.toString().contains("wxopen_secret"));
    WxOpenGetResult getResult = WxOpenGetResult.fromJson("{\"errcode\":\"0\",\"errmsg\":\"ok\",\"open_appid\":\"wxopen_secret\"}");
    assertFalse(getResult.toString().contains("wxopen_secret"));

    CapturingOpenService openService = createService();
    WxOpenOAuth2ServiceImpl oauth2 = new WxOpenOAuth2ServiceImpl("app+1", "sec+1", openService.getWxOpenConfigStorage()) {
      @Override
      public String get(String url, String queryParam) throws WxErrorException {
        return openService.get(url, queryParam);
      }
    };
    when(openService.executor.execute(anyString(), isNull(), eq(WxType.Open)))
      .thenThrow(new IOException("transport fail sec+1"));
    try {
      oauth2.getAccessToken("code+1");
      fail("预期抛出脱敏异常");
    } catch (RuntimeException e) {
      assertFalse(e.getMessage().contains("sec+1"));
    }

    when(openService.executor.execute(anyString(), isNull(), eq(WxType.Open)))
      .thenReturn("{\"access_token\":\"tok\",\"expires_in\":7200,\"refresh_token\":\"ref\",\"openid\":\"oid\",\"unionid\":\"uid\"}");
    WxOAuth2AccessToken oauth2Token = oauth2.getAccessToken("app+1", "sec+1", "code+1");
    assertEquals(oauth2Token.getAccessToken(), "tok");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetAuthorizerOptionRejectsBlankAppid() throws Exception {
    createService().getWxOpenComponentService().getAuthorizerOption(" ", "voice_recognize");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testWxAmpUnLinkRejectsBlankAppid() throws Exception {
    CapturingOpenService service = createService();
    WxOpenMpService mpService = new WxOpenMpServiceImpl(
      service.getWxOpenComponentService(),
      "wxmp1",
      service.getWxOpenConfigStorage().getWxMpConfigStorage("wxmp1"));
    mpService.wxAmpUnLink(" ");
  }

  @SuppressWarnings("unchecked")
  private static <T> T roundTripSerialize(T obj) throws Exception {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(obj);
    }
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      return (T) ois.readObject();
    }
  }

  private static final class LogCapture implements AutoCloseable {
    private final Logger logger = (Logger) LoggerFactory.getLogger("me.chanjar.weixin");
    private final Level oldLevel = logger.getLevel();
    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

    private LogCapture() {
      logger.setLevel(Level.DEBUG);
      appender.start();
      logger.addAppender(appender);
    }

    private void assertSafe(String... secrets) {
      for (ILoggingEvent event : appender.list) {
        String text = event.getFormattedMessage();
        for (String secret : secrets) {
          assertFalse(text.contains(secret), "日志中泄露了敏感信息: " + text);
        }
        if (event.getThrowableProxy() != null) {
          StringWriter sw = new StringWriter();
          new Throwable(event.getThrowableProxy().getMessage()).printStackTrace(new PrintWriter(sw));
          for (String secret : secrets) {
            assertFalse(sw.toString().contains(secret), "日志异常栈中泄露了敏感信息");
          }
        }
      }
    }

    @Override
    public void close() {
      logger.detachAppender(appender);
      logger.setLevel(oldLevel);
    }
  }
}
