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
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCreateEnvResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbEnvInfoResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUseCloudAccessTokenResult;
import org.testng.annotations.Test;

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
}
