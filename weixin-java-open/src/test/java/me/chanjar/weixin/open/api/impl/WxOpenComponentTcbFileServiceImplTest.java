package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.open.api.WxOpenComponentTcbFileService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchDeleteFileResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchDownloadFileRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchDownloadFileResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbGetBucketRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbGetBucketResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbUploadFileResult;
import org.testng.annotations.Test;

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
 * 开放平台第三方平台批量代云开发文件存储管理接口单元测试.
 */
public class WxOpenComponentTcbFileServiceImplTest {
  private static final String TOKEN_PARAM = "?access_token=component-token";

  private WxOpenComponentTcbFileService createFileService(WxOpenService openService) {
    WxOpenInMemoryConfigStorage storage = new WxOpenInMemoryConfigStorage();
    storage.updateComponentAccessToken("component-token", 7200);
    when(openService.getWxOpenConfigStorage()).thenReturn(storage);
    return new WxOpenComponentServiceImpl(openService).getTcbService().getFileService();
  }

  @Test
  public void testGetUploadFileLinkAndSanitization() throws Exception {
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentTcbFileService.API_UPLOAD_FILE));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentTcbFileService.API_UPLOAD_FILE + TOKEN_PARAM));

    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbFileService fileService = createFileService(openService);

    String url = WxOpenComponentTcbFileService.API_UPLOAD_FILE + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"test2-4a89da\",\"path\":\"this/is/a/example/file.path\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"url\":\"https://cos.ap-shanghai.myqcloud.com/7465/testupload\","
        + "\"token\":\"secret-cos-token\","
        + "\"authorization\":\"q-sign-algorithm=sha1&q-signature=secret-sig\","
        + "\"file_id\":\"cloud://test2-4a89da/testupload\","
        + "\"cos_file_id\":\"HDze32/secret-cos-file-id\"}")
      .thenThrow(new WxErrorException(new WxError(40097, "upload token secret-cos-token")))
      .thenThrow(new WxRuntimeException("transport failed secret-sig"));

    WxOpenTcbUploadFileResult result = fileService.getUploadFileLink("test2-4a89da", "this/is/a/example/file.path");
    assertTrue(result.isSuccess());
    assertEquals(result.getUrl(), "https://cos.ap-shanghai.myqcloud.com/7465/testupload");
    assertEquals(result.getToken(), "secret-cos-token");
    assertEquals(result.getAuthorization(), "q-sign-algorithm=sha1&q-signature=secret-sig");
    assertEquals(result.getFileId(), "cloud://test2-4a89da/testupload");
    assertEquals(result.getCosFileId(), "HDze32/secret-cos-file-id");
    assertFalse(result.toString().contains("secret-cos-token"));
    assertFalse(result.toString().contains("secret-sig"));
    assertFalse(result.toString().contains("https://cos.ap-shanghai"));
    assertTrue(result.toString().contains("cloud://test2-4a89da/testupload"));

    try {
      fileService.getUploadFileLink("test2-4a89da", "this/is/a/example/file.path");
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("secret-cos-token"));
    }

    try {
      fileService.getUploadFileLink("test2-4a89da", "this/is/a/example/file.path");
      fail("预期抛出脱敏后的 WxRuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-sig"));
      assertNull(e.getCause());
    }
    verify(openService, org.mockito.Mockito.times(3)).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetUploadFileLinkRejectsBlankPath() throws Exception {
    createFileService(mock(WxOpenService.class)).getUploadFileLink("env-1", " ");
  }

  @Test
  public void testBatchDeleteFile() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbFileService fileService = createFileService(openService);

    String url = WxOpenComponentTcbFileService.API_BATCH_DELETE_FILE + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"test2-4a89da\",\"fileid_list\":[\"cloud://test2-4a89da.7465/A.png\"]}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"delete_list\":[{\"fileid\":\"cloud://test2-4a89da.7465/A.png\",\"status\":0,\"errmsg\":\"ok\"}]}");

    WxOpenTcbBatchDeleteFileResult result = fileService.batchDeleteFile(
      "test2-4a89da", Collections.singletonList("cloud://test2-4a89da.7465/A.png"));
    assertTrue(result.isSuccess());
    assertEquals(result.getDeleteList().size(), 1);
    assertEquals(result.getDeleteList().get(0).getFileId(), "cloud://test2-4a89da.7465/A.png");
    assertEquals(result.getDeleteList().get(0).getStatus(), Integer.valueOf(0));
    assertEquals(result.getDeleteList().get(0).getErrmsg(), "ok");
    verify(openService).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testBatchDeleteFileRejectsEmptyList() throws Exception {
    createFileService(mock(WxOpenService.class)).batchDeleteFile("env-1", Collections.<String>emptyList());
  }

  @Test
  public void testGetBucket() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbFileService fileService = createFileService(openService);

    String url = WxOpenComponentTcbFileService.API_GET_BUCKET + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"test-env1\",\"prefix\":\"dir/\",\"delimiter\":\"/\",\"marker\":\"a\"}";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"contents\":[{\"key\":\"Dockerfile\",\"last_modified\":\"2020-12-04T08:56:59.000Z\","
        + "\"md5\":\"6f58c139\",\"size\":\"554\"}],\"is_truncated\":false}");

    WxOpenTcbGetBucketResult result = fileService.getBucket(WxOpenTcbGetBucketRequest.builder()
      .env("test-env1")
      .prefix("dir/")
      .delimiter("/")
      .marker("a")
      .build());
    assertTrue(result.isSuccess());
    assertEquals(result.getIsTruncated(), Boolean.FALSE);
    assertEquals(result.getContents().size(), 1);
    assertEquals(result.getContents().get(0).getKey(), "Dockerfile");
    assertEquals(result.getContents().get(0).getLastModified(), "2020-12-04T08:56:59.000Z");
    assertEquals(result.getContents().get(0).getMd5(), "6f58c139");
    assertEquals(result.getContents().get(0).getSize(), "554");
    verify(openService).post(url, expectedBody);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetBucketRejectsBlankEnv() throws Exception {
    createFileService(mock(WxOpenService.class)).getBucket(" ");
  }

  @Test
  public void testBatchDownloadFileAndSanitization() throws Exception {
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(WxOpenComponentTcbFileService.API_BATCH_DOWNLOAD_FILE));
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentTcbFileService.API_BATCH_DOWNLOAD_FILE + TOKEN_PARAM));
    assertFalse(WxOpenServiceAbstractImpl.isSensitiveRequest(
      WxOpenComponentTcbFileService.API_GET_BUCKET + TOKEN_PARAM));

    WxOpenService openService = mock(WxOpenService.class);
    WxOpenComponentTcbFileService fileService = createFileService(openService);

    String url = WxOpenComponentTcbFileService.API_BATCH_DOWNLOAD_FILE + TOKEN_PARAM;
    String expectedBody = "{\"env\":\"test2-4a89da\",\"file_list\":[{\"fileid\":\"cloud://test2/A.png\",\"max_age\":7200}]}";
    String secretUrl = "https://tcb.qcloud.la/A.png?sign=secret-dl-token";
    when(openService.post(url, expectedBody))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"file_list\":[{\"fileid\":\"cloud://test2/A.png\","
        + "\"download_url\":\"" + secretUrl + "\",\"status\":0,\"errmsg\":\"ok\"}]}")
      .thenThrow(new WxErrorException(new WxError(40097, "download failed secret-dl-token")))
      .thenThrow(new WxRuntimeException("runtime secret-dl-token"));

    WxOpenTcbBatchDownloadFileResult result = fileService.batchDownloadFile(
      "test2-4a89da",
      Collections.singletonList(WxOpenTcbBatchDownloadFileRequest.FileDownloadItem.builder()
        .fileId("cloud://test2/A.png")
        .maxAge(7200L)
        .build()));
    assertTrue(result.isSuccess());
    assertEquals(result.getFileList().size(), 1);
    assertEquals(result.getFileList().get(0).getDownloadUrl(), secretUrl);
    assertFalse(result.toString().contains("secret-dl-token"));
    assertFalse(result.getFileList().get(0).toString().contains("secret-dl-token"));

    try {
      fileService.batchDownloadFile(
        "test2-4a89da",
        Collections.singletonList(WxOpenTcbBatchDownloadFileRequest.FileDownloadItem.builder()
          .fileId("cloud://test2/A.png")
          .maxAge(7200L)
          .build()));
      fail("预期抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("secret-dl-token"));
    }

    try {
      fileService.batchDownloadFile(
        "test2-4a89da",
        Collections.singletonList(WxOpenTcbBatchDownloadFileRequest.FileDownloadItem.builder()
          .fileId("cloud://test2/A.png")
          .maxAge(7200L)
          .build()));
      fail("预期抛出脱敏后的 WxRuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("secret-dl-token"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testBatchDownloadFileRejectsMissingMaxAge() throws Exception {
    createFileService(mock(WxOpenService.class)).batchDownloadFile(
      "env-1",
      Collections.singletonList(WxOpenTcbBatchDownloadFileRequest.FileDownloadItem.builder()
        .fileId("cloud://test/a.png")
        .build()));
  }
}
