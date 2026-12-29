package me.chanjar.weixin.open.api;

import me.chanjar.weixin.common.error.WxErrorException;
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

/**
 * 微信开放平台第三方平台批量代云开发与微信云托管批处理接口（使用 {@code component_access_token} 调用）.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxOpenComponentTcbService {

  /**
   * 批量代云开发创建环境接口地址.
   */
  String API_CREATE_ENV = "https://api.weixin.qq.com/componenttcb/createenv";

  /**
   * 批量解除环境共享关联关系接口地址.
   */
  String API_BATCH_UNSHARE_ENV = "https://api.weixin.qq.com/componenttcb/batchunshareenv";

  /**
   * 获取微信云托管环境信息接口地址.
   */
  String API_DESCRIBE_CLOUD_BASE_RUN_ENVS = "https://api.weixin.qq.com/componenttcb/describecloudbaserunenvs";

  /**
   * 创建微信云托管环境接口地址.
   */
  String API_CREATE_CLOUD_BASE_RUN_ENV = "https://api.weixin.qq.com/componenttcb/createcloudbaserunenv";

  /**
   * 创建微信云托管服务接口地址.
   */
  String API_ESTABLISH_CLOUD_BASE_RUN_SERVER = "https://api.weixin.qq.com/componenttcb/establishcloudbaserunserver";

  /**
   * 创建微信云托管服务版本接口地址.
   */
  String API_CREATE_CLOUD_BASE_RUN_SERVER_VERSION =
    "https://api.weixin.qq.com/componenttcb/createcloudbaserunserverversion";

  /**
   * 滚动更新微信云托管服务版本接口地址.
   */
  String API_ROLL_UPDATE_CLOUD_BASE_RUN_SERVER_VERSION =
    "https://api.weixin.qq.com/componenttcb/rollupdatecloudbaserunserverversion";

  /**
   * 删除微信云托管服务版本接口地址.
   */
  String API_DELETE_CLOUD_BASE_RUN_SERVER_VERSION =
    "https://api.weixin.qq.com/componenttcb/deletecloudbaserunserverversion";

  /**
   * 发布微信云托管服务接口地址.
   */
  String API_RELEASE_CLOUD_BASE_RUN_VERSION =
    "https://api.weixin.qq.com/componenttcb/releasecloudbaserunversion";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/env-mgnt/api_createtcbenv.html">创建云开发环境</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 注意：创建成功后须先调用查询环境信息接口初始化，确认新环境 status 为 NORMAL 后方可创建集合或插入数据。</p>
   *
   * @param alias 环境别名，需以 a-z 开头，仅允许 a-zA-Z0-9- 字符
   * @return 包含后付费订单号 {@code tranid} 与环境 ID {@code env} 的结果
   * @throws IllegalArgumentException alias 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenCreateTcbEnvResult createEnv(String alias) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/env-mgnt/api_createtcbenv.html">创建云开发环境</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param alias   环境别名，需以 a-z 开头，仅允许 a-zA-Z0-9- 字符
   * @param envType 环境类型（例如 {@code run}），为空时仅传 {@code alias}
   * @return 包含后付费订单号 {@code tranid} 与环境 ID {@code env} 的结果
   * @throws IllegalArgumentException alias 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenCreateTcbEnvResult createEnv(String alias, String envType) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/env-mgnt/api_unsharecloudbaseenv.html">解除环境共享关联关系</a>。
   * <p>用于解除与对应小程序的环境共享关联关系，使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param request 解除共享请求参数（包含 {@code data} 与 {@code source_type}）
   * @return 解除共享结果及错误详情列表
   * @throws IllegalArgumentException 请求参数不合法时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  ShareCloudBaseEnvResponse batchUnshareEnv(ShareCloudBaseEnvRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudrun-batch/cloudenv-mgnt/api_getwxcloudbaserunenvs.html">获取微信云托管环境信息</a>。
   * <p>用于查询微信云托管环境信息，使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @return 微信云托管环境列表及关联资源信息
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenCloudRunEnvsResult describeCloudBaseRunEnvs() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudrun-batch/cloudenv-mgnt/api_createcloudbaseenv.html">创建微信云托管环境</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param alias 环境别名，需以 a-z 开头，仅允许 a-z、0-9、- 字符
   * @return 包含环境 ID {@code env_id} 与后付费订单号 {@code tran_id} 的结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenCreateCloudRunEnvResult createCloudBaseRunEnv(String alias) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudrun-batch/cloudenv-mgnt/api_createcloudbaseenv.html">创建微信云托管环境</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param request 创建云托管环境请求参数（支持 {@code alias}、{@code vpc_id}、{@code sub_net_ids}，均可为 null）
   * @return 包含环境 ID {@code env_id} 与后付费订单号 {@code tran_id} 的结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenCreateCloudRunEnvResult createCloudBaseRunEnv(WxOpenCreateCloudRunEnvRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudrun-batch/service-mgnt/api_createcloudbaseservice.html">创建微信云托管服务</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param request 创建云托管服务请求参数（{@code env_id}、{@code service_name}、{@code is_public} 必填）
   * @return 微信操作结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult establishCloudBaseRunServer(WxOpenEstablishCloudRunServerRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudrun-batch/service-mgnt/api_createcloudbaseserviceversion.html">创建微信云托管服务版本</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若包含镜像密码、ES 密码或环境变量等敏感字段，失败异常将自动脱敏。</p>
   *
   * @param request 创建服务版本请求参数
   * @return 包含状态、版本名称与操作记录 ID 的结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenCloudRunServerVersionResult createCloudBaseRunServerVersion(WxOpenCreateCloudRunServerVersionRequest request)
    throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudrun-batch/service-mgnt/api_updatecloudbaseserviceversion.html">滚动更新微信云托管服务版本</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若包含环境变量等敏感字段，失败异常将自动脱敏。</p>
   *
   * @param request 滚动更新服务版本请求参数（{@code env_id}、{@code version_name} 必填）
   * @return 包含更新结果与操作记录 ID 的结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenCloudRunServerVersionResult rollUpdateCloudBaseRunServerVersion(
    WxOpenRollUpdateCloudRunServerVersionRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudrun-batch/service-mgnt/api_deletecloudbaseserviceversion.html">删除微信云托管服务版本</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param request 删除服务版本请求参数（{@code env_id}、{@code server_name}、{@code version_name} 必填）
   * @return 删除结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenDeleteCloudRunServerVersionResult deleteCloudBaseRunServerVersion(
    WxOpenDeleteCloudRunServerVersionRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudrun-batch/service-mgnt/api_releasecloudbaseserviceversion.html">全量发布微信云托管服务版本</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param envId          环境 ID
   * @param serverName     服务名称
   * @param releaseVersion 发布版本
   * @return 包含发布结果与发布单 ID 的结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenReleaseCloudRunVersionResult releaseCloudBaseRunVersion(String envId, String serverName, String releaseVersion)
    throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudrun-batch/service-mgnt/api_releasecloudbaseserviceversion.html">全量发布微信云托管服务版本</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param request 发布服务请求参数（{@code env_id}、{@code server_name}、{@code release_version} 必填）
   * @return 包含发布结果与发布单 ID 的结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenReleaseCloudRunVersionResult releaseCloudBaseRunVersion(WxOpenReleaseCloudRunVersionRequest request)
    throws WxErrorException;

  /**
   * 获取第三方平台批量代云开发云函数管理服务.
   *
   * @return 云函数批量管理服务
   */
  default WxOpenComponentTcbScfService getScfService() {
    throw new UnsupportedOperationException("当前服务实现不支持云函数批量管理服务");
  }

  /**
   * 获取第三方平台批量代云开发数据库管理服务.
   *
   * @return 数据库批量管理服务
   */
  default WxOpenComponentTcbDbService getDbService() {
    throw new UnsupportedOperationException("当前服务实现不支持数据库批量管理服务");
  }

  /**
   * 获取第三方平台批量代云开发文件存储管理服务.
   *
   * @return 文件存储批量管理服务
   */
  default WxOpenComponentTcbFileService getFileService() {
    throw new UnsupportedOperationException("当前服务实现不支持文件存储批量管理服务");
  }

  /**
   * 获取第三方平台批量代云开发静态网站管理服务.
   *
   * @return 静态网站批量管理服务
   */
  default WxOpenComponentTcbStaticStoreService getStaticStoreService() {
    throw new UnsupportedOperationException("当前服务实现不支持静态网站批量管理服务");
  }
}
