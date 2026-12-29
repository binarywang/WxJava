package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.api.WxOpenMaTcbService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCallbackConfig;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCallbackConfigResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCheckMobileResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCodeSecretResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCreateEnvResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbDownloadFunctionResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbEnvInfoResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbFuncConfigResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbFunctionListResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUploadFuncConfigRequest;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUploadSignatureResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUseCloudAccessTokenResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbWxPayListResult;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台代授权小程序云开发接口单元测试.
 */
public class WxOpenMaTcbServiceImplTest {
  private static final String USE_TOKEN_URL = "https://api.weixin.qq.com/tcb/usecloudaccesstoken";

  @Test
  public void testGetAndSetCloudAccessTokenConfig() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"open\":true,\"api_whitelist\":[\"/*\"],\"version\":2}")
      .when(maService).post(USE_TOKEN_URL, "{\"action\":\"get\",\"env\":\"myttest-8gu57so0bd9f9e8a\"}");
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"open\":false}")
      .when(maService).post(USE_TOKEN_URL,
        "{\"action\":\"set\",\"open\":false,\"env\":\"myttest-8gu57so0bd9f9e8a\",\"api_whitelist\":[\"/*\"],\"version\":6}");

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);
    WxOpenMaTcbUseCloudAccessTokenResult getResult = tcbService.getCloudAccessTokenConfig("myttest-8gu57so0bd9f9e8a");
    assertTrue(getResult.isSuccess());
    assertEquals(getResult.getOpen(), Boolean.TRUE);
    assertEquals(getResult.getApiWhitelist(), Collections.singletonList("/*"));
    assertEquals(getResult.getVersion(), Long.valueOf(2L));

    WxOpenMaTcbUseCloudAccessTokenResult setResult = tcbService.setCloudAccessTokenConfig(
      "myttest-8gu57so0bd9f9e8a", false, Collections.singletonList("/*"), 6L);
    assertTrue(setResult.isSuccess());
    assertFalse(setResult.getOpen());

    verify(maService).post(USE_TOKEN_URL, "{\"action\":\"get\",\"env\":\"myttest-8gu57so0bd9f9e8a\"}");
    verify(maService).post(USE_TOKEN_URL,
      "{\"action\":\"set\",\"open\":false,\"env\":\"myttest-8gu57so0bd9f9e8a\",\"api_whitelist\":[\"/*\"],\"version\":6}");
    assertTrue(WxOpenMaService.class.getMethod("getTcbService").isDefault());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetRejectsBlankEnv() throws Exception {
    new WxOpenMaTcbServiceImpl(mock(WxOpenMaServiceImpl.class)).getCloudAccessTokenConfig(" ");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testSetRejectsBlankWhitelistItem() throws Exception {
    new WxOpenMaTcbServiceImpl(mock(WxOpenMaServiceImpl.class))
      .setCloudAccessTokenConfig("env-1", true, Collections.singletonList(" "), 1L);
  }

  @Test
  public void testCreateCloudUser() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxOpenMaTcbService.API_SET_CALLBACK_CONFIG));
    assertTrue(maService.isSensitiveRequest(
      WxOpenMaTcbService.API_SET_CALLBACK_CONFIG + "?access_token=auth-token"));
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .when(maService).post(WxOpenMaTcbService.API_CREATE_CLOUD_USER, "{}");

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);
    WxOpenResult result = tcbService.createCloudUser();
    assertTrue(result.isSuccess());
    verify(maService).post(WxOpenMaTcbService.API_CREATE_CLOUD_USER, "{}");
  }

  @Test
  public void testCheckMobileAndSanitization() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxOpenMaTcbService.API_CHECK_MOBILE));
    assertTrue(maService.isSensitiveRequest(WxOpenMaTcbService.API_CHECK_MOBILE + "?access_token=auth-token"));
    assertFalse(maService.isSensitiveRequest(WxOpenMaTcbService.API_CREATE_CLOUD_USER));
    assertFalse(maService.isSensitiveRequest(
      WxOpenMaTcbService.API_CREATE_CLOUD_USER + "?access_token=auth-token"));
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"has_mobile\":true}")
      .when(maService).post(WxOpenMaTcbService.API_CHECK_MOBILE, "{\"push_tmpl\":true}");
    doThrow(new WxErrorException(new WxError(40097, "mobile 13800000000")))
      .doThrow(new WxRuntimeException("runtime 13800000000"))
      .when(maService).post(WxOpenMaTcbService.API_CHECK_MOBILE, "{}");

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);
    WxOpenMaTcbCheckMobileResult result = tcbService.checkMobile(true);
    assertTrue(result.isSuccess());
    assertEquals(result.getHasMobile(), Boolean.TRUE);

    try {
      tcbService.checkMobile();
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("13800000000"));
    }

    try {
      tcbService.checkMobile();
      fail("预期抛出脱敏后的 WxRuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("13800000000"));
      assertNull(e.getCause());
    }
  }

  @Test
  public void testCreateEnv() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"envid\":\"test-env-xxxxxx\"}")
      .when(maService).post(WxOpenMaTcbService.API_CREATE_ENV_AND_RESOURCE,
        "{\"type\":\"CreatePostpayPackage\",\"alias\":\"test-env\"}");

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);
    WxOpenMaTcbCreateEnvResult result = tcbService.createEnv("test-env");
    assertTrue(result.isSuccess());
    assertEquals(result.getEnvId(), "test-env-xxxxxx");
    verify(maService).post(WxOpenMaTcbService.API_CREATE_ENV_AND_RESOURCE,
      "{\"type\":\"CreatePostpayPackage\",\"alias\":\"test-env\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testCreateEnvRejectsBlankAlias() throws Exception {
    new WxOpenMaTcbServiceImpl(mock(WxOpenMaServiceImpl.class)).createEnv(" ");
  }

  @Test
  public void testGetEnvInfo() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    String respJson = "{\"errcode\":0,\"errmsg\":\"ok\",\"info_list\":[{\"env\":\"test2-4a89da\","
      + "\"alias\":\"test2\",\"create_time\":\"2019-04-04 14:10:28\",\"update_time\":\"2019-04-04 14:10:36\","
      + "\"status\":\"NORMAL\",\"package_id\":\"basic\",\"package_name\":\"基础版 1\"}]}";
    doReturn(respJson).when(maService).post(WxOpenMaTcbService.API_GET_ENV_INFO, "{}");
    doReturn(respJson).when(maService).post(WxOpenMaTcbService.API_GET_ENV_INFO, "{\"env\":\"test2-4a89da\"}");

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);
    WxOpenMaTcbEnvInfoResult all = tcbService.getEnvInfo();
    assertTrue(all.isSuccess());
    assertEquals(all.getInfoList().size(), 1);
    assertEquals(all.getInfoList().get(0).getEnv(), "test2-4a89da");
    assertEquals(all.getInfoList().get(0).getPackageId(), "basic");
    assertEquals(all.getInfoList().get(0).getPackageName(), "基础版 1");

    WxOpenMaTcbEnvInfoResult single = tcbService.getEnvInfo("test2-4a89da");
    assertTrue(single.isSuccess());
    assertEquals(single.getInfoList().get(0).getStatus(), "NORMAL");
    verify(maService).post(WxOpenMaTcbService.API_GET_ENV_INFO, "{}");
    verify(maService).post(WxOpenMaTcbService.API_GET_ENV_INFO, "{\"env\":\"test2-4a89da\"}");
  }

  @Test
  public void testShareEnv() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxOpenMaTcbService.API_SET_CALLBACK_CONFIG));
    assertTrue(maService.isSensitiveRequest(
      WxOpenMaTcbService.API_SET_CALLBACK_CONFIG + "?access_token=auth-token"));
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .when(maService).post(WxOpenMaTcbService.API_SHARE_ENV,
        "{\"env\":\"mytestenv-4gl1pvzp25d960df\",\"appid\":\"wx5fe6bb43205e9e70\"}");

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);
    WxOpenResult result = tcbService.shareEnv("mytestenv-4gl1pvzp25d960df", "wx5fe6bb43205e9e70");
    assertTrue(result.isSuccess());
    verify(maService).post(WxOpenMaTcbService.API_SHARE_ENV,
      "{\"env\":\"mytestenv-4gl1pvzp25d960df\",\"appid\":\"wx5fe6bb43205e9e70\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testShareEnvRejectsBlankAppId() throws Exception {
    new WxOpenMaTcbServiceImpl(mock(WxOpenMaServiceImpl.class)).shareEnv("env-1", " ");
  }

  @Test
  public void testSetCallbackConfigAndSanitization() throws Exception {
    WxOpenMaTcbCallbackConfig config = WxOpenMaTcbCallbackConfig.builder()
      .functionConfig(WxOpenMaTcbCallbackConfig.FunctionConfig.builder()
        .enable(false)
        .callbacks(Collections.singletonList(WxOpenMaTcbCallbackConfig.CallbackItem.builder()
          .msgType("image")
          .event("")
          .env("test-env-1")
          .functionName("secret-cb-fn")
          .enable(true)
          .build()))
        .build())
      .containerConfig(WxOpenMaTcbCallbackConfig.ContainerConfig.builder()
        .enable(true)
        .qbaseEnv("test-env-1")
        .qbaseContainerPath("/secret-container-path")
        .textMode(1)
        .build())
      .build();

    assertFalse(config.toString().contains("/secret-container-path"));
    assertFalse(config.getFunctionConfig().toString().contains("secret-cb-fn"));
    assertFalse(config.getFunctionConfig().getCallbacks().get(0).toString().contains("secret-cb-fn"));
    assertFalse(config.getContainerConfig().toString().contains("/secret-container-path"));

    String expectedBody = "{\"function_config\":{\"enable\":false,\"callbacks\":[{\"msgType\":\"image\","
      + "\"event\":\"\",\"env\":\"test-env-1\",\"functionName\":\"secret-cb-fn\",\"enable\":true}]},"
      + "\"container_config\":{\"enable\":true,\"qbase_env\":\"test-env-1\","
      + "\"qbase_container_path\":\"/secret-container-path\",\"text_mode\":1}}";
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxOpenMaTcbService.API_SET_CALLBACK_CONFIG));
    assertTrue(maService.isSensitiveRequest(
      WxOpenMaTcbService.API_SET_CALLBACK_CONFIG + "?access_token=auth-token"));
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .doThrow(new WxErrorException(new WxError(40097, "invalid /secret-container-path")))
      .doThrow(new WxRuntimeException("runtime /secret-container-path"))
      .when(maService).post(WxOpenMaTcbService.API_SET_CALLBACK_CONFIG, expectedBody);

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);
    WxOpenResult result = tcbService.setCallbackConfig(config);
    assertTrue(result.isSuccess());

    try {
      tcbService.setCallbackConfig(config);
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("/secret-container-path"));
    }

    try {
      tcbService.setCallbackConfig(config);
      fail("预期抛出脱敏后的 WxRuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("/secret-container-path"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testSetCallbackConfigRejectsEmptyConfig() throws Exception {
    new WxOpenMaTcbServiceImpl(mock(WxOpenMaServiceImpl.class))
      .setCallbackConfig(new WxOpenMaTcbCallbackConfig());
  }

  @Test
  public void testGetCallbackConfigAndSanitization() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxOpenMaTcbService.API_GET_CALLBACK_CONFIG));
    assertTrue(maService.isSensitiveRequest(
      WxOpenMaTcbService.API_GET_CALLBACK_CONFIG + "?access_token=auth-token"));
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"function_config\":{\"enable\":false,"
      + "\"callbacks\":[{\"msgType\":\"event\",\"event\":\"user_enter_tempsession\",\"env\":\"test-env\","
      + "\"functionName\":\"secret-cb-fn\",\"enable\":false}]},"
      + "\"container_config\":{\"enable\":true,\"qbase_env\":\"test-env\","
      + "\"qbase_container_path\":\"/secret-echo-path\",\"text_mode\":1}}}")
      .doThrow(new WxErrorException(new WxError(40097, "bad /secret-echo-path")))
      .doThrow(new WxRuntimeException("runtime /secret-echo-path"))
      .when(maService).post(WxOpenMaTcbService.API_GET_CALLBACK_CONFIG, "{}");

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);
    WxOpenMaTcbCallbackConfigResult result = tcbService.getCallbackConfig();
    assertTrue(result.isSuccess());
    assertEquals(result.getData().getFunctionConfig().getEnable(), Boolean.FALSE);
    assertEquals(result.getData().getFunctionConfig().getCallbacks().get(0).getFunctionName(), "secret-cb-fn");
    assertEquals(result.getData().getContainerConfig().getQbaseContainerPath(), "/secret-echo-path");
    assertEquals(result.getData().getContainerConfig().getTextMode(), Integer.valueOf(1));
    assertFalse(result.toString().contains("/secret-echo-path"));
    assertFalse(result.toString().contains("secret-cb-fn"));

    try {
      tcbService.getCallbackConfig();
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("/secret-echo-path"));
    }

    try {
      tcbService.getCallbackConfig();
      fail("预期抛出脱敏后的 WxRuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("/secret-echo-path"));
      assertNull(e.getCause());
    }
  }

  @Test
  public void testCreateFunctionAndListFunctions() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertFalse(maService.isSensitiveRequest(WxOpenMaTcbService.API_CREATE_FUNCTION));
    assertFalse(maService.isSensitiveRequest(WxOpenMaTcbService.API_LIST_FUNCTIONS + "?access_token=auth-token"));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .when(maService).post(WxOpenMaTcbService.API_CREATE_FUNCTION,
        "{\"env\":\"test-777bb9\",\"function_name\":\"function1\"}");
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"total_count\":1,\"functions\":[{\"mod_time\":\"2019-06-21 15:23:54\","
      + "\"add_time\":\"2019-02-27 15:34:59\",\"runtime\":\"Nodejs8.9\",\"name\":\"login\",\"status\":\"Active\"}]}")
      .when(maService).post(WxOpenMaTcbService.API_LIST_FUNCTIONS,
        "{\"env\":\"test-777bb9\",\"limit\":20,\"offset\":0}");

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);
    assertTrue(tcbService.createFunction("test-777bb9", "function1").isSuccess());

    WxOpenMaTcbFunctionListResult listResult = tcbService.listFunctions("test-777bb9");
    assertTrue(listResult.isSuccess());
    assertEquals(listResult.getTotalCount(), Long.valueOf(1L));
    assertEquals(listResult.getFunctions().size(), 1);
    assertEquals(listResult.getFunctions().get(0).getName(), "login");
    assertEquals(listResult.getFunctions().get(0).getRuntime(), "Nodejs8.9");
    assertEquals(listResult.getFunctions().get(0).getStatus(), "Active");
  }

  @Test
  public void testCodeSecretSignatureDownloadAndFuncConfigSanitization() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    for (String sensitiveUrl : Arrays.asList(
      WxOpenMaTcbService.API_GET_CODE_SECRET,
      WxOpenMaTcbService.API_GET_UPLOAD_SIGNATURE,
      WxOpenMaTcbService.API_DOWNLOAD_FUNCTION,
      WxOpenMaTcbService.API_UPLOAD_FUNC_CONFIG,
      WxOpenMaTcbService.API_GET_FUNC_CONFIG
    )) {
      assertTrue(maService.isSensitiveRequest(sensitiveUrl));
      assertTrue(maService.isSensitiveRequest(sensitiveUrl + "?access_token=auth-token"));
    }

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"codesecret\":\"secret-code-key\"}")
      .doThrow(new WxErrorException(new WxError(40097, "bad secret-code-key")))
      .doThrow(new WxRuntimeException("runtime secret-code-key"))
      .when(maService).post(WxOpenMaTcbService.API_GET_CODE_SECRET, "{}");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"headers\":\"Authorization:TC3-HMAC-SHA256 secret-tc3-token\"}")
      .doThrow(new WxErrorException(new WxError(40097, "bad secret-tc3-token")))
      .doThrow(new WxRuntimeException("runtime secret-tc3-token"))
      .when(maService).post(WxOpenMaTcbService.API_GET_UPLOAD_SIGNATURE, "{\"hashed_payload\":\"abc123\"}");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"url\":\"https://cos.example.com/fn.zip?sign=secret-fn-dl\","
      + "\"checksum\":\"sha256-val\"}")
      .doThrow(new WxErrorException(new WxError(40097, "bad secret-fn-dl")))
      .doThrow(new WxRuntimeException("runtime secret-fn-dl"))
      .when(maService).post(WxOpenMaTcbService.API_DOWNLOAD_FUNCTION,
        "{\"env\":\"test-777bb9\",\"function_name\":\"login\"}");

    String uploadCfgBody = "{\"type\":3,\"env\":\"env-1\",\"function_name\":\"func\","
      + "\"config\":\"{\\\"timeout\\\":5,\\\"environment\\\":[{\\\"key\\\":\\\"K\\\",\\\"value\\\":\\\"secret-env-v\\\"}]}\"}";
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .doThrow(new WxErrorException(new WxError(40097, "bad secret-env-v")))
      .doThrow(new WxRuntimeException("runtime secret-env-v"))
      .when(maService).post(WxOpenMaTcbService.API_UPLOAD_FUNC_CONFIG, uploadCfgBody);

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"config\":\"{\\\"environment\\\":[{\\\"value\\\":\\\"secret-env-v\\\"}]}\"}")
      .doThrow(new WxErrorException(new WxError(40097, "bad secret-env-v")))
      .doThrow(new WxRuntimeException("runtime secret-env-v"))
      .when(maService).post(WxOpenMaTcbService.API_GET_FUNC_CONFIG,
        "{\"type\":3,\"env\":\"env-1\",\"function_name\":\"func\"}");

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);

    WxOpenMaTcbCodeSecretResult secretRes = tcbService.getCodeSecret();
    assertEquals(secretRes.getCodeSecret(), "secret-code-key");
    assertFalse(secretRes.toString().contains("secret-code-key"));
    assertWxAndRuntimeSanitized(() -> tcbService.getCodeSecret(), "secret-code-key");

    WxOpenMaTcbUploadSignatureResult sigRes = tcbService.getUploadSignature("abc123");
    assertTrue(sigRes.getHeaders().contains("secret-tc3-token"));
    assertFalse(sigRes.toString().contains("secret-tc3-token"));
    assertWxAndRuntimeSanitized(() -> tcbService.getUploadSignature("abc123"), "secret-tc3-token");

    WxOpenMaTcbDownloadFunctionResult dlRes = tcbService.downloadFunction("test-777bb9", "login");
    assertTrue(dlRes.getUrl().contains("secret-fn-dl"));
    assertEquals(dlRes.getChecksum(), "sha256-val");
    assertFalse(dlRes.toString().contains("secret-fn-dl"));
    assertWxAndRuntimeSanitized(() -> tcbService.downloadFunction("test-777bb9", "login"), "secret-fn-dl");

    WxOpenMaTcbUploadFuncConfigRequest cfgReq = WxOpenMaTcbUploadFuncConfigRequest.builder()
      .type(3)
      .env("env-1")
      .functionName("func")
      .config("{\"timeout\":5,\"environment\":[{\"key\":\"K\",\"value\":\"secret-env-v\"}]}")
      .build();
    assertFalse(cfgReq.toString().contains("secret-env-v"));
    assertTrue(tcbService.uploadFuncConfig(cfgReq).isSuccess());
    assertWxAndRuntimeSanitized(() -> tcbService.uploadFuncConfig(cfgReq), "secret-env-v");

    WxOpenMaTcbFuncConfigResult cfgRes = tcbService.getFuncConfig(3, "env-1", "func");
    assertTrue(cfgRes.getConfig().contains("secret-env-v"));
    assertFalse(cfgRes.toString().contains("secret-env-v"));
    assertWxAndRuntimeSanitized(() -> tcbService.getFuncConfig(3, "env-1", "func"), "secret-env-v");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testUploadFuncConfigRejectsInvalidType() throws Exception {
    new WxOpenMaTcbServiceImpl(mock(WxOpenMaServiceImpl.class))
      .uploadFuncConfig(9, "env-1", "func", "{}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetFuncConfigRejectsInvalidType() throws Exception {
    new WxOpenMaTcbServiceImpl(mock(WxOpenMaServiceImpl.class))
      .getFuncConfig(0, "env-1", "func");
  }

  @FunctionalInterface
  private interface ThrowingCall {
    void run() throws Exception;
  }

  private void assertWxAndRuntimeSanitized(ThrowingCall call, String secret) throws Exception {
    try {
      call.run();
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains(secret));
    }
    try {
      call.run();
      fail("预期抛出脱敏后的 WxRuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains(secret));
      assertNull(e.getCause());
    }
  }

  @Test
  public void testWxPayListAndOpenAuthAndSanitization() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    assertTrue(maService.isSensitiveRequest(WxOpenMaTcbService.API_WX_PAY_LIST));
    assertTrue(maService.isSensitiveRequest(WxOpenMaTcbService.API_WX_PAY_LIST + "?access_token=auth-token"));
    assertTrue(maService.isSensitiveRequest(WxOpenMaTcbService.API_WX_PAY_OPEN_AUTH));
    assertTrue(maService.isSensitiveRequest(WxOpenMaTcbService.API_WX_PAY_OPEN_AUTH + "?access_token=auth-token"));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"list\":[{\"merchant_code\":\"1900006511\","
      + "\"merchant_name\":\"测试商户名称\",\"company_name\":\"测试主体公司\",\"mch_relation_state\":\"RELATION_BINDED\","
      + "\"jsapi_auth_state\":\"AUTH_AUTHORIZED\",\"refund_auth_state\":\"AUTH_AUTHORIZED\"}]}")
      .doThrow(new WxErrorException(new WxError(40097, "bad 1900006511")))
      .doThrow(new WxRuntimeException("runtime 1900006511"))
      .when(maService).post(WxOpenMaTcbService.API_WX_PAY_LIST, "{}");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .doThrow(new WxErrorException(new WxError(40097, "bad 1900006511")))
      .doThrow(new WxRuntimeException("runtime 1900006511"))
      .when(maService).post(WxOpenMaTcbService.API_WX_PAY_OPEN_AUTH,
        "{\"action\":\"bind\",\"merchant_code\":\"1900006511\"}");

    WxOpenMaTcbService tcbService = new WxOpenMaTcbServiceImpl(maService);
    WxOpenMaTcbWxPayListResult payList = tcbService.getWxPayList();
    assertTrue(payList.isSuccess());
    assertEquals(payList.getList().size(), 1);
    assertEquals(payList.getList().get(0).getMerchantCode(), "1900006511");
    assertEquals(payList.getList().get(0).getMerchantName(), "测试商户名称");
    assertEquals(payList.getList().get(0).getCompanyName(), "测试主体公司");
    assertEquals(payList.getList().get(0).getMchRelationState(), "RELATION_BINDED");
    assertEquals(payList.getList().get(0).getJsapiAuthState(), "AUTH_AUTHORIZED");
    assertEquals(payList.getList().get(0).getRefundAuthState(), "AUTH_AUTHORIZED");
    assertFalse(payList.toString().contains("1900006511"));
    assertFalse(payList.toString().contains("测试商户名称"));
    assertFalse(payList.getList().get(0).toString().contains("1900006511"));
    assertFalse(payList.getList().get(0).toString().contains("测试主体公司"));
    assertWxAndRuntimeSanitized(() -> tcbService.getWxPayList(), "1900006511");

    WxOpenResult authRes = tcbService.wxPayOpenAuth("bind", "1900006511");
    assertTrue(authRes.isSuccess());
    assertWxAndRuntimeSanitized(() -> tcbService.wxPayOpenAuth("bind", "1900006511"), "1900006511");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testWxPayOpenAuthRejectsInvalidAction() throws Exception {
    new WxOpenMaTcbServiceImpl(mock(WxOpenMaServiceImpl.class)).wxPayOpenAuth("invalid", "1900006511");
  }
}
