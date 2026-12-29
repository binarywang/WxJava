package me.chanjar.weixin.open.api.impl;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbFileService;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchDeleteFileResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchDownloadFileRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchDownloadFileResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbGetBucketRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbGetBucketResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbUploadFileResult;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 微信开放平台第三方平台批量代云开发文件存储管理接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@AllArgsConstructor
public class WxOpenComponentTcbFileServiceImpl implements WxOpenComponentTcbFileService {
  private final WxOpenComponentService wxOpenComponentService;

  @Override
  public WxOpenTcbUploadFileResult getUploadFileLink(String env, String path) throws WxErrorException {
    if (StringUtils.isBlank(env) || StringUtils.isBlank(path)) {
      throw new IllegalArgumentException("请提供有效的云环境 ID 和上传路径");
    }
    JsonObject params = new JsonObject();
    params.addProperty("env", env);
    params.addProperty("path", path);
    String response = postSensitiveWithAccessTokenKey(API_UPLOAD_FILE, params.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbUploadFileResult.class);
  }

  @Override
  public WxOpenTcbBatchDeleteFileResult batchDeleteFile(String env, List<String> fileIdList) throws WxErrorException {
    if (StringUtils.isBlank(env) || fileIdList == null || fileIdList.isEmpty()
      || fileIdList.stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("请提供有效的云环境 ID 和非空文件 ID 列表");
    }
    JsonObject params = new JsonObject();
    params.addProperty("env", env);
    params.add("fileid_list", WxOpenGsonBuilder.create().toJsonTree(fileIdList));
    String response = postWithAccessTokenKey(API_BATCH_DELETE_FILE, params.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbBatchDeleteFileResult.class);
  }

  @Override
  public WxOpenTcbGetBucketResult getBucket(String env) throws WxErrorException {
    return getBucket(WxOpenTcbGetBucketRequest.builder().env(env).build());
  }

  @Override
  public WxOpenTcbGetBucketResult getBucket(WxOpenTcbGetBucketRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnv())) {
      throw new IllegalArgumentException("请提供有效的云环境 ID");
    }
    String response = postWithAccessTokenKey(API_GET_BUCKET, WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbGetBucketResult.class);
  }

  @Override
  public WxOpenTcbBatchDownloadFileResult batchDownloadFile(
    String env, List<WxOpenTcbBatchDownloadFileRequest.FileDownloadItem> fileList) throws WxErrorException {
    return batchDownloadFile(WxOpenTcbBatchDownloadFileRequest.builder()
      .env(env)
      .fileList(fileList)
      .build());
  }

  @Override
  public WxOpenTcbBatchDownloadFileResult batchDownloadFile(WxOpenTcbBatchDownloadFileRequest request)
    throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnv())
      || request.getFileList() == null || request.getFileList().isEmpty()) {
      throw new IllegalArgumentException("请提供有效的云环境 ID 和非空文件列表");
    }
    for (WxOpenTcbBatchDownloadFileRequest.FileDownloadItem item : request.getFileList()) {
      if (item == null || StringUtils.isBlank(item.getFileId()) || item.getMaxAge() == null) {
        throw new IllegalArgumentException("每个文件下载请求项均须包含有效的 fileid 和 max_age");
      }
    }
    String response = postSensitiveWithAccessTokenKey(API_BATCH_DOWNLOAD_FILE,
      WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbBatchDownloadFileResult.class);
  }

  protected String postSensitiveWithAccessTokenKey(String url, String postData) throws WxErrorException {
    try {
      return postWithAccessTokenKey(url, postData);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  protected String postWithAccessTokenKey(String url, String postData) throws WxErrorException {
    return wxOpenComponentService.post(url, postData, "access_token");
  }
}
