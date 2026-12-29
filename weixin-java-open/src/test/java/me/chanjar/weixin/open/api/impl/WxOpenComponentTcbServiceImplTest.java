package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvRequest;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvResponse;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCreateTcbEnvResult;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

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
}
