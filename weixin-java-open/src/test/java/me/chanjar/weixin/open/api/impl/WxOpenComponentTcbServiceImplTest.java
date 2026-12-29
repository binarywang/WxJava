package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvRequest;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvResponse;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCloudRunCodeDetail;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCloudRunEnvsResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCloudRunEsInfo;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCloudRunImageInfo;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCloudRunServerVersionResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCloudRunVpcInfo;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCreateCloudRunEnvRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCreateCloudRunEnvResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCreateCloudRunServerVersionRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCreateTcbEnvResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenDeleteCloudRunServerVersionRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenDeleteCloudRunServerVersionResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenEstablishCloudRunServerRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenReleaseCloudRunVersionRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenReleaseCloudRunVersionResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenRollUpdateCloudRunServerVersionRequest;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台第三方平台批量代云开发与云托管批处理接口单元测试.
 */
public class WxOpenComponentTcbServiceImplTest {
  private static final String TOKEN_PARAM = "?access_token=component-token";

  private WxOpenComponentServiceImpl createComponentService(WxOpenService openService) {
    WxOpenInMemoryConfigStorage storage = new WxOpenInMemoryConfigStorage();
    storage.updateComponentAccessToken("component-token", 7200);
    when(openService.getWxOpenConfigStorage()).thenReturn(storage);
    return new WxOpenComponentServiceImpl(openService);
  }

  @Test
  public void testCreateEnv() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentServiceImpl componentService = createComponentService(openService);
    WxOpenComponentTcbService tcbService = componentService.getTcbService();

    String url = WxOpenComponentTcbService.API_CREATE_ENV + TOKEN_PARAM;
    when(openService.post(url, "{\"alias\":\"mytestenv\"}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"tranid\":\"20201030189770\",\"env\":\"mytestenv-7gfwxe92efb3aa38\"}");
    when(openService.post(url, "{\"alias\":\"mytestenv\",\"EnvType\":\"run\"}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"tranid\":\"20201030189771\",\"env\":\"mytestenv-run\"}");

    WxOpenCreateTcbEnvResult first = tcbService.createEnv("mytestenv");
    assertTrue(first.isSuccess());
    assertEquals(first.getTranId(), "20201030189770");
    assertEquals(first.getEnv(), "mytestenv-7gfwxe92efb3aa38");

    WxOpenCreateTcbEnvResult second = tcbService.createEnv("mytestenv", "run");
    assertTrue(second.isSuccess());
    assertEquals(second.getEnv(), "mytestenv-run");

    verify(openService).post(url, "{\"alias\":\"mytestenv\"}");
    verify(openService).post(url, "{\"alias\":\"mytestenv\",\"EnvType\":\"run\"}");
    assertTrue(WxOpenComponentService.class.getMethod("getTcbService").isDefault());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testCreateEnvRejectsBlankAlias() throws Exception {
    createComponentService(mock(WxOpenService.class)).getTcbService().createEnv(" ");
  }

  @Test
  public void testBatchUnshareEnv() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbService tcbService = createComponentService(openService).getTcbService();

    String url = WxOpenComponentTcbService.API_BATCH_UNSHARE_ENV + TOKEN_PARAM;
    String expectedBody =
      "{\"data\":[{\"env\":\"test-env-6gni9ity244a6ea3\",\"appids\":[\"wx5fe6bb43205e9e07\",\"wx075cf85bf347b7df\"]}],\"source_type\":1}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"err_list\":[{\"env\":\"test-env-6gni9ity244a6ea3\",\"appid\":\"wx5fe6bb43205e9e07\",\"errmsg\":\"invalid appid\"}]}");

    ShareCloudBaseEnvRequest request = ShareCloudBaseEnvRequest.builder()
      .sourceType(1)
      .data(Collections.singletonList(ShareCloudBaseEnvRequest.DataDTO.builder()
        .env("test-env-6gni9ity244a6ea3")
        .appids(Arrays.asList("wx5fe6bb43205e9e07", "wx075cf85bf347b7df"))
        .build()))
      .build();

    ShareCloudBaseEnvResponse response = tcbService.batchUnshareEnv(request);
    assertTrue(response.isSuccess());
    assertEquals(response.getErrList().size(), 1);
    assertEquals(response.getErrList().get(0).getAppid(), "wx5fe6bb43205e9e07");
    assertEquals(response.getErrList().get(0).getErrmsg(), "invalid appid");
    verify(openService).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testBatchUnshareEnvRejectsMissingSourceType() throws Exception {
    ShareCloudBaseEnvRequest request = ShareCloudBaseEnvRequest.builder()
      .data(Collections.singletonList(ShareCloudBaseEnvRequest.DataDTO.builder()
        .env("env-1")
        .appids(Collections.singletonList("wx123"))
        .build()))
      .build();
    createComponentService(mock(WxOpenService.class)).getTcbService().batchUnshareEnv(request);
  }

  @Test
  public void testDescribeCloudBaseRunEnvs() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbService tcbService = createComponentService(openService).getTcbService();

    String url = WxOpenComponentTcbService.API_DESCRIBE_CLOUD_BASE_RUN_ENVS + TOKEN_PARAM;
    String json = "{\"errcode\":0,\"errmsg\":\"ok\",\"env_list\":[{\"env_id\":\"wxc47dec912cf1b447-qd-5a17787412\","
      + "\"source\":\"miniapp\",\"alias\":\"wxc47dec912cf1b447-qd\",\"create_time\":\"2021-12-16 15:06:52\","
      + "\"update_time\":\"2021-12-16 15:06:58\",\"status\":\"NORMAL\","
      + "\"databases\":[{\"instance_id\":\"db-1\",\"status\":\"RUNNING\",\"region\":\"ap-shanghai\"}],"
      + "\"storages\":[{\"region\":\"ap-shanghai\",\"bucket\":\"bucket-1\",\"cdn_domain\":\"cdn.example.com\",\"app_id\":\"1308820263\"}],"
      + "\"functions\":[{\"namespace\":\"default\",\"region\":\"ap-shanghai\"}],"
      + "\"log_services\":[{\"logset_name\":\"logset-1\",\"logset_id\":\"id-1\",\"topic_name\":\"topic-1\",\"topic_id\":\"tid-1\",\"region\":\"ap-shanghai\"}],"
      + "\"static_storages\":[{\"static_domain\":\"static.example.com\",\"default_dir_name\":\"/\",\"status\":\"online\",\"region\":\"ap-shanghai\",\"bucket\":\"static-b\"}],"
      + "\"is_auto_degrade\":false,\"env_channel\":\"wxrun\",\"pay_mode\":\"postpaid\",\"is_default\":true,\"region\":\"ap-shanghai\","
      + "\"tags\":[{\"key\":\"env\",\"value\":\"prod\"}],"
      + "\"custom_log_services\":[{\"cls_region\":\"ap-shanghai\",\"cls_logset_id\":\"cls-1\",\"cls_topic_id\":\"clst-1\",\"create_time\":\"2022-01-01\"}]}]}";
    when(openService.post(url, "{}")).thenReturn(json);

    WxOpenCloudRunEnvsResult result = tcbService.describeCloudBaseRunEnvs();
    assertTrue(result.isSuccess());
    assertEquals(result.getEnvList().size(), 1);
    WxOpenCloudRunEnvsResult.EnvInfo env = result.getEnvList().get(0);
    assertEquals(env.getEnvId(), "wxc47dec912cf1b447-qd-5a17787412");
    assertEquals(env.getEnvChannel(), "wxrun");
    assertEquals(env.getPayMode(), "postpaid");
    assertEquals(env.getIsDefault(), Boolean.TRUE);
    assertEquals(env.getDatabases().get(0).getInstanceId(), "db-1");
    assertEquals(env.getStorages().get(0).getCdnDomain(), "cdn.example.com");
    assertEquals(env.getFunctions().get(0).getNamespace(), "default");
    assertEquals(env.getLogServices().get(0).getTopicId(), "tid-1");
    assertEquals(env.getStaticStorages().get(0).getStaticDomain(), "static.example.com");
    assertEquals(env.getTags().get(0).getKey(), "env");
    assertEquals(env.getCustomLogServices().get(0).getClsLogsetId(), "cls-1");
    verify(openService).post(url, "{}");
  }

  @Test
  public void testCreateCloudBaseRunEnv() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbService tcbService = createComponentService(openService).getTcbService();

    String url = WxOpenComponentTcbService.API_CREATE_CLOUD_BASE_RUN_ENV + TOKEN_PARAM;
    when(openService.post(url, "{\"alias\":\"testapi\"}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"env_id\":\"testapi-xxxxsdffsewr\",\"tran_id\":\"tran-1\"}");
    when(openService.post(url, "{\"alias\":\"testapi\",\"vpc_id\":\"vpc-1\",\"sub_net_ids\":[\"sub-1\"]}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"env_id\":\"testapi-vpc\",\"tran_id\":\"tran-2\"}");

    WxOpenCreateCloudRunEnvResult first = tcbService.createCloudBaseRunEnv("testapi");
    assertTrue(first.isSuccess());
    assertEquals(first.getEnvId(), "testapi-xxxxsdffsewr");
    assertEquals(first.getTranId(), "tran-1");

    WxOpenCreateCloudRunEnvResult second = tcbService.createCloudBaseRunEnv(WxOpenCreateCloudRunEnvRequest.builder()
      .alias("testapi")
      .vpcId("vpc-1")
      .subNetIds(Collections.singletonList("sub-1"))
      .build());
    assertTrue(second.isSuccess());
    assertEquals(second.getEnvId(), "testapi-vpc");
    assertEquals(second.getTranId(), "tran-2");

    verify(openService).post(url, "{\"alias\":\"testapi\"}");
    verify(openService).post(url, "{\"alias\":\"testapi\",\"vpc_id\":\"vpc-1\",\"sub_net_ids\":[\"sub-1\"]}");
  }

  @Test
  public void testEstablishCloudBaseRunServerAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbService tcbService = createComponentService(openService).getTcbService();

    String url = WxOpenComponentTcbService.API_ESTABLISH_CLOUD_BASE_RUN_SERVER + TOKEN_PARAM;
    String expectedBody =
      "{\"env_id\":\"test-6gxk23no5605e14f\",\"service_name\":\"ss1\",\"is_public\":true,\"remark\":\"test\"}";
    when(openService.post(url, expectedBody)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxOpenEstablishCloudRunServerRequest request = WxOpenEstablishCloudRunServerRequest.builder()
      .envId("test-6gxk23no5605e14f")
      .serviceName("ss1")
      .isPublic(true)
      .remark("test")
      .build();
    WxOpenResult result = tcbService.establishCloudBaseRunServer(request);
    assertTrue(result.isSuccess());
    verify(openService).post(url, expectedBody);
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(url));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentTcbService.API_ESTABLISH_CLOUD_BASE_RUN_SERVER));

    WxOpenCloudRunEsInfo esInfo = WxOpenCloudRunEsInfo.builder()
      .id(1L).secretName("es-secret").ip("127.0.0.1").port(9200).index("idx")
      .account("es-user").password("es-pass-123").build();
    assertFalse(esInfo.toString().contains("es-pass-123"));
    assertFalse(esInfo.toString().contains("es-user"));

    WxOpenEstablishCloudRunServerRequest withSecrets = WxOpenEstablishCloudRunServerRequest.builder()
      .envId("test-6gxk23no5605e14f")
      .serviceName("ss2")
      .isPublic(false)
      .esInfo(esInfo)
      .vpcInfo(WxOpenCloudRunVpcInfo.builder().vpcId("vpc-1").subnetIds(Collections.singletonList("sub-1")).build())
      .build();
    assertFalse(withSecrets.toString().contains("es-pass-123"));

    when(openService.post(url,
      "{\"env_id\":\"test-6gxk23no5605e14f\",\"service_name\":\"ss2\",\"is_public\":false,"
        + "\"es_info\":{\"id\":1,\"secret_name\":\"es-secret\",\"ip\":\"127.0.0.1\",\"port\":9200,"
        + "\"index\":\"idx\",\"account\":\"es-user\",\"password\":\"es-pass-123\"},"
        + "\"vpc_info\":{\"vpc_id\":\"vpc-1\",\"subnet_ids\":[\"sub-1\"]}}"))
      .thenThrow(new WxErrorException(new WxError(40097, "bad es password es-pass-123")))
      .thenThrow(new WxRuntimeException("transport failed es-pass-123"));
    try {
      tcbService.establishCloudBaseRunServer(withSecrets);
      fail("Expected sanitized failure");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("es-pass-123"));
      assertNull(e.getCause());
    }
    try {
      tcbService.establishCloudBaseRunServer(withSecrets);
      fail("Expected sanitized runtime failure");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("es-pass-123"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testEstablishCloudBaseRunServerRejectsMissingIsPublic() throws Exception {
    createComponentService(mock(WxOpenService.class)).getTcbService()
      .establishCloudBaseRunServer(WxOpenEstablishCloudRunServerRequest.builder()
        .envId("env-1")
        .serviceName("svc")
        .build());
  }

  @Test
  public void testCreateCloudBaseRunServerVersionAndSanitization() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbService tcbService = createComponentService(openService).getTcbService();

    String url = WxOpenComponentTcbService.API_CREATE_CLOUD_BASE_RUN_SERVER_VERSION + TOKEN_PARAM;
    String expectedBody =
      "{\"env_id\":\"test-6gxk23no5605e14f\",\"upload_type\":\"repository\",\"flow_ratio\":0,"
        + "\"cpu\":0.25,\"mem\":0.5,\"min_num\":0,\"max_num\":1,\"policy_type\":\"cpu\",\"policy_threshold\":60,"
        + "\"container_port\":80,\"server_name\":\"test\",\"repository_type\":\"github\","
        + "\"dockerfile_path\":\"Dockerfile\",\"env_params\":\"{\\\"API_KEY\\\":\\\"secret-val\\\"}\","
        + "\"repository\":\"test/wx-container-demo\",\"branch\":\"main\","
        + "\"code_detail\":{\"name\":{\"name\":\"wx-container-demo\",\"full_name\":\"test/wx-container-demo\"}},"
        + "\"image_secret_info\":{\"registry_server\":\"ccr.ccs.tencentyun.com\",\"password\":\"reg-pass\"},"
        + "\"has_dockerfile\":1}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"result\":\"succ\",\"version_name\":\"ss-012\",\"run_id\":\"1mz98HwJmGdACf\"}")
      .thenThrow(new WxErrorException(new WxError(40097, "invalid secret reg-pass")))
      .thenThrow(new WxRuntimeException("runtime secret-val"));

    WxOpenCreateCloudRunServerVersionRequest.ImageSecretInfo secretInfo =
      WxOpenCreateCloudRunServerVersionRequest.ImageSecretInfo.builder()
        .registryServer("ccr.ccs.tencentyun.com")
        .password("reg-pass")
        .build();
    assertFalse(secretInfo.toString().contains("reg-pass"));

    WxOpenCreateCloudRunServerVersionRequest request = WxOpenCreateCloudRunServerVersionRequest.builder()
      .envId("test-6gxk23no5605e14f")
      .uploadType("repository")
      .flowRatio(0)
      .cpu(0.25)
      .mem(0.5)
      .minNum(0)
      .maxNum(1)
      .policyType("cpu")
      .policyThreshold(60)
      .containerPort(80)
      .serverName("test")
      .repositoryType("github")
      .dockerfilePath("Dockerfile")
      .envParams("{\"API_KEY\":\"secret-val\"}")
      .repository("test/wx-container-demo")
      .branch("main")
      .codeDetail(WxOpenCloudRunCodeDetail.builder()
        .name(WxOpenCloudRunCodeDetail.RepoName.builder()
          .name("wx-container-demo")
          .fullName("test/wx-container-demo")
          .build())
        .build())
      .imageSecretInfo(secretInfo)
      .hasDockerfile(1)
      .build();
    assertFalse(request.toString().contains("secret-val"));

    WxOpenCloudRunServerVersionResult result = tcbService.createCloudBaseRunServerVersion(request);
    assertTrue(result.isSuccess());
    assertEquals(result.getResult(), "succ");
    assertEquals(result.getVersionName(), "ss-012");
    assertEquals(result.getRunId(), "1mz98HwJmGdACf");
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(url));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentTcbService.API_CREATE_CLOUD_BASE_RUN_SERVER_VERSION));

    try {
      tcbService.createCloudBaseRunServerVersion(request);
      fail("Expected sanitized failure");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("reg-pass"));
      assertNull(e.getCause());
    }
    try {
      tcbService.createCloudBaseRunServerVersion(request);
      fail("Expected sanitized runtime failure");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-val"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testCreateCloudBaseRunServerVersionRejectsMissingRequired() throws Exception {
    createComponentService(mock(WxOpenService.class)).getTcbService()
      .createCloudBaseRunServerVersion(WxOpenCreateCloudRunServerVersionRequest.builder()
        .envId("env-1")
        .uploadType("image")
        .build());
  }

  @Test
  public void testRollUpdateCloudBaseRunServerVersion() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbService tcbService = createComponentService(openService).getTcbService();

    String url = WxOpenComponentTcbService.API_ROLL_UPDATE_CLOUD_BASE_RUN_SERVER_VERSION + TOKEN_PARAM;
    String expectedBody =
      "{\"env_id\":\"test-6gxk23no5605e14f\",\"version_name\":\"ss-003\",\"upload_type\":\"image\","
        + "\"flow_ratio\":100,\"cpu\":0.25,\"mem\":0.5,\"min_num\":0,\"max_num\":1,"
        + "\"policy_type\":\"cpu\",\"policy_threshold\":\"50\",\"env_params\":\"{\\\"TOKEN\\\":\\\"sec\\\"}\","
        + "\"container_port\":80,\"server_name\":\"ss\","
        + "\"image_info\":{\"repository_name\":\"repo\",\"is_public\":true,\"tag_name\":\"v1\"},"
        + "\"custom_logs\":\"stdout\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"result\":\"succ\",\"run_id\":\"1mz9GjJgyY53bh\"}")
      .thenThrow(new WxErrorException(new WxError(40097, "invalid env_params sec")))
      .thenThrow(new WxRuntimeException("runtime error sec"));

    WxOpenRollUpdateCloudRunServerVersionRequest request = WxOpenRollUpdateCloudRunServerVersionRequest.builder()
      .envId("test-6gxk23no5605e14f")
      .versionName("ss-003")
      .uploadType("image")
      .flowRatio(100)
      .cpu(0.25)
      .mem(0.5)
      .minNum(0)
      .maxNum(1)
      .policyType("cpu")
      .policyThreshold("50")
      .envParams("{\"TOKEN\":\"sec\"}")
      .containerPort(80)
      .serverName("ss")
      .imageInfo(WxOpenCloudRunImageInfo.builder().repositoryName("repo").isPublic(true).tagName("v1").build())
      .customLogs("stdout")
      .build();
    assertFalse(request.toString().contains("sec"));

    WxOpenCloudRunServerVersionResult result = tcbService.rollUpdateCloudBaseRunServerVersion(request);
    assertTrue(result.isSuccess());
    assertEquals(result.getResult(), "succ");
    assertEquals(result.getRunId(), "1mz9GjJgyY53bh");
    verify(openService).post(url, expectedBody);
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(url));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentTcbService.API_ROLL_UPDATE_CLOUD_BASE_RUN_SERVER_VERSION));

    try {
      tcbService.rollUpdateCloudBaseRunServerVersion(request);
      fail("Expected sanitized failure");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("sec"));
      assertNull(e.getCause());
    }
    try {
      tcbService.rollUpdateCloudBaseRunServerVersion(request);
      fail("Expected sanitized runtime failure");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("sec"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRollUpdateRejectsBlankVersionName() throws Exception {
    createComponentService(mock(WxOpenService.class)).getTcbService()
      .rollUpdateCloudBaseRunServerVersion(WxOpenRollUpdateCloudRunServerVersionRequest.builder()
        .envId("env-1")
        .versionName(" ")
        .build());
  }

  @Test
  public void testDeleteCloudBaseRunServerVersion() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbService tcbService = createComponentService(openService).getTcbService();

    String url = WxOpenComponentTcbService.API_DELETE_CLOUD_BASE_RUN_SERVER_VERSION + TOKEN_PARAM;
    String expectedBody =
      "{\"env_id\":\"test-6gxk23no5605e14f\",\"server_name\":\"test\",\"version_name\":\"test-012\","
        + "\"is_delete_server\":true,\"is_delete_image\":false}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"result\":\"succ\"}");

    WxOpenDeleteCloudRunServerVersionResult result = tcbService.deleteCloudBaseRunServerVersion(
      WxOpenDeleteCloudRunServerVersionRequest.builder()
        .envId("test-6gxk23no5605e14f")
        .serverName("test")
        .versionName("test-012")
        .isDeleteServer(true)
        .isDeleteImage(false)
        .build());
    assertTrue(result.isSuccess());
    assertEquals(result.getResult(), "succ");
    verify(openService).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testDeleteCloudBaseRunServerVersionRejectsBlankServerName() throws Exception {
    createComponentService(mock(WxOpenService.class)).getTcbService()
      .deleteCloudBaseRunServerVersion(WxOpenDeleteCloudRunServerVersionRequest.builder()
        .envId("env-1")
        .serverName("")
        .versionName("v1")
        .build());
  }

  @Test
  public void testReleaseCloudBaseRunVersion() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbService tcbService = createComponentService(openService).getTcbService();

    String url = WxOpenComponentTcbService.API_RELEASE_CLOUD_BASE_RUN_VERSION + TOKEN_PARAM;
    String expectedBody = "{\"env_id\":\"test-6gxk23no5605e14f\",\"server_name\":\"ss\",\"release_version\":\"ss-006\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"result\":\"success\",\"release_order_id\":26182}");

    WxOpenReleaseCloudRunVersionResult result =
      tcbService.releaseCloudBaseRunVersion("test-6gxk23no5605e14f", "ss", "ss-006");
    assertTrue(result.isSuccess());
    assertEquals(result.getResult(), "success");
    assertEquals(result.getReleaseOrderId(), Long.valueOf(26182L));
    verify(openService).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testReleaseCloudBaseRunVersionRejectsBlankReleaseVersion() throws Exception {
    createComponentService(mock(WxOpenService.class)).getTcbService()
      .releaseCloudBaseRunVersion(WxOpenReleaseCloudRunVersionRequest.builder()
        .envId("env-1")
        .serverName("ss")
        .releaseVersion(" ")
        .build());
  }
}
