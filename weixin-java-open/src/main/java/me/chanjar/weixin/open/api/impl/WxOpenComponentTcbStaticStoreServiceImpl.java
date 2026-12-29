package me.chanjar.weixin.open.api.impl;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbStaticStoreService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDescribeStaticStoreResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbStaticFileListRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbStaticFileListResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbStaticUploadFileResult;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信开放平台第三方平台批量代云开发静态网站管理接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@AllArgsConstructor
public class WxOpenComponentTcbStaticStoreServiceImpl implements WxOpenComponentTcbStaticStoreService {
  private final WxOpenComponentService wxOpenComponentService;

  @Override
  public WxOpenTcbDescribeStaticStoreResult describeStaticStore(String env) throws WxErrorException {
    if (StringUtils.isBlank(env)) {
      throw new IllegalArgumentException("请提供有效的云环境 ID");
    }
    JsonObject params = new JsonObject();
    params.addProperty("env", env);
    String response = postWithAccessTokenKey(API_DESCRIBE_STATIC_STORE, params.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbDescribeStaticStoreResult.class);
  }

  @Override
  public WxOpenResult createStaticStore(String env) throws WxErrorException {
    if (StringUtils.isBlank(env)) {
      throw new IllegalArgumentException("请提供有效的云环境 ID");
    }
    JsonObject params = new JsonObject();
    params.addProperty("env", env);
    String response = postWithAccessTokenKey(API_CREATE_STATIC_STORE, params.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenTcbStaticUploadFileResult getStaticUploadFileLink(String env, String fileName)
    throws WxErrorException {
    if (StringUtils.isBlank(env) || StringUtils.isBlank(fileName)) {
      throw new IllegalArgumentException("请提供有效的云环境 ID 和上传文件路径");
    }
    JsonObject params = new JsonObject();
    params.addProperty("env", env);
    params.addProperty("filename", fileName);
    String response = postSensitiveWithAccessTokenKey(API_STATIC_UPLOAD_FILE, params.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbStaticUploadFileResult.class);
  }

  @Override
  public WxOpenTcbStaticFileListResult getStaticFileList(String env) throws WxErrorException {
    return getStaticFileList(WxOpenTcbStaticFileListRequest.builder().env(env).build());
  }

  @Override
  public WxOpenTcbStaticFileListResult getStaticFileList(WxOpenTcbStaticFileListRequest request)
    throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnv())) {
      throw new IllegalArgumentException("请提供有效的云环境 ID");
    }
    String response = postWithAccessTokenKey(API_STATIC_FILE_LIST, WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbStaticFileListResult.class);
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
