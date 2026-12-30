package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.open.api.WxOpenComponentTcbScfService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUpdateTriggersRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUpdateTriggersResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUploadScfCodeRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUploadScfCodeResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUploadScfRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUploadScfResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbInvokeCloudFunctionResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbScfListResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbScfTrigger;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbScfTriggersResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbUpdateScfConfigRequest;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台第三方平台批量代云开发云函数管理接口单元测试.
 */
public class WxOpenComponentTcbScfServiceImplTest {
  private static final String TOKEN_PARAM = "?access_token=component-token";

  private WxOpenComponentTcbScfService createScfService(WxOpenService openService) {
    WxOpenInMemoryConfigStorage storage = new WxOpenInMemoryConfigStorage();
    storage.updateComponentAccessToken("component-token", 7200);
    when(openService.getWxOpenConfigStorage()).thenReturn(storage);
    return new WxOpenComponentServiceImpl(openService).getTcbService().getScfService();
  }

  @Test
  public void testBatchUploadScfAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbScfService scfService = createScfService(openService);

    String url = WxOpenComponentTcbScfService.API_BATCH_UPLOAD_SCF + TOKEN_PARAM;
    String expectedBody = "{\"functionname\":\"testfunc\",\"envs\":[\"env-1\",\"env-2\"],"
      + "\"zipfile\":\"UEsDB-secret-zip\",\"vpcid\":\"vpc-1\",\"subnetid\":\"sub-1\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"fail_env_list\":[{\"env\":\"env-2\",\"errmsg\":\"dup\"}]}")
      .thenThrow(new WxErrorException(new WxError(40097, "invalid UEsDB-secret-zip")));

    WxOpenTcbBatchUploadScfRequest request = WxOpenTcbBatchUploadScfRequest.builder()
      .functionName("testfunc")
      .envs(Arrays.asList("env-1", "env-2"))
      .zipFile("UEsDB-secret-zip")
      .vpcId("vpc-1")
      .subnetId("sub-1")
      .build();
    assertFalse(request.toString().contains("UEsDB-secret-zip"));

    WxOpenTcbBatchUploadScfResult result = scfService.batchUploadScf(request);
    assertTrue(result.isSuccess());
    assertEquals(result.getFailEnvList().size(), 1);
    assertEquals(result.getFailEnvList().get(0).getEnv(), "env-2");
    assertEquals(result.getFailEnvList().get(0).getErrmsg(), "dup");
    verify(openService).post(url, expectedBody);
    assertTrue(WxOpenComponentTcbService.class.getMethod("getScfService").isDefault());

    try {
      scfService.batchUploadScf(request);
      fail("Expected sanitized failure");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("UEsDB-secret-zip"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testBatchUploadScfRejectsEmptyEnvs() throws Exception {
    createScfService(mock(WxOpenService.class)).batchUploadScf(WxOpenTcbBatchUploadScfRequest.builder()
      .functionName("testfunc")
      .envs(Collections.<String>emptyList())
      .zipFile("abc")
      .build());
  }

  @Test
  public void testUpdateScfConfigAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbScfService scfService = createScfService(openService);

    String url = WxOpenComponentTcbScfService.API_UPDATE_SCF_CONFIG + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"myttest-8gu57so0bd9f9e8a\",\"functionname\":\"testfunc1\","
      + "\"memorysize\":512,\"timeout\":2,"
      + "\"environment_variables\":[{\"key\":\"API_SECRET\",\"value\":\"secret-123\"}],"
      + "\"public_net_config\":{\"public_net_status\":\"DISABLE\",\"eip_status\":\"DISABLE\"},"
      + "\"vpc_config\":{\"vpcid\":\"vpc-a9ejy7oi\",\"subnetid\":\"subnet-oqw8aqbd\"}}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .thenThrow(new WxErrorException(new WxError(40097, "bad secret-123")));

    WxOpenTcbUpdateScfConfigRequest.EnvironmentVariable envVar =
      WxOpenTcbUpdateScfConfigRequest.EnvironmentVariable.builder().key("API_SECRET").value("secret-123").build();
    assertFalse(envVar.toString().contains("secret-123"));

    WxOpenTcbUpdateScfConfigRequest request = WxOpenTcbUpdateScfConfigRequest.builder()
      .env("myttest-8gu57so0bd9f9e8a")
      .functionName("testfunc1")
      .memorySize(512)
      .timeout(2)
      .environmentVariables(Collections.singletonList(envVar))
      .publicNetConfig(WxOpenTcbUpdateScfConfigRequest.PublicNetConfig.builder()
        .publicNetStatus("DISABLE").eipStatus("DISABLE").build())
      .vpcConfig(WxOpenTcbUpdateScfConfigRequest.VpcConfig.builder()
        .vpcId("vpc-a9ejy7oi").subnetId("subnet-oqw8aqbd").build())
      .build();
    assertFalse(request.toString().contains("secret-123"));

    WxOpenResult result = scfService.updateScfConfig(request);
    assertTrue(result.isSuccess());
    verify(openService).post(url, expectedBody);

    try {
      scfService.updateScfConfig(request);
      fail("Expected sanitized failure");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("secret-123"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testUpdateScfConfigRejectsBlankEnv() throws Exception {
    createScfService(mock(WxOpenService.class)).updateScfConfig(WxOpenTcbUpdateScfConfigRequest.builder()
      .env(" ")
      .functionName("testfunc1")
      .build());
  }

  @Test
  public void testDeleteScf() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbScfService scfService = createScfService(openService);

    String url = WxOpenComponentTcbScfService.API_DELETE_SCF + TOKEN_PARAM;
    String expectedBody = "{\"functionname\":\"getwxcode\",\"env\":\"test-env-6gni9ity244a6ea3\"}";
    when(openService.post(url, expectedBody)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxOpenResult result = scfService.deleteScf("test-env-6gni9ity244a6ea3", "getwxcode");
    assertTrue(result.isSuccess());
    verify(openService).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testDeleteScfRejectsBlankFunctionName() throws Exception {
    createScfService(mock(WxOpenService.class)).deleteScf("env-1", " ");
  }

  @Test
  public void testGetScfList() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbScfService scfService = createScfService(openService);

    String url = WxOpenComponentTcbScfService.API_GET_SCF_LIST + TOKEN_PARAM;
    String json = "{\"errcode\":0,\"errmsg\":\"ok\",\"total_count\":2,\"functions\":["
      + "{\"mod_time\":\"2021-07-29 15:04:19\",\"add_time\":\"2021-07-29 15:04:19\","
      + "\"runtime\":\"Nodejs8.9\",\"name\":\"testfunc5\",\"status\":\"CreateFailed\","
      + "\"status_reason\":[{\"errcode\":\"ResourceNotFound.File\",\"errmsg\":\"missing file\"}]},"
      + "{\"name\":\"testfunc4\",\"status\":\"Active\",\"status_reason\":[]}]}";
    when(openService.post(url, "{\"env\":\"myttest-8gu57so0bd9f9e8a\"}")).thenReturn(json);
    when(openService.post(url,
      "{\"env\":\"myttest-8gu57so0bd9f9e8a\",\"offset\":10,\"limit\":5,\"searchkey\":\"func\"}"))
      .thenReturn(json);

    WxOpenTcbScfListResult list = scfService.getScfList("myttest-8gu57so0bd9f9e8a");
    assertTrue(list.isSuccess());
    assertEquals(list.getTotalCount(), Long.valueOf(2L));
    assertEquals(list.getFunctions().get(0).getName(), "testfunc5");
    assertEquals(list.getFunctions().get(0).getStatusReason().get(0).getErrcode(), "ResourceNotFound.File");

    WxOpenTcbScfListResult paged = scfService.getScfList("myttest-8gu57so0bd9f9e8a", 10, 5, "func");
    assertTrue(paged.isSuccess());
    verify(openService).post(url, "{\"env\":\"myttest-8gu57so0bd9f9e8a\"}");
    verify(openService).post(url,
      "{\"env\":\"myttest-8gu57so0bd9f9e8a\",\"offset\":10,\"limit\":5,\"searchkey\":\"func\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetScfListRejectsBlankEnv() throws Exception {
    createScfService(mock(WxOpenService.class)).getScfList("");
  }

  @Test
  public void testGetTriggers() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbScfService scfService = createScfService(openService);

    String url = WxOpenComponentTcbScfService.API_GET_TRIGGERS + TOKEN_PARAM;
    String expectedBody = "{\"funcname\":\"testfunc\",\"env\":\"test-env1\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"triggers\":[{\"trigger_name\":\"myTrigger\","
        + "\"config\":\"0 0 2 1 * * *\",\"type\":\"timer\"}]}");

    WxOpenTcbScfTriggersResult result = scfService.getTriggers("test-env1", "testfunc");
    assertTrue(result.isSuccess());
    assertEquals(result.getTriggers().size(), 1);
    assertEquals(result.getTriggers().get(0).getTriggerName(), "myTrigger");
    assertEquals(result.getTriggers().get(0).getConfig(), "0 0 2 1 * * *");
    assertEquals(result.getTriggers().get(0).getType(), "timer");
    verify(openService).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetTriggersRejectsBlankFuncName() throws Exception {
    createScfService(mock(WxOpenService.class)).getTriggers("test-env1", " ");
  }

  @Test
  public void testBatchUpdateTriggers() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbScfService scfService = createScfService(openService);

    String url = WxOpenComponentTcbScfService.API_BATCH_UPDATE_TRIGGERS + TOKEN_PARAM;
    String expectedBody = "{\"funcname\":\"testfunc\",\"envs\":[\"test-env1\",\"test-env2\"],"
      + "\"triggers\":[{\"trigger_name\":\"trigger_name1\",\"config\":\"0 0 2 2 * * *\",\"type\":\"Timer\"}]}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"err_list\":[{\"env\":\"test-env2\",\"errmsg\":\"can't find the env\"}]}");

    WxOpenTcbBatchUpdateTriggersResult result = scfService.batchUpdateTriggers(
      "testfunc",
      Arrays.asList("test-env1", "test-env2"),
      Collections.singletonList(WxOpenTcbScfTrigger.builder()
        .triggerName("trigger_name1")
        .type("Timer")
        .config("0 0 2 2 * * *")
        .build()));
    assertTrue(result.isSuccess());
    assertEquals(result.getErrList().size(), 1);
    assertEquals(result.getErrList().get(0).getEnv(), "test-env2");
    assertEquals(result.getErrList().get(0).getErrmsg(), "can't find the env");
    verify(openService).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testBatchUpdateTriggersRejectsIncompleteTrigger() throws Exception {
    createScfService(mock(WxOpenService.class)).batchUpdateTriggers(WxOpenTcbBatchUpdateTriggersRequest.builder()
      .funcName("testfunc")
      .envs(Collections.singletonList("env-1"))
      .triggers(Collections.singletonList(WxOpenTcbScfTrigger.builder().triggerName("t1").build()))
      .build());
  }

  @Test
  public void testBatchUploadScfCodeAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbScfService scfService = createScfService(openService);

    String url = WxOpenComponentTcbScfService.API_BATCH_UPLOAD_SCF_CODE + TOKEN_PARAM;
    String expectedBody = "{\"functionname\":\"testfunc\",\"envs\":[\"env-1\",\"env-2\"],\"zipfile\":\"UEsDB-code\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"fail_list\":[{\"env\":\"env-2\",\"errormsg\":\"not found\"}]}")
      .thenThrow(new WxErrorException(new WxError(40097, "bad zipfile UEsDB-code")));

    WxOpenTcbBatchUploadScfCodeRequest request = WxOpenTcbBatchUploadScfCodeRequest.builder()
      .functionName("testfunc")
      .envs(Arrays.asList("env-1", "env-2"))
      .zipFile("UEsDB-code")
      .build();
    assertFalse(request.toString().contains("UEsDB-code"));

    WxOpenTcbBatchUploadScfCodeResult result = scfService.batchUploadScfCode(request);
    assertTrue(result.isSuccess());
    assertEquals(result.getFailList().size(), 1);
    assertEquals(result.getFailList().get(0).getEnv(), "env-2");
    assertEquals(result.getFailList().get(0).getErrormsg(), "not found");

    try {
      scfService.batchUploadScfCode("testfunc", Arrays.asList("env-1", "env-2"), "UEsDB-code");
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("UEsDB-code"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testBatchUploadScfCodeRejectsMissingZip() throws Exception {
    createScfService(mock(WxOpenService.class)).batchUploadScfCode(
      "testfunc", Collections.singletonList("env-1"), " ");
  }

  @Test
  public void testSensitiveRequestAndRuntimeExceptionSanitization() throws Exception {
    for (String sensitiveUrl : Arrays.asList(
      WxOpenComponentTcbScfService.API_BATCH_UPLOAD_SCF,
      WxOpenComponentTcbScfService.API_UPDATE_SCF_CONFIG,
      WxOpenComponentTcbScfService.API_BATCH_UPLOAD_SCF_CODE,
      WxOpenComponentTcbScfService.API_INVOKE_CLOUD_FUNCTION
    )) {
      assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(sensitiveUrl));
      assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(sensitiveUrl + TOKEN_PARAM));
    }
    assertFalse(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentTcbScfService.API_GET_SCF_LIST + TOKEN_PARAM));

    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbScfService scfService = createScfService(openService);
    when(openService.post(anyString(), anyString()))
      .thenThrow(new WxRuntimeException("transport failed secret-scf-payload"));

    try {
      scfService.batchUploadScf(WxOpenTcbBatchUploadScfRequest.builder()
        .functionName("testfunc")
        .envs(Collections.singletonList("env-1"))
        .zipFile("secret-scf-payload")
        .build());
      fail("预期抛出脱敏后的 RuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-scf-payload"));
      assertNull(e.getCause());
    }

    try {
      scfService.updateScfConfig(WxOpenTcbUpdateScfConfigRequest.builder()
        .env("env-1")
        .functionName("testfunc")
        .environmentVariables(Collections.singletonList(
          WxOpenTcbUpdateScfConfigRequest.EnvironmentVariable.builder()
            .key("API_SECRET")
            .value("secret-scf-payload")
            .build()))
        .build());
      fail("预期抛出脱敏后的 RuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-scf-payload"));
      assertNull(e.getCause());
    }

    try {
      scfService.batchUploadScfCode("testfunc", Collections.singletonList("env-1"), "secret-scf-payload");
      fail("预期抛出脱敏后的 RuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-scf-payload"));
      assertNull(e.getCause());
    }
  }

  @Test
  public void testInvokeCloudFunctionAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbScfService scfService = createScfService(openService);

    String url = WxOpenComponentTcbScfService.API_INVOKE_CLOUD_FUNCTION + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"env-1\",\"name\":\"login\",\"req_data\":\"{\\\"key\\\":\\\"secret-req\\\"}\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"resp_data\":\"{\\\"result\\\":\\\"secret-resp\\\"}\"}")
      .thenThrow(new WxErrorException(new WxError(40097, "invalid secret-req")))
      .thenThrow(new WxRuntimeException("transport failed secret-req"));

    WxOpenTcbInvokeCloudFunctionResult result =
      scfService.invokeCloudFunction("env-1", "login", "{\"key\":\"secret-req\"}");
    assertTrue(result.isSuccess());
    assertEquals(result.getRespData(), "{\"result\":\"secret-resp\"}");
    assertFalse(result.toString().contains("secret-resp"));
    verify(openService).post(url, expectedBody);
    assertTrue(WxOpenComponentTcbScfService.class.getMethod("invokeCloudFunction",
      String.class, String.class, String.class).isDefault());

    try {
      scfService.invokeCloudFunction("env-1", "login", "{\"key\":\"secret-req\"}");
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("secret-req"));
      assertNull(e.getCause());
    }

    try {
      scfService.invokeCloudFunction("env-1", "login", "{\"key\":\"secret-req\"}");
      fail("预期抛出脱敏后的 RuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-req"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testInvokeCloudFunctionRejectsBlankReqData() throws Exception {
    createScfService(mock(WxOpenService.class)).invokeCloudFunction("env-1", "login", " ");
  }
}
