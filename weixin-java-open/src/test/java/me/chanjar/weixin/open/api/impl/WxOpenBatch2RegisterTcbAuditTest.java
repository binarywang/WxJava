package me.chanjar.weixin.open.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenMpService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.ma.WxMaVerifyBetaWeappVerifyInfo;
import me.chanjar.weixin.open.bean.message.WxOpenMaVerifyBetaWeappMessage;
import me.chanjar.weixin.open.bean.mp.FastRegisterResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaVerifyBetaWeappResult;
import me.chanjar.weixin.open.bean.result.WxOpenRegisterBetaWeappResult;
import me.chanjar.weixin.open.bean.result.WxOpenRegisterPersonalWeappResult;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvRequest;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvResponse;
import me.chanjar.weixin.open.bean.tcbComponent.GetShareCloudBaseEnvResponse;
import me.chanjar.weixin.open.bean.tcbComponent.GetTcbEnvListResponse;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台快速注册与云开发批量环境管理深度审计单元测试.
 */
public class WxOpenBatch2RegisterTcbAuditTest {
  private static final String COMP_TOKEN = "comp-token-value";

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
    config.setComponentAppId("wxcomp123");
    config.setComponentAppSecret("comp-secret");
    config.updateComponentAccessToken(COMP_TOKEN, 7200);
    service.setWxOpenConfigStorage(config);
    return service;
  }

  @Test
  public void testTcbEnvShareAndCompatibility() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenInMemoryConfigStorage config = new WxOpenInMemoryConfigStorage();
    config.updateComponentAccessToken(COMP_TOKEN, 7200);
    when(openService.getWxOpenConfigStorage()).thenReturn(config);
    WxOpenComponentServiceImpl component = new WxOpenComponentServiceImpl(openService);

    String getUrl = WxOpenComponentService.BATCH_GET_ENVID_URL + "?component_access_token=" + COMP_TOKEN;
    when(openService.post(getUrl, "{\"appids\":[\"wx1\"],\"source_type\":1}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"relation_data\":[{\"appid\":\"wx1\",\"env_list\":[\"env-1\"]}],\"err_list\":[]}");

    GetShareCloudBaseEnvResponse envResp = component.getShareCloudBaseEnv(Collections.singletonList("wx1"), 1);
    assertTrue(envResp.isSuccess());
    assertEquals(envResp.getRelationData().get(0).getEnvList().get(0), "env-1");
    assertEquals(roundTripSerialize(envResp).getRelationData().get(0).getAppid(), "wx1");

    ShareCloudBaseEnvResponse.ErrListDTO errItem = new ShareCloudBaseEnvResponse.ErrListDTO();
    errItem.setAppid("wx2");
    errItem.setEnv("env-2");
    errItem.setErrmsg("bad");
    ShareCloudBaseEnvResponse legacyCompat = new ShareCloudBaseEnvResponse(Collections.singletonList(errItem));
    assertEquals(legacyCompat.getErrList().size(), 1);

    String shareJson = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"err_list\":[],"
      + "\"msg_info_list\":[{\"appid\":\"wx1\",\"url\":\"https://mp.weixin.qq.com/confirm?token=secret-confirm\"}]"
      + "}";
    ShareCloudBaseEnvResponse shareResp = WxOpenGsonBuilder.create().fromJson(shareJson, ShareCloudBaseEnvResponse.class);
    assertEquals(shareResp.getMsgInfoList().size(), 1);
    assertEquals(shareResp.getMsgInfoList().get(0).getAppid(), "wx1");
    assertFalse(shareResp.toString().contains("secret-confirm"));
    assertFalse(shareResp.getMsgInfoList().get(0).toString().contains("secret-confirm"));
    assertEquals(roundTripSerialize(shareResp).getMsgInfoList().get(0).getAppid(), "wx1");

    GetTcbEnvListResponse tcbList = WxOpenGsonBuilder.create().fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"info_list\":[{\"env\":\"env-1\",\"alias\":\"a1\"}]}",
      GetTcbEnvListResponse.class);
    assertEquals(roundTripSerialize(tcbList).getInfoList().get(0).getEnv(), "env-1");

    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.BATCH_SHARE_ENV));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.BATCH_SHARE_ENV + "?component_access_token=abc"));

    ShareCloudBaseEnvRequest shareReq = new ShareCloudBaseEnvRequest();
    shareReq.setSourceType(1);
    String shareUrl = WxOpenComponentService.BATCH_SHARE_ENV + "?component_access_token=" + COMP_TOKEN;
    when(openService.post(eq(shareUrl), anyString()))
      .thenThrow(new WxErrorException(new WxError(61099, "bad secret-confirm-token")));
    try {
      component.shareCloudBaseEnv(shareReq);
      fail("预期 BATCH_SHARE_ENV 抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 61099);
      assertFalse(e.getMessage().contains("secret-confirm-token"));
      assertNull(e.getCause());
    }

    when(openService.post(eq(shareUrl), anyString()))
      .thenThrow(new RuntimeException("share error token=secret-confirm-token"));
    try {
      component.shareCloudBaseEnv(shareReq);
      fail("预期 BATCH_SHARE_ENV 抛出脱敏后的 RuntimeException");
    } catch (RuntimeException e) {
      assertFalse(e.getMessage().contains("secret-confirm-token"));
      assertNull(e.getCause());
    }

    CapturingOpenService capService = createService();
    when(capService.executor.execute(eq(shareUrl), anyString(), eq(WxType.Open)))
      .thenThrow(new WxErrorException(new WxError(61098, "confirm url secret-confirm-token")));
    try {
      capService.getWxOpenComponentService().shareCloudBaseEnv(shareReq);
      fail("预期敏感执行路径抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 61098);
      assertFalse(e.getMessage().contains("secret-confirm-token"));
      assertFalse(e.getMessage().contains(COMP_TOKEN));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testChangeTcbEnvRejectsBlank() throws Exception {
    createService().getWxOpenComponentService().changeTcbEnv(" ");
  }

  @Test
  public void testFastRegisterEnterpriseAndPersonalAndBeta() throws Exception {
    CapturingOpenService service = createService();
    WxOpenComponentService component = service.getWxOpenComponentService();

    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.FAST_REGISTER_WEAPP_URL));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.FAST_REGISTER_PERSONAL_WEAPP_URL));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentService.FAST_REGISTER_BETA_WEAPP_URL));

    String entUrl = WxOpenComponentService.FAST_REGISTER_WEAPP_URL + "&component_access_token=" + COMP_TOKEN;
    when(service.executor.execute(eq(entUrl), anyString(), eq(WxType.Open)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxOpenResult entRes = component.fastRegisterWeapp("测试公司", "91440000000000000X", 1, "legal_wx", "张三", null);
    assertTrue(entRes.isSuccess());
    ArgumentCaptor<String> entBody = ArgumentCaptor.forClass(String.class);
    verify(service.executor).execute(eq(entUrl), entBody.capture(), eq(WxType.Open));
    assertFalse(entBody.getValue().contains("component_phone"));
    assertTrue(entBody.getValue().contains("\"code_type\":1"));

    when(service.executor.execute(eq(entUrl), anyString(), eq(WxType.Open)))
      .thenThrow(new WxErrorException(new WxError(86004, "invalid legal_wx 91440000000000000X")));
    try {
      component.fastRegisterWeapp("测试公司", "91440000000000000X", 1, "legal_wx", "张三", "13800000000");
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 86004);
      assertFalse(e.getMessage().contains("legal_wx"));
      assertNull(e.getCause());
    }

    String personalUrl = WxOpenComponentService.FAST_REGISTER_PERSONAL_WEAPP_URL + "&component_access_token=" + COMP_TOKEN;
    when(service.executor.execute(eq(personalUrl), anyString(), eq(WxType.Open)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"taskid\":\"task-secret-1\",\"authorize_url\":\"https://mp.weixin.qq.com/p-auth\",\"status\":0}");
    WxOpenRegisterPersonalWeappResult personalRes = component.fastRegisterPersonalWeapp(null, "wxuser1", "13800000000", true);
    assertTrue(personalRes.isSuccess());
    assertEquals(personalRes.getTaskid(), "task-secret-1");
    assertFalse(personalRes.toString().contains("task-secret-1"));
    assertFalse(personalRes.toString().contains("p-auth"));

    String betaUrl = WxOpenComponentService.FAST_REGISTER_BETA_WEAPP_URL + "?access_token=" + COMP_TOKEN;
    when(service.executor.execute(eq(betaUrl), anyString(), eq(WxType.Open)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"unique_id\":\"uniq-secret\",\"authorize_url\":\"https://mp.weixin.qq.com/beta-auth\"}");
    WxOpenRegisterBetaWeappResult betaRes = component.fastRegisterBetaWeapp("测试小程序", "openid1");
    assertTrue(betaRes.isSuccess());
    assertFalse(betaRes.toString().contains("uniq-secret"));
    assertFalse(betaRes.toString().contains("beta-auth"));
  }

  @Test
  public void testVerifyBetaWeappNewVersionAndSanitization() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxOpenMaServiceImpl.API_VERIFY_BETA_WEAPP));

    WxMaVerifyBetaWeappVerifyInfo verifyInfo = new WxMaVerifyBetaWeappVerifyInfo();
    verifyInfo.setEnterpriseName("测试公司");
    verifyInfo.setCode("91440000000000000X");
    verifyInfo.setComponentPhone("13800000000");
    verifyInfo.setLegalPersonaIdcard("440100199001010000");
    verifyInfo.setLegalPersonaWechat("legal_wx_secret");
    assertFalse(verifyInfo.toString().contains("440100199001010000"));
    assertFalse(verifyInfo.toString().contains("legal_wx_secret"));
    assertFalse(verifyInfo.toString().contains("13800000000"));

    WxOpenMaVerifyBetaWeappMessage message = new WxOpenMaVerifyBetaWeappMessage();
    message.setVerifyInfo(verifyInfo);
    message.setNewVersion(true);
    assertFalse(message.toString().contains("440100199001010000"));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"authorized_url\":\"https://mp.weixin.qq.com/verify-secret\"}")
      .when(maService).post(eq(WxOpenMaServiceImpl.API_VERIFY_BETA_WEAPP), anyString());
    WxOpenMaVerifyBetaWeappResult result = maService.verifyBetaWeappInfo(message);
    assertTrue(result.isSuccess());
    assertEquals(result.getAuthorizedUrl(), "https://mp.weixin.qq.com/verify-secret");
    assertFalse(result.toString().contains("verify-secret"));

    doThrow(new WxErrorException(new WxError(61069, "idcard 440100199001010000 invalid")))
      .when(maService).post(eq(WxOpenMaServiceImpl.API_VERIFY_BETA_WEAPP), anyString());
    try {
      maService.verifyBetaWeapp(message);
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 61069);
      assertFalse(e.getMessage().contains("440100199001010000"));
    }
  }

  @Test
  public void testMpFastRegisterAndRebindAdmin() throws Exception {
    FastRegisterResult fastResult = FastRegisterResult.fromJson(
      "{\"appid\":\"wxnew1\",\"authorization_code\":\"auth-code-secret\",\"is_wx_verify_succ\":true,\"is_link_succ\":true}");
    assertEquals(fastResult.getAppId(), "wxnew1");
    assertTrue(fastResult.getIsWxVerifySucc());
    assertTrue(fastResult.getIsLinkSucc());
    assertFalse(fastResult.toString().contains("auth-code-secret"));

    CapturingOpenService openService = createService();
    WxOpenMpService mpService = new WxOpenMpServiceImpl(
      openService.getWxOpenComponentService(),
      "wxmp+1",
      openService.getWxOpenConfigStorage().getWxMpConfigStorage("wxmp+1"));
    String authUrl = mpService.getFastRegisterAuthUrl("https://example.org/cb?a=1", false);
    assertTrue(authUrl.contains("appid=wxmp%2B1"));
    assertTrue(authUrl.contains("copy_wx_verify=0"));

    WxOpenMpServiceImpl spyMp = spy((WxOpenMpServiceImpl) mpService);
    doThrow(new WxErrorException(new WxError(61058, "invalid ticket mp-ticket-secret")))
      .when(spyMp).post(eq(WxOpenMpService.API_FAST_REGISTER), anyMap());
    try {
      spyMp.fastRegister("mp-ticket-secret");
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 61058);
      assertFalse(e.getMessage().contains("mp-ticket-secret"));
    }

    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class);
    WxOpenMaBasicServiceImpl basicService = new WxOpenMaBasicServiceImpl(maService, openService.getWxOpenComponentService());
    String rebindUrl = basicService.getComponentRebindAdminUrl("https://example.org/rebind", "wxapp+1");
    assertTrue(rebindUrl.contains("appid=wxapp%2B1"));

    when(maService.post(eq(WxOpenMaBasicServiceImpl.OPEN_COMPONENT_REBIND_ADMIN), any(JsonObject.class)))
      .thenThrow(new WxErrorException(new WxError(85060, "invalid taskid task-secret")));
    try {
      basicService.componentRebindAdmin("task-secret");
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 85060);
      assertFalse(e.getMessage().contains("task-secret"));
    }
    assertNotNull(WxOpenMaServiceImpl.API_VERIFY_BETA_WEAPP);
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
}
