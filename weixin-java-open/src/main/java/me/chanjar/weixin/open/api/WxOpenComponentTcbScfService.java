package me.chanjar.weixin.open.api;

import me.chanjar.weixin.common.error.WxErrorException;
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

import java.util.List;

/**
 * 微信开放平台第三方平台批量代云开发云函数管理接口（使用 {@code component_access_token} 调用）.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxOpenComponentTcbScfService {

  /**
   * 批量创建云函数接口地址.
   */
  String API_BATCH_UPLOAD_SCF = "https://api.weixin.qq.com/componenttcb/batchuploadscf";

  /**
   * 更新云函数配置接口地址.
   */
  String API_UPDATE_SCF_CONFIG = "https://api.weixin.qq.com/componenttcb/updatescfconfig";

  /**
   * 删除云函数接口地址.
   */
  String API_DELETE_SCF = "https://api.weixin.qq.com/componenttcb/deletescf";

  /**
   * 获取云函数列表接口地址.
   */
  String API_GET_SCF_LIST = "https://api.weixin.qq.com/componenttcb/getscflist";

  /**
   * 获取云函数触发器接口地址.
   */
  String API_GET_TRIGGERS = "https://api.weixin.qq.com/componenttcb/gettriggers";

  /**
   * 批量更新云函数触发器接口地址.
   */
  String API_BATCH_UPDATE_TRIGGERS = "https://api.weixin.qq.com/componenttcb/batchupdatetriggers";

  /**
   * 批量更新云函数代码接口地址.
   */
  String API_BATCH_UPLOAD_SCF_CODE = "https://api.weixin.qq.com/componenttcb/batchuploadscfcode";

  /**
   * 批量代云开发触发云函数接口地址.
   */
  String API_INVOKE_CLOUD_FUNCTION = "https://api.weixin.qq.com/tcb/invokecloudfunction";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_batchuuloadcloudfunction.html">批量创建云函数</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若调用失败，异常消息将进行脱敏以免泄露代码包内容。</p>
   *
   * @param request 批量创建云函数请求参数（{@code functionname}、{@code envs}、{@code zipfile} 必填）
   * @return 创建结果及失败环境列表
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbBatchUploadScfResult batchUploadScf(WxOpenTcbBatchUploadScfRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_uploadcloudfunctionconfig.html">更新云函数配置</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若包含环境变量等敏感配置，失败异常将进行脱敏。</p>
   *
   * @param request 更新云函数配置请求参数（{@code env} 与 {@code functionname} 必填）
   * @return 微信操作结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult updateScfConfig(WxOpenTcbUpdateScfConfigRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_deletecloudfunction.html">删除云函数</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env          环境 ID
   * @param functionName 云函数名称
   * @return 微信操作结果
   * @throws IllegalArgumentException env 或 functionName 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult deleteScf(String env, String functionName) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_getcloudfunctionlist.html">获取云函数列表</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env 环境 ID
   * @return 云函数总数与列表详情
   * @throws IllegalArgumentException env 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbScfListResult getScfList(String env) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_getcloudfunctionlist.html">获取云函数列表</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env       环境 ID（必填）
   * @param offset    数据偏移量，默认 0（可选）
   * @param limit     返回数据长度，默认 20（可选）
   * @param searchKey 模糊匹配函数名（可选）
   * @return 云函数总数与列表详情
   * @throws IllegalArgumentException env 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbScfListResult getScfList(String env, Integer offset, Integer limit, String searchKey)
    throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_gettriggers.html">获取云函数触发器</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env      环境 ID
   * @param funcName 云函数名称
   * @return 触发器列表
   * @throws IllegalArgumentException env 或 funcName 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbScfTriggersResult getTriggers(String env, String funcName) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_updatetriggers.html">批量更新云函数触发器</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param funcName 函数名称
   * @param envs     环境 ID 列表
   * @param triggers 触发器配置列表
   * @return 更新结果及失败环境列表
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbBatchUpdateTriggersResult batchUpdateTriggers(String funcName, List<String> envs,
                                                         List<WxOpenTcbScfTrigger> triggers) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_updatetriggers.html">批量更新云函数触发器</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param request 批量更新触发器请求参数
   * @return 更新结果及失败环境列表
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbBatchUpdateTriggersResult batchUpdateTriggers(WxOpenTcbBatchUpdateTriggersRequest request)
    throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_uploadcloudfunctioncode.html">更新云函数代码</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若调用失败，异常消息将进行脱敏以免泄露代码包内容。</p>
   *
   * @param functionName 云函数名称
   * @param envs         环境 ID 列表
   * @param zipFile      包含函数代码文件的 zip 文件 base64 编码字符串
   * @return 更新结果及失败环境列表
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbBatchUploadScfCodeResult batchUploadScfCode(String functionName, List<String> envs, String zipFile)
    throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_uploadcloudfunctioncode.html">更新云函数代码</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 若调用失败，异常消息将进行脱敏以免泄露代码包内容。</p>
   *
   * @param request 批量更新云函数代码请求参数（{@code functionname}、{@code envs}、{@code zipfile} 必填）
   * @return 更新结果及失败环境列表
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbBatchUploadScfCodeResult batchUploadScfCode(WxOpenTcbBatchUploadScfCodeRequest request)
    throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_invokecloudfunction.html">触发云函数（批量代云开发）</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 注意：普通代云开发（{@code authorizer_access_token}）请使用 {@link me.chanjar.weixin.open.api.WxOpenMaService#getCloudService()} 的 {@code invokeCloudFunction}。</p>
   *
   * @param env     云开发环境 ID
   * @param name    云函数名称
   * @param reqData 传递给云函数的输入参数（JSON 字符串格式，无参数可传 {@code "{}"}）
   * @return 触发云函数返回结果（含 {@code resp_data}）
   * @throws IllegalArgumentException env、name 或 reqData 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default WxOpenTcbInvokeCloudFunctionResult invokeCloudFunction(String env, String name, String reqData)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现不支持批量代云开发触发云函数");
  }
}
