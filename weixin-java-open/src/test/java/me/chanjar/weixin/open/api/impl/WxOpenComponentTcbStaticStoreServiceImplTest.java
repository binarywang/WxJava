package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.open.api.WxOpenComponentTcbStaticStoreService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDescribeStaticStoreResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbStaticFileListRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbStaticFileListResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbStaticUploadFileResult;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台第三方平台批量代云开发静态网站管理接口单元测试.
 */
public class WxOpenComponentTcbStaticStoreServiceImplTest {
  private static final String TOKEN_PARAM = "?access_token=component-token";

  private WxOpenComponentTcbStaticStoreService createStaticStoreService(WxOpenService openService) {
    WxOpenInMemoryConfigStorage storage = new WxOpenInMemoryConfigStorage();
    storage.updateComponentAccessToken("component-token", 7200);
    when(openService.getWxOpenConfigStorage()).thenReturn(storage);
    return new WxOpenComponentServiceImpl(openService).getTcbService().getStaticStoreService();
  }

  @Test
  public void testDescribeStaticStoreSupportsBothDataCases() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbStaticStoreService staticStoreService = createStaticStoreService(openService);

    String url = WxOpenComponentTcbStaticStoreService.API_DESCRIBE_STATIC_STORE + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"test-env1\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"Data\":[{\"env\":\"myttest-8gu57so0bd9f9e8a\","
        + "\"domain\":\"myttest.tcloudbaseapp.com\",\"bucket\":\"b8b3-static\",\"regoin\":\"ap-shanghai\",\"status\":\"online\"}]}")
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"data\":[{\"env\":\"myttest-2\","
        + "\"domain\":\"myttest2.tcloudbaseapp.com\",\"bucket\":\"b8b3-2\",\"regoin\":\"ap-shanghai\",\"status\":\"online\"}]}");

    WxOpenTcbDescribeStaticStoreResult upper = staticStoreService.describeStaticStore("test-env1");
    assertTrue(upper.isSuccess());
    assertEquals(upper.getData().size(), 1);
    assertEquals(upper.getData().get(0).getRegoin(), "ap-shanghai");
    assertEquals(upper.getData().get(0).getStatus(), "online");

    WxOpenTcbDescribeStaticStoreResult lower = staticStoreService.describeStaticStore("test-env1");
    assertTrue(lower.isSuccess());
    assertEquals(lower.getData().size(), 1);
    assertEquals(lower.getData().get(0).getEnv(), "myttest-2");

    verify(openService, org.mockito.Mockito.times(2)).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testDescribeStaticStoreRejectsBlankEnv() throws Exception {
    createStaticStoreService(mock(WxOpenService.class)).describeStaticStore(" ");
  }

  @Test
  public void testCreateStaticStore() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbStaticStoreService staticStoreService = createStaticStoreService(openService);

    String url = WxOpenComponentTcbStaticStoreService.API_CREATE_STATIC_STORE + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"test-env1\"}";
    when(openService.post(url, expectedBody)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxOpenResult result = staticStoreService.createStaticStore("test-env1");
    assertTrue(result.isSuccess());
    verify(openService).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testCreateStaticStoreRejectsBlankEnv() throws Exception {
    createStaticStoreService(mock(WxOpenService.class)).createStaticStore("");
  }

  @Test
  public void testGetStaticUploadFileLinkAndSanitization() throws Exception {
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentTcbStaticStoreService.API_STATIC_UPLOAD_FILE));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentTcbStaticStoreService.API_STATIC_UPLOAD_FILE + TOKEN_PARAM));
    assertFalse(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentTcbStaticStoreService.API_CREATE_STATIC_STORE + TOKEN_PARAM));

    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbStaticStoreService staticStoreService = createStaticStoreService(openService);

    String url = WxOpenComponentTcbStaticStoreService.API_STATIC_UPLOAD_FILE + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"myttest-8gu57so0bd9f9e8a\",\"filename\":\"zcy.py\"}";
    String signedUrl = "https://b8b3-static.cos.ap-shanghai.myqcloud.com/zcy.py?sign=secret-static-sig";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"signed_url\":\"" + signedUrl + "\",\"token\":\"secret-static-token\"}")
      .thenThrow(new WxErrorException(new WxError(40097, "failed secret-static-token")))
      .thenThrow(new WxRuntimeException("transport secret-static-sig"));

    WxOpenTcbStaticUploadFileResult result = staticStoreService.getStaticUploadFileLink(
      "myttest-8gu57so0bd9f9e8a", "zcy.py");
    assertTrue(result.isSuccess());
    assertEquals(result.getSignedUrl(), signedUrl);
    assertEquals(result.getToken(), "secret-static-token");
    assertFalse(result.toString().contains("secret-static-sig"));
    assertFalse(result.toString().contains("secret-static-token"));

    try {
      staticStoreService.getStaticUploadFileLink("myttest-8gu57so0bd9f9e8a", "zcy.py");
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("secret-static-token"));
    }

    try {
      staticStoreService.getStaticUploadFileLink("myttest-8gu57so0bd9f9e8a", "zcy.py");
      fail("预期抛出脱敏后的 WxRuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-static-sig"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetStaticUploadFileLinkRejectsBlankFileName() throws Exception {
    createStaticStoreService(mock(WxOpenService.class)).getStaticUploadFileLink("env-1", " ");
  }

  @Test
  public void testGetStaticFileList() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbStaticStoreService staticStoreService = createStaticStoreService(openService);

    String url = WxOpenComponentTcbStaticStoreService.API_STATIC_FILE_LIST + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"test-env1\",\"prefix\":\"static/\",\"delimiter\":\"/\",\"marker\":\"m1\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"contents\":[{\"key\":\"index.html\",\"last_modified\":\"2020-12-04T08:56:59.000Z\","
        + "\"md5\":\"6f58c139\",\"size\":\"554\"}],\"is_truncated\":false}");

    WxOpenTcbStaticFileListResult result = staticStoreService.getStaticFileList(
      WxOpenTcbStaticFileListRequest.builder()
        .env("test-env1")
        .prefix("static/")
        .delimiter("/")
        .marker("m1")
        .build());
    assertTrue(result.isSuccess());
    assertEquals(result.getIsTruncated(), Boolean.FALSE);
    assertEquals(result.getContents().size(), 1);
    assertEquals(result.getContents().get(0).getKey(), "index.html");
    assertEquals(result.getContents().get(0).getLastModified(), "2020-12-04T08:56:59.000Z");
    assertEquals(result.getContents().get(0).getMd5(), "6f58c139");
    assertEquals(result.getContents().get(0).getSize(), "554");
    verify(openService).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetStaticFileListRejectsBlankEnv() throws Exception {
    createStaticStoreService(mock(WxOpenService.class)).getStaticFileList(" ");
  }
}
