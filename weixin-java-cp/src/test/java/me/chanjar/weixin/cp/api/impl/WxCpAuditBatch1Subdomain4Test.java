package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jodd.http.HttpConnection;
import jodd.http.HttpConnectionProvider;
import jodd.http.HttpException;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.http.apache.ApacheBasicResponseHandler;
import me.chanjar.weixin.common.util.http.hc.BasicResponseHandler;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.school.WxCpCustomizeHealthInfo;
import me.chanjar.weixin.cp.bean.school.WxCpPaymentResult;
import me.chanjar.weixin.cp.bean.school.WxCpResultList;
import me.chanjar.weixin.cp.bean.school.WxCpSchoolLivingInfo;
import me.chanjar.weixin.cp.bean.school.WxCpSchoolUnwatchStat;
import me.chanjar.weixin.cp.bean.school.WxCpSchoolWatchStat;
import me.chanjar.weixin.cp.bean.school.WxCpTrade;
import me.chanjar.weixin.cp.bean.school.health.WxCpGetReportAnswer;
import me.chanjar.weixin.cp.bean.school.health.WxCpGetReportJobInfo;
import me.chanjar.weixin.cp.bean.school.user.WxCpAllowScope;
import me.chanjar.weixin.cp.bean.school.user.WxCpBatchResultList;
import me.chanjar.weixin.cp.bean.school.user.WxCpListParentResult;
import me.chanjar.weixin.cp.bean.school.user.WxCpUserListResult;
import me.chanjar.weixin.cp.bean.school.user.WxCpUserResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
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
 * 第一批企业微信路径审计子域4（家校应用/家校沟通、HTTP token脱敏与全局敏感URI清单）离线单元测试.
 */
public class WxCpAuditBatch1Subdomain4Test {
  private WxCpService cpService;
  private WxCpSchoolServiceImpl schoolService;
  private WxCpSchoolUserServiceImpl schoolUserService;
  private WxCpSchoolHealthServiceImpl schoolHealthService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(invocation -> "https://api.test" + invocation.getArgument(0));
    schoolService = new WxCpSchoolServiceImpl(cpService);
    schoolUserService = new WxCpSchoolUserServiceImpl(cpService);
    schoolHealthService = new WxCpSchoolHealthServiceImpl(cpService);
  }

  @Test
  public void testGetHealthQrCodeUsesJsonArrayAndSanitizes() throws Exception {
    when(cpService.post(anyString(), anyString())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"result_list\":[]}");

    WxCpResultList result = schoolService.getHealthQrCode(Arrays.asList("stu_1", "stu_2"), 1);
    assertNotNull(result);

    org.mockito.ArgumentCaptor<String> bodyCaptor = org.mockito.ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/school/user/get_health_qrcode"), bodyCaptor.capture());
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    assertTrue(body.get("userids").isJsonArray());
    JsonArray userIds = body.getAsJsonArray("userids");
    assertEquals(userIds.size(), 2);
    assertEquals(userIds.get(0).getAsString(), "stu_1");
    assertEquals(body.get("type").getAsInt(), 1);
  }

  @Test
  public void testGetLivingInfoEncodesParamAndParsesNewCounts() throws Exception {
    String json = "{\"errcode\":0,\"errmsg\":\"ok\",\"living_info\":{"
      + "\"theme\":\"家长会\",\"living_start\":1700000000,\"living_duration\":3600,"
      + "\"anchor_userid\":\"teacher_secret_1\",\"living_range\":{\"partyids\":[1],\"group_names\":[\"一年级\"]},"
      + "\"viewer_num\":120,\"comment_num\":15,\"open_replay\":1,\"push_stream_url\":\"https://stream.secret/live\","
      + "\"online_count\":88,\"subscribe_count\":200}}";
    when(cpService.get(anyString(), isNull())).thenReturn(json);

    WxCpSchoolLivingInfo info = schoolService.getLivingInfo("live+1/a");
    verify(cpService).get(eq("https://api.test/cgi-bin/school/living/get_living_info?livingid=live%2B1%2Fa"), isNull());
    assertNotNull(info.getLivingInfo());
    assertEquals(info.getLivingInfo().getOnlineCount(), Integer.valueOf(88));
    assertEquals(info.getLivingInfo().getSubscribeCount(), Integer.valueOf(200));

    String livingInfoStr = info.getLivingInfo().toString();
    assertFalse(livingInfoStr.contains("teacher_secret_1"));
    assertFalse(livingInfoStr.contains("stream.secret"));
  }

  @Test
  public void testSchoolUserListOmitsNullFetchChildAndEncodesParams() throws Exception {
    when(cpService.get(anyString(), isNull())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"students\":[]}");

    WxCpUserListResult result = schoolUserService.getUserList(10, null);
    assertNotNull(result);
    verify(cpService).get(eq("https://api.test/cgi-bin/school/user/list?department_id=10"), isNull());

    schoolUserService.getUserList(10, 1);
    verify(cpService).get(eq("https://api.test/cgi-bin/school/user/list?department_id=10&fetch_child=1"), isNull());

    schoolUserService.getUser("stu/a b");
    verify(cpService).get(eq("https://api.test/cgi-bin/school/user/get?userid=stu%2Fa+b"), isNull());
  }

  @Test
  public void testSchoolValidationAndSensitiveExceptionSanitization() throws Exception {
    try {
      schoolService.getLivingInfo(" ");
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }

    try {
      schoolHealthService.getReportJobInfo(null, "2024-01-01");
      fail("Expected NullPointerException");
    } catch (NullPointerException | IllegalArgumentException ignored) {
    }

    when(cpService.post(anyString(), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "secret_leak_student_name")));
    try {
      schoolHealthService.getReportJobInfo("job_1", "2024-01-01");
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("secret_leak_student_name"));
    }

    when(cpService.get(anyString(), isNull()))
      .thenThrow(new IllegalStateException("parent_phone=13800138000"));
    try {
      schoolUserService.getUser("stu_1");
      fail("Expected sanitized RuntimeException");
    } catch (RuntimeException e) {
      assertFalse(e.getMessage().contains("13800138000"));
    }
  }

  @Test
  public void testSchoolBeansNewFieldsSerializableAndDesensitizedToString() {
    String answerJson = "{\"errcode\":0,\"errmsg\":\"ok\",\"creator\":\"teacher_1\",\"answers\":[{"
      + "\"id_type\":1,\"userid\":\"secret_stu_1\",\"student_name\":\"secret_name\",\"parent_userid\":\"secret_parent\","
      + "\"report_time\":1700000000,\"report_values\":[{\"question_id\":1,\"text\":\"secret_text\","
      + "\"url\":\"https://secret.example/report\",\"itinerary_card_type\":2,\"high_risk_area\":\"secret_area\"}]}]}";
    WxCpGetReportAnswer answer = WxCpGetReportAnswer.fromJson(answerJson);
    assertNotNull(answer);
    assertEquals(answer.getCreator(), "teacher_1");
    assertNotNull(answer.getAnswers());
    assertEquals(answer.getAnswers().size(), 1);
    WxCpGetReportAnswer.Answer item = answer.getAnswers().get(0);
    assertNotNull(item.getReportValues());
    WxCpGetReportAnswer.ReportValue rv = item.getReportValues().get(0);
    assertEquals(rv.getUrl(), "https://secret.example/report");
    assertEquals(rv.getItineraryCardType(), Integer.valueOf(2));
    assertEquals(rv.getHighRiskArea(), "secret_area");
    assertFalse(answer.toString().contains("secret_stu_1"));
    assertFalse(item.toString().contains("secret_parent"));
    assertFalse(rv.toString().contains("https://secret.example/report"));

    WxCpPaymentResult paymentResult = WxCpPaymentResult.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"project_name\":\"学费\",\"amount\":100,"
        + "\"payment_result\":[{\"student_userid\":\"secret_stu\",\"trade_state\":1,\"trade_no\":\"SECRET_TRADE_NO\",\"payer_parent_userid\":\"secret_payer\"}]}");
    assertNotNull(paymentResult.getPaymentResult());
    assertTrue(paymentResult.getPaymentResult().get(0) instanceof Serializable);
    assertFalse(paymentResult.toString().contains("SECRET_TRADE_NO"));
    assertFalse(paymentResult.getPaymentResult().get(0).toString().contains("secret_payer"));

    WxCpTrade trade = WxCpTrade.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"transaction_id\":\"SECRET_TX\",\"pay_time\":1700000}");
    assertFalse(trade.toString().contains("SECRET_TX"));

    WxCpGetReportJobInfo jobInfo = WxCpGetReportJobInfo.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"job_info\":{\"title\":\"健康打卡\",\"creator\":\"secret_creator\"}}");
    assertFalse(jobInfo.toString().contains("secret_creator"));

    WxCpSchoolWatchStat watchStat = WxCpSchoolWatchStat.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"stat_info\":{\"students\":[{\"student_userid\":\"secret_w_stu\",\"partyids\":[1]}],\"visitors\":[{\"nickname\":\"secret_visitor\"}]}}");
    assertFalse(watchStat.toString().contains("secret_w_stu"));

    WxCpSchoolUnwatchStat unwatchStat = WxCpSchoolUnwatchStat.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"stat_info\":{\"students\":[{\"student_userid\":\"secret_u_stu\",\"partyids\":[1]}]}}");
    assertFalse(unwatchStat.toString().contains("secret_u_stu"));

    WxCpUserResult userResult = WxCpUserResult.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"user_type\":1,\"student\":{\"student_userid\":\"secret_s_uid\",\"name\":\"secret_s_name\"},\"parent\":{\"parent_userid\":\"secret_p_uid\",\"mobile\":\"13900139000\"}}");
    assertFalse(userResult.toString().contains("13900139000"));
    assertFalse(userResult.toString().contains("secret_s_uid"));

    WxCpListParentResult parentResult = WxCpListParentResult.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"parents\":[{\"parent_userid\":\"secret_parent_2\",\"mobile\":\"13700137000\"}]}");
    assertFalse(parentResult.toString().contains("13700137000"));

    WxCpBatchResultList batchResultList = WxCpBatchResultList.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"result_list\":[{\"student_userid\":\"secret_b_stu\",\"parent_userid\":\"secret_b_par\",\"errcode\":0}]}");
    assertFalse(batchResultList.toString().contains("secret_b_stu"));

    WxCpCustomizeHealthInfo customizeHealthInfo = WxCpCustomizeHealthInfo.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"template_id\":\"tpl_1\",\"health_infos\":[{\"userid\":\"secret_h_uid\",\"report_values\":[{\"question_id\":1,\"text\":\"secret_h_txt\"}]}]}");
    assertFalse(customizeHealthInfo.toString().contains("secret_h_uid"));
    assertFalse(customizeHealthInfo.getHealthInfos().get(0).toString().contains("secret_h_txt"));

    WxCpAllowScope allowScope = WxCpAllowScope.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"allow_scope\":{\"students\":[{\"userid\":\"secret_scope_uid\"}]}}");
    assertFalse(allowScope.toString().contains("secret_scope_uid"));
    assertFalse(allowScope.getAllowScope().toString().contains("secret_scope_uid"));
  }

  @Test
  public void testIsSensitiveRequestCoversAuditBatch1Paths() {
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/hr/get_staff_info"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/msgaudit/check_room_agree"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/dial/get_dial_record"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/oa/applyevent"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/oa/getapprovaldetail"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/oa/getapprovalinfo"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/oa/vacation/getuservacationquota"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/oa/meetingroom/book"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/corp/getapprovaldata"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/corp/getopenapprovaldata"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/externalcontact/get?external_userid=x"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/health/get_health_report_stat"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/school/user/list"));
    assertFalse(BaseWxCpServiceImpl.isSensitiveRequest(null));
    assertFalse(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/department/simplelist"));
  }

  @Test
  public void testApacheHttpClientTokenErrorAndIoExceptionSanitization() throws Exception {
    WxCpDefaultConfigImpl config = buildSecretConfig();
    org.apache.http.impl.client.CloseableHttpClient client = mock(org.apache.http.impl.client.CloseableHttpClient.class);
    WxCpServiceApacheHttpClientImpl service = new WxCpServiceApacheHttpClientImpl();
    setField(service, "configStorage", config);
    setField(service, "httpClient", client);

    when(client.execute(any(org.apache.http.client.methods.HttpGet.class), eq(ApacheBasicResponseHandler.INSTANCE)))
      .thenReturn("{\"errcode\":40013,\"errmsg\":\"invalid secret SUPER_SECRET_VALUE\"}")
      .thenThrow(new IOException("connect failed https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpsecret=SUPER_SECRET_VALUE"));

    try {
      service.getAccessToken(true);
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40013);
      assertFalse(e.getMessage().contains("SUPER_SECRET_VALUE"));
    }

    try {
      service.getContactAccessToken(true);
      fail("Expected WxRuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("SUPER_SECRET_VALUE"));
      assertNull(e.getCause());
    }
  }

  @Test
  public void testHttpComponentsTokenErrorAndIoExceptionSanitization() throws Exception {
    WxCpDefaultConfigImpl config = buildSecretConfig();
    org.apache.hc.client5.http.impl.classic.CloseableHttpClient client =
      mock(org.apache.hc.client5.http.impl.classic.CloseableHttpClient.class);
    WxCpServiceHttpComponentsImpl service = new WxCpServiceHttpComponentsImpl();
    setField(service, "configStorage", config);
    setField(service, "httpClient", client);

    when(client.execute(any(HttpGet.class), eq(BasicResponseHandler.INSTANCE)))
      .thenReturn("{\"errcode\":40001,\"errmsg\":\"bad token SUPER_SECRET_VALUE\"}")
      .thenThrow(new IOException("timeout url=https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpsecret=SUPER_SECRET_VALUE"));

    try {
      service.getMsgAuditAccessToken(true);
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("SUPER_SECRET_VALUE"));
    }

    try {
      service.getAccessToken(true);
      fail("Expected WxRuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("SUPER_SECRET_VALUE"));
      assertNull(e.getCause());
    }
  }

  @Test
  public void testOkHttpTokenErrorAndIoExceptionSanitization() throws Exception {
    WxCpDefaultConfigImpl config = buildSecretConfig();
    OkHttpClient client = mock(OkHttpClient.class);
    Call errorCall = mock(Call.class);
    Call ioCall = mock(Call.class);
    WxCpServiceOkHttpImpl service = new WxCpServiceOkHttpImpl();
    setField(service, "configStorage", config);
    setField(service, "httpClient", client);

    Response errorResp = new Response.Builder()
      .request(new Request.Builder().url("https://api.test/cgi-bin/gettoken").build())
      .protocol(Protocol.HTTP_1_1)
      .code(200)
      .message("OK")
      .body(ResponseBody.create("{\"errcode\":40014,\"errmsg\":\"leak SUPER_SECRET_VALUE\"}",
        MediaType.parse("application/json")))
      .build();
    when(errorCall.execute()).thenReturn(errorResp);
    when(ioCall.execute()).thenThrow(new IOException("failed SUPER_SECRET_VALUE"));
    when(client.newCall(any(Request.class))).thenReturn(errorCall).thenReturn(ioCall);

    try {
      service.getAccessToken(true);
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40014);
      assertFalse(e.getMessage().contains("SUPER_SECRET_VALUE"));
    }

    try {
      service.getContactAccessToken(true);
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("SUPER_SECRET_VALUE"));
      assertNull(e.getCause());
    }
  }

  @Test
  public void testJoddHttpTokenErrorAndRuntimeExceptionSanitization() throws Exception {
    WxCpDefaultConfigImpl config = buildSecretConfig();
    HttpConnectionProvider provider = mock(HttpConnectionProvider.class);
    WxCpServiceJoddHttpImpl service = new WxCpServiceJoddHttpImpl();
    setField(service, "configStorage", config);
    setField(service, "httpClient", provider);

    HttpConnection failingConn = mock(HttpConnection.class);
    when(provider.createHttpConnection(any())).thenReturn(failingConn);
    when(failingConn.getOutputStream()).thenThrow(new HttpException("http fail corpsecret=SUPER_SECRET_VALUE"));

    try {
      service.getMsgAuditAccessToken(true);
      fail("Expected sanitized RuntimeException");
    } catch (RuntimeException e) {
      assertFalse(e.getMessage().contains("SUPER_SECRET_VALUE"));
      assertNull(e.getCause());
    }
  }

  private static WxCpDefaultConfigImpl buildSecretConfig() {
    WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
    config.setCorpId("ww_corp_1");
    config.setCorpSecret("SUPER_SECRET_VALUE");
    config.setContactSecret("SUPER_SECRET_VALUE");
    config.setMsgAuditSecret("SUPER_SECRET_VALUE");
    return config;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Class<?> clazz = target.getClass();
    while (clazz != null) {
      try {
        Field field = clazz.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
        return;
      } catch (NoSuchFieldException ignored) {
        clazz = clazz.getSuperclass();
      }
    }
    throw new NoSuchFieldException(name);
  }
}
