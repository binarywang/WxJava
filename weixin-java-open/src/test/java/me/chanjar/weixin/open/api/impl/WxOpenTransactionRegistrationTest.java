package me.chanjar.weixin.open.api.impl;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.io.IOException;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.crypto.SHA1;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.bean.message.WxOpenXmlMessage;
import me.chanjar.weixin.open.bean.result.WxOpenRegisterPersonalWeappResult;
import me.chanjar.weixin.open.util.WxOpenCryptUtil;
import org.slf4j.LoggerFactory;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class WxOpenTransactionRegistrationTest {
  private static final String BASE_URI = "https://api.weixin.qq.com/wxa/component/fastregistertransactionweapp";
  private static final String COMPONENT_TOKEN = "test-component-access-token";
  private static final String AUTHORIZER_TOKEN = "test-authorizer-access-token";
  private static final String AUTH_CODE = "test-auth-code";
  private static final String AUTH_URL = "https://mp.weixin.qq.com/test-verification-url";
  private static final String PHONE = "00000000000";
  private static final String OPENID = "test-user-openid";
  private static final String TASKID = "test-task-id";
  private static final String APPID = "test-created-appid";
  private static final String CREATE_BODY = "{\"openid\":\"" + OPENID + "\",\"component_phone\":\"" + PHONE
    + "\",\"new_version\":true}";
  private static final String QUERY_BODY = "{\"taskid\":\"" + TASKID + "\",\"new_version\":true}";

  @Test
  public void createsWithComponentTokenInAccessTokenParameter() throws Exception {
    TestService service = new TestService();
    service.getWxOpenConfigStorage().updateComponentAccessToken(COMPONENT_TOKEN + "+&", 7200);
    String createUri = BASE_URI + "?action=create&access_token=" + COMPONENT_TOKEN + "%2B%26";
    when(service.executor.execute(createUri, CREATE_BODY, WxType.Open))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"OK\",\"taskid\":\"" + TASKID
        + "\",\"authorize_url\":\"" + AUTH_URL + "\",\"status\":0}");

    try (LogCapture logs = new LogCapture()) {
      WxOpenRegisterPersonalWeappResult response = service.getWxOpenComponentService()
        .fastRegisterTransactionWeapp(OPENID, PHONE);

      assertTrue(response.isSuccess());
      assertEquals(response.getTaskid(), TASKID);
      assertEquals(response.getAuthorizeUrl(), AUTH_URL);
      assertEquals(response.getStatus(), Integer.valueOf(0));
      assertSafe(response.toString());
      logs.assertSafe();
    }
    verify(service.executor).execute(createUri, CREATE_BODY, WxType.Open);
  }

  @DataProvider
  public Object[][] taskStates() {
    return new Object[][]{{0, AUTH_URL}, {1, null}, {12, null}, {1001, null}};
  }

  @Test(dataProvider = "taskStates")
  public void queriesTaskStatusIndependentlyOfApiError(int status, String authorizeUrl) throws Exception {
    TestService service = new TestService();
    String queryUri = BASE_URI + "?action=query&access_token=" + COMPONENT_TOKEN;
    String verifyLink = authorizeUrl == null ? "" : ",\"authorize_url\":\"" + authorizeUrl + "\"";
    when(service.executor.execute(queryUri, QUERY_BODY, WxType.Open))
      .thenReturn("{\"errcode\":0,\"taskid\":\"" + TASKID + "\",\"status\":" + status + verifyLink + "}");

    WxOpenRegisterPersonalWeappResult response = service.getWxOpenComponentService()
      .fastRegisterTransactionWeappQuery(TASKID);

    assertTrue(response.isSuccess());
    assertEquals(response.getTaskid(), TASKID);
    assertEquals(response.getStatus(), Integer.valueOf(status));
    assertEquals(response.getAuthorizeUrl(), authorizeUrl);
    verify(service.executor).execute(queryUri, QUERY_BODY, WxType.Open);
  }

  @Test
  public void retriesInvalidTokenOnceAndRedactsFailures() throws Exception {
    TestService service = new TestService();
    String queryUri = BASE_URI + "?action=query&access_token=" + COMPONENT_TOKEN;
    when(service.executor.execute(queryUri, QUERY_BODY, WxType.Open)).thenThrow(wechatError(40014));
    when(service.executor.execute(eq(WxOpenComponentService.API_COMPONENT_TOKEN_URL), anyString(), eq(WxType.Open)))
      .thenReturn("{\"component_access_token\":\"" + COMPONENT_TOKEN + "\",\"expires_in\":7200}");
    try (LogCapture logs = new LogCapture()) {
      WxErrorException error = expectThrows(WxErrorException.class,
        () -> service.getWxOpenComponentService().fastRegisterTransactionWeappQuery(TASKID));
      assertEquals(error.getError().getErrorCode(), 40014);
      assertSafe(error.getMessage());
      assertNull(error.getCause());
      logs.assertSafe();
    }
    verify(service.executor, times(2)).execute(queryUri, QUERY_BODY, WxType.Open);
    verify(service.executor).execute(eq(WxOpenComponentService.API_COMPONENT_TOKEN_URL), anyString(), eq(WxType.Open));
  }

  @Test
  public void distinguishesMissingTaskAndProtectsTransportFailure() throws Exception {
    TestService service = new TestService();
    String queryUri = BASE_URI + "?action=query&access_token=" + COMPONENT_TOKEN;
    when(service.executor.execute(queryUri, QUERY_BODY, WxType.Open)).thenThrow(wechatError(1))
      .thenThrow(new IOException(COMPONENT_TOKEN + TASKID));

    try (LogCapture logs = new LogCapture()) {
      WxErrorException error = expectThrows(WxErrorException.class,
        () -> service.getWxOpenComponentService().fastRegisterTransactionWeappQuery(TASKID));
      assertEquals(error.getError().getErrorCode(), 1);
      assertNull(error.getError().getJson());
      assertSafe(error.getMessage());
      WxRuntimeException transportError = expectThrows(WxRuntimeException.class,
        () -> service.getWxOpenComponentService().fastRegisterTransactionWeappQuery(TASKID));
      assertNull(transportError.getCause());
      assertSafe(transportError.getMessage());
      logs.assertSafe();
    }
  }

  @Test
  public void parsesCallbackTaskAndExchangesSuccessfulAuthorizationCode() throws Exception {
    TestService service = new TestService();
    WxOpenInMemoryConfigStorage config = (WxOpenInMemoryConfigStorage) service.getWxOpenConfigStorage();
    String eventXml = "<xml><InfoType>notify_third_fasteregister</InfoType><appid>" + APPID + "</appid>"
      + "<status>0</status><auth_code>" + AUTH_CODE + "</auth_code><info><taskid>" + TASKID + "</taskid>"
      + "<component_phone>" + PHONE + "</component_phone></info></xml>";
    String timestamp = "1535442403";
    String nonce = "test-nonce";
    String encrypted = new WxOpenCryptUtil(config).encrypt("test-random-0123", eventXml);
    String signature = SHA1.gen(config.getComponentToken(), timestamp, nonce, encrypted);
    String envelope = "<xml><Encrypt><![CDATA[" + encrypted + "]]></Encrypt></xml>";
    String uri = WxOpenComponentService.API_QUERY_AUTH_URL + "?component_access_token=" + COMPONENT_TOKEN;
    String body = "{\"component_appid\":\"test-platform-appid\",\"authorization_code\":\"" + AUTH_CODE + "\"}";
    when(service.executor.execute(uri, body, WxType.Open))
      .thenReturn("{\"authorization_info\":{\"authorizer_appid\":\"" + APPID + "\","
        + "\"authorizer_access_token\":\"" + AUTHORIZER_TOKEN + "\",\"expires_in\":7200}}");

    try (LogCapture logs = new LogCapture()) {
      WxOpenXmlMessage event = WxOpenXmlMessage.fromEncryptedXml(envelope, config, timestamp, nonce, signature);
      assertEquals(event.getInfo().getTaskId(), TASKID);
      assertEquals(event.getSubAppId(), APPID);
      assertEquals(event.getAuthCode(), AUTH_CODE);
      assertEquals(service.getWxOpenComponentService().route(event), "success");
      assertEquals(config.getAuthorizerAccessToken(APPID), AUTHORIZER_TOKEN);

      WxOpenXmlMessage rejected = WxOpenXmlMessage.fromXml(eventXml.replace("<status>0</status>", "<status>1001</status>"));
      assertEquals(rejected.getStatus(), 1001);
      assertEquals(rejected.getInfo().getTaskId(), TASKID);
      assertEquals(service.getWxOpenComponentService().route(rejected), "");
      logs.assertSafe();
    }
    verify(service.executor).execute(uri, body, WxType.Open);
  }

  private static WxErrorException wechatError(int code) {
    return new WxErrorException(WxError.builder().errorCode(code).errorMsg(COMPONENT_TOKEN + TASKID)
      .json(AUTH_URL).build());
  }

  private static void assertSafe(String text) {
    for (String value : new String[]{COMPONENT_TOKEN, AUTHORIZER_TOKEN, AUTH_CODE, AUTH_URL, TASKID, OPENID, PHONE}) {
      assertFalse(text.contains(value), "Sensitive value appeared in diagnostics");
    }
  }

  private static class LogCapture implements AutoCloseable {
    private final Logger[] loggers = {
      (Logger) LoggerFactory.getLogger(WxOpenComponentServiceImpl.class),
      (Logger) LoggerFactory.getLogger(WxOpenServiceAbstractImpl.class),
      (Logger) LoggerFactory.getLogger(WxOpenXmlMessage.class)
    };
    private final Level[] previousLevels = new Level[loggers.length];
    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

    LogCapture() {
      appender.start();
      for (int i = 0; i < loggers.length; i++) {
        previousLevels[i] = loggers[i].getLevel();
        loggers[i].setLevel(Level.DEBUG);
        loggers[i].addAppender(appender);
      }
    }

    void assertSafe() {
      assertFalse(appender.list.isEmpty());
      for (ILoggingEvent event : appender.list) {
        WxOpenTransactionRegistrationTest.assertSafe(event.getFormattedMessage());
      }
    }

    @Override
    public void close() {
      for (int i = 0; i < loggers.length; i++) {
        loggers[i].detachAppender(appender);
        loggers[i].setLevel(previousLevels[i]);
      }
      appender.stop();
    }
  }

  private static class TestService extends WxOpenServiceImpl {
    @SuppressWarnings("unchecked")
    private final RequestExecutor<String, String> executor = mock(RequestExecutor.class);

    TestService() {
      WxOpenInMemoryConfigStorage config = new WxOpenInMemoryConfigStorage();
      config.setComponentAppId("test-platform-appid");
      config.setComponentToken("test-platform-token");
      config.setComponentAesKey("MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY");
      config.updateComponentAccessToken(COMPONENT_TOKEN, 7200);
      config.updateAuthorizerAccessToken(APPID, "test-other-token", 7200);
      setWxOpenConfigStorage(config);
    }

    @Override
    public void initHttp() {
      // 通过真实 SDK 执行入口接入离线测试请求执行器。
    }

    @Override
    public String post(String uri, String data) throws WxErrorException {
      return super.execute(executor, uri, data);
    }
  }

  @Test
  public void parsesPersonalUpgradeNotificationWithoutLoggingItsContents() throws Exception {
    String xml = "<xml><ToUserName>to</ToUserName><FromUserName>" + OPENID + "</FromUserName>"
      + "<CreateTime>1600000000</CreateTime><MsgType>event</MsgType>"
      + "<Event><![CDATA[betaapp_personal_authorization_apply_event]]></Event>"
      + "<ApplyPersonalAuthorizationInfoNotify><appid>" + APPID + "</appid><status>-1</status>"
      + "<msg>" + PHONE + "</msg><operation_time>2200000000</operation_time>"
      + "</ApplyPersonalAuthorizationInfoNotify></xml>";
    try (LogCapture logs = new LogCapture()) {
      WxOpenXmlMessage message = decryptEvent(xml);
      assertEquals(message.getEvent(), "betaapp_personal_authorization_apply_event");
      assertEquals(message.getFromUser(), OPENID);
      WxOpenXmlMessage.PersonalAuthorizationNotify notify = message.getPersonalAuthorizationNotify();
      assertEquals(notify.getStatus(), Integer.valueOf(-1));
      assertEquals(notify.getAppId(), APPID);
      assertEquals(notify.getOperationTime(), Long.valueOf(2200000000L));
      assertEquals(notify.getMsg(), PHONE);
      assertSafe(message.toString());
      assertSafe(notify.toString());
      logs.assertSafe();
    }
  }

  private WxOpenXmlMessage decryptEvent(String xml) throws Exception {
    WxOpenInMemoryConfigStorage config = (WxOpenInMemoryConfigStorage) new TestService().getWxOpenConfigStorage();
    String timestamp = "1535442403";
    String nonce = "test-nonce";
    String encrypted = new WxOpenCryptUtil(config).encrypt("test-random-0123", xml);
    String signature = SHA1.gen(config.getComponentToken(), timestamp, nonce, encrypted);
    String envelope = "<xml><Encrypt><![CDATA[" + encrypted + "]]></Encrypt></xml>";
    return WxOpenXmlMessage.fromEncryptedXml(envelope, config, timestamp, nonce, signature);
  }

  @Test
  public void parsesRepeatedAppealMaterialsAndOptionalAuditFields() throws Exception {
    String material = "<material><illegal_material><content>" + PHONE + "</content><content_url>example</content_url>"
      + "</illegal_material><appeal_material><reason>test</reason><proof_material_id>first</proof_material_id>"
      + "<proof_material_id>second</proof_material_id></appeal_material></material>";
    String xml = "<xml><Event>wxa_appeal_record</Event><appid>" + APPID + "</appid>"
      + "<appeal_record_id>5000000000</appeal_record_id><appeal_time>2200000000</appeal_time>"
      + "<appeal_count>1</appeal_count><appeal_from>0</appeal_from><appeal_status>1</appeal_status>"
      + "<punish_description>" + OPENID + "</punish_description>" + material + material + "</xml>";
    try (LogCapture logs = new LogCapture()) {
      WxOpenXmlMessage event = decryptEvent(xml);
      assertEquals(event.getSubAppId(), APPID);
      assertEquals(event.getAppealRecordId(), Long.valueOf(5000000000L));
      assertEquals(event.getAppealTime(), Long.valueOf(2200000000L));
      assertEquals(event.getAppealStatus(), Integer.valueOf(1));
      assertNull(event.getAuditTime());
      assertEquals(event.getAppealMaterials().size(), 2);
      assertEquals(event.getAppealMaterials().get(0).getIllegalMaterial().getContent(), PHONE);
      assertEquals(event.getAppealMaterials().get(1).getAppealMaterial().getProofMaterialIds().get(1), "second");
      assertSafe(event.toString());
      logs.assertSafe();
    }
  }
}
