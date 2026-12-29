package me.chanjar.weixin.open.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbDbService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbFileService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbScfService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbStaticStoreService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvRequest;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvResponse;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCloudRunEnvsResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCloudRunServerVersionResult;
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
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信开放平台第三方平台批量代云开发与微信云托管批处理接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxOpenComponentTcbServiceImpl implements WxOpenComponentTcbService {
  private final WxOpenComponentService wxOpenComponentService;
  private final WxOpenComponentTcbScfService scfService;
  private final WxOpenComponentTcbDbService dbService;
  private final WxOpenComponentTcbFileService fileService;
  private final WxOpenComponentTcbStaticStoreService staticStoreService;

  public WxOpenComponentTcbServiceImpl(WxOpenComponentService wxOpenComponentService) {
    this.wxOpenComponentService = wxOpenComponentService;
    this.scfService = new WxOpenComponentTcbScfServiceImpl(wxOpenComponentService);
    this.dbService = new WxOpenComponentTcbDbServiceImpl(wxOpenComponentService);
    this.fileService = new WxOpenComponentTcbFileServiceImpl(wxOpenComponentService);
    this.staticStoreService = new WxOpenComponentTcbStaticStoreServiceImpl(wxOpenComponentService);
  }

  @Override
  public WxOpenComponentTcbScfService getScfService() {
    return scfService;
  }

  @Override
  public WxOpenComponentTcbDbService getDbService() {
    return dbService;
  }

  @Override
  public WxOpenComponentTcbFileService getFileService() {
    return fileService;
  }

  @Override
  public WxOpenComponentTcbStaticStoreService getStaticStoreService() {
    return staticStoreService;
  }

  @Override
  public WxOpenCreateTcbEnvResult createEnv(String alias) throws WxErrorException {
    return createEnv(alias, null);
  }

  @Override
  public WxOpenCreateTcbEnvResult createEnv(String alias, String envType) throws WxErrorException {
    if (StringUtils.isBlank(alias)) {
      throw new IllegalArgumentException("请提供有效的环境别名 alias");
    }
    JsonObject body = new JsonObject();
    body.addProperty("alias", alias);
    if (StringUtils.isNotBlank(envType)) {
      body.addProperty("EnvType", envType);
    }
    String response = postWithAccessTokenKey(API_CREATE_ENV, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenCreateTcbEnvResult.class);
  }

  @Override
  public ShareCloudBaseEnvResponse batchUnshareEnv(ShareCloudBaseEnvRequest request) throws WxErrorException {
    if (request == null || request.getSourceType() == null
      || request.getData() == null || request.getData().isEmpty()) {
      throw new IllegalArgumentException("请提供有效的解除环境共享请求参数");
    }
    for (ShareCloudBaseEnvRequest.DataDTO item : request.getData()) {
      if (item == null || StringUtils.isBlank(item.getEnv())
        || item.getAppids() == null || item.getAppids().isEmpty()
        || item.getAppids().stream().anyMatch(StringUtils::isBlank)) {
        throw new IllegalArgumentException("每项环境共享解除参数均须包含有效的 env 和非空的 appids");
      }
    }
    String response = postWithAccessTokenKey(API_BATCH_UNSHARE_ENV, WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, ShareCloudBaseEnvResponse.class);
  }

  @Override
  public WxOpenCloudRunEnvsResult describeCloudBaseRunEnvs() throws WxErrorException {
    String response = postWithAccessTokenKey(API_DESCRIBE_CLOUD_BASE_RUN_ENVS, "{}");
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenCloudRunEnvsResult.class);
  }

  @Override
  public WxOpenCreateCloudRunEnvResult createCloudBaseRunEnv(String alias) throws WxErrorException {
    return createCloudBaseRunEnv(WxOpenCreateCloudRunEnvRequest.builder().alias(alias).build());
  }

  @Override
  public WxOpenCreateCloudRunEnvResult createCloudBaseRunEnv(WxOpenCreateCloudRunEnvRequest request)
    throws WxErrorException {
    String body = request == null ? "{}" : WxOpenGsonBuilder.create().toJson(request);
    String response = postWithAccessTokenKey(API_CREATE_CLOUD_BASE_RUN_ENV, body);
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenCreateCloudRunEnvResult.class);
  }

  @Override
  public WxOpenResult establishCloudBaseRunServer(WxOpenEstablishCloudRunServerRequest request)
    throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnvId())
      || StringUtils.isBlank(request.getServiceName()) || request.getIsPublic() == null) {
      throw new IllegalArgumentException("请提供有效的 envId、serviceName 和 isPublic");
    }
    String response = postSensitiveWithAccessTokenKey(API_ESTABLISH_CLOUD_BASE_RUN_SERVER,
      WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenCloudRunServerVersionResult createCloudBaseRunServerVersion(
    WxOpenCreateCloudRunServerVersionRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnvId()) || StringUtils.isBlank(request.getUploadType())
      || request.getFlowRatio() == null || request.getCpu() == null || request.getMem() == null
      || request.getMinNum() == null || request.getMaxNum() == null
      || StringUtils.isBlank(request.getPolicyType()) || request.getPolicyThreshold() == null
      || request.getContainerPort() == null) {
      throw new IllegalArgumentException("请提供完整的创建云托管服务版本必填参数");
    }
    String response = postSensitiveWithAccessTokenKey(API_CREATE_CLOUD_BASE_RUN_SERVER_VERSION,
      WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenCloudRunServerVersionResult.class);
  }

  @Override
  public WxOpenCloudRunServerVersionResult rollUpdateCloudBaseRunServerVersion(
    WxOpenRollUpdateCloudRunServerVersionRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnvId())
      || StringUtils.isBlank(request.getVersionName())) {
      throw new IllegalArgumentException("请提供有效的 envId 和 versionName");
    }
    String response = postSensitiveWithAccessTokenKey(API_ROLL_UPDATE_CLOUD_BASE_RUN_SERVER_VERSION,
      WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenCloudRunServerVersionResult.class);
  }

  @Override
  public WxOpenDeleteCloudRunServerVersionResult deleteCloudBaseRunServerVersion(
    WxOpenDeleteCloudRunServerVersionRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnvId())
      || StringUtils.isBlank(request.getServerName()) || StringUtils.isBlank(request.getVersionName())) {
      throw new IllegalArgumentException("请提供有效的 envId、serverName 和 versionName");
    }
    String response = postWithAccessTokenKey(API_DELETE_CLOUD_BASE_RUN_SERVER_VERSION,
      WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenDeleteCloudRunServerVersionResult.class);
  }

  @Override
  public WxOpenReleaseCloudRunVersionResult releaseCloudBaseRunVersion(String envId, String serverName,
                                                                       String releaseVersion) throws WxErrorException {
    return releaseCloudBaseRunVersion(WxOpenReleaseCloudRunVersionRequest.builder()
      .envId(envId)
      .serverName(serverName)
      .releaseVersion(releaseVersion)
      .build());
  }

  @Override
  public WxOpenReleaseCloudRunVersionResult releaseCloudBaseRunVersion(WxOpenReleaseCloudRunVersionRequest request)
    throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnvId())
      || StringUtils.isBlank(request.getServerName()) || StringUtils.isBlank(request.getReleaseVersion())) {
      throw new IllegalArgumentException("请提供有效的 envId、serverName 和 releaseVersion");
    }
    String response = postWithAccessTokenKey(API_RELEASE_CLOUD_BASE_RUN_VERSION,
      WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenReleaseCloudRunVersionResult.class);
  }

  private String postSensitiveWithAccessTokenKey(String url, String postData) throws WxErrorException {
    try {
      return postWithAccessTokenKey(url, postData);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String postWithAccessTokenKey(String url, String postData) throws WxErrorException {
    return wxOpenComponentService.post(url, postData, "access_token");
  }
}
