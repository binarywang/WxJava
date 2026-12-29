package me.chanjar.weixin.open.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvRequest;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvResponse;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCreateTcbEnvResult;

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
}
