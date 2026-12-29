package me.chanjar.weixin.open.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCallbackConfig;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCallbackConfigResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCheckMobileResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCodeSecretResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCreateEnvResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbDownloadFunctionResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbEnvInfoResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbFuncConfigResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbFunctionListResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUploadFuncConfigRequest;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUploadSignatureResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUseCloudAccessTokenResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbWxPayListResult;

import java.util.List;

/**
 * 微信开放平台代授权小程序云开发接口（使用 {@code authorizer_access_token} 调用）.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxOpenMaTcbService {

  /**
   * 管理微信令牌权限接口地址.
   */
  String API_USE_CLOUD_ACCESS_TOKEN = "https://api.weixin.qq.com/tcb/usecloudaccesstoken";

  /**
   * 开通云开发接口地址.
   */
  String API_CREATE_CLOUD_USER = "https://api.weixin.qq.com/tcb/createclouduser";

  /**
   * 查询是否绑定手机号接口地址.
   */
  String API_CHECK_MOBILE = "https://api.weixin.qq.com/tcb/checkmobile";

  /**
   * 创建云环境接口地址.
   */
  String API_CREATE_ENV_AND_RESOURCE = "https://api.weixin.qq.com/tcb/createenvandresource";

  /**
   * 获取云环境信息接口地址.
   */
  String API_GET_ENV_INFO = "https://api.weixin.qq.com/tcb/getenvinfo";

  /**
   * 环境共享接口地址.
   */
  String API_SHARE_ENV = "https://api.weixin.qq.com/tcb/shareenv";

  /**
   * 上传消息推送配置接口地址.
   */
  String API_SET_CALLBACK_CONFIG = "https://api.weixin.qq.com/tcb/setcallbackconfig";

  /**
   * 获取消息推送配置接口地址.
   */
  String API_GET_CALLBACK_CONFIG = "https://api.weixin.qq.com/tcb/getcallbackconfig";

  /**
   * 创建云函数接口地址.
   */
  String API_CREATE_FUNCTION = "https://api.weixin.qq.com/tcb/createfunction";

  /**
   * 获取代码保护密钥接口地址.
   */
  String API_GET_CODE_SECRET = "https://api.weixin.qq.com/tcb/getcodesecret";

  /**
   * 获取上传凭证接口地址.
   */
  String API_GET_UPLOAD_SIGNATURE = "https://api.weixin.qq.com/tcb/getuploadsignature";

  /**
   * 获取云函数列表接口地址.
   */
  String API_LIST_FUNCTIONS = "https://api.weixin.qq.com/tcb/listfunctions";

  /**
   * 获取云函数下载地址接口地址.
   */
  String API_DOWNLOAD_FUNCTION = "https://api.weixin.qq.com/tcb/downloadfunction";

  /**
   * 上传云函数配置接口地址.
   */
  String API_UPLOAD_FUNC_CONFIG = "https://api.weixin.qq.com/tcb/uploadfuncconfig";

  /**
   * 获取云函数配置接口地址.
   */
  String API_GET_FUNC_CONFIG = "https://api.weixin.qq.com/tcb/getfuncconfig";

  /**
   * 获取授权绑定的商户号列表接口地址.
   */
  String API_WX_PAY_LIST = "https://api.weixin.qq.com/tcb/wxpaylist";

  /**
   * 申请商户号授权接口地址.
   */
  String API_WX_PAY_OPEN_AUTH = "https://api.weixin.qq.com/tcb/wxpayopenauth";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/env-mgnt/api_setcloudaccesstoken.html">查询微信令牌（cloudbase_access_token）使用权限配置</a>。
   * <p>对应 {@code action="get"}，使用授权小程序 {@code authorizer_access_token} 调用。</p>
   *
   * @param env 云开发环境 ID
   * @return 当前环境的开关状态、API 白名单与版本号
   * @throws IllegalArgumentException env 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenMaTcbUseCloudAccessTokenResult getCloudAccessTokenConfig(String env) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/env-mgnt/api_setcloudaccesstoken.html">设置微信令牌（cloudbase_access_token）使用权限配置</a>。
   * <p>对应 {@code action="set"}，使用授权小程序 {@code authorizer_access_token} 调用。</p>
   *
   * @param env          云开发环境 ID
   * @param open         true 表示开启，false 表示关闭
   * @param apiWhitelist API 白名单列表（例如 {@code ["/*"]}）
   * @param version      配置版本号
   * @return 设置结果
   * @throws IllegalArgumentException 参数不合法时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenMaTcbUseCloudAccessTokenResult setCloudAccessTokenConfig(String env, boolean open, List<String> apiWhitelist,
                                                                 Long version) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/admin-management/api_createclouduser.html">开通云开发</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @return 微信操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenResult createCloudUser() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/admin-management/api_checkmobileconfig.html">查询是否绑定手机号</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @return 是否绑定手机号结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenMaTcbCheckMobileResult checkMobile() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/admin-management/api_checkmobileconfig.html">查询是否绑定手机号</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param pushTmpl 是否在小程序未绑定手机号时推送模版消息给管理员收集手机号（可选）
   * @return 是否绑定手机号结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenMaTcbCheckMobileResult checkMobile(Boolean pushTmpl) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/env-management/api_createenv.html">创建云环境</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}），默认 {@code type} 为 {@code CreatePostpayPackage}。</p>
   *
   * @param alias 环境别名
   * @return 包含 {@code envid} 的创建结果
   * @throws IllegalArgumentException alias 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenMaTcbCreateEnvResult createEnv(String alias) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/env-management/api_createenv.html">创建云环境</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param type  套餐类型（官方参数值 {@code CreatePostpayPackage}）
   * @param alias 环境别名
   * @return 包含 {@code envid} 的创建结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenMaTcbCreateEnvResult createEnv(String type, String alias) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/env-management/api_getenvinfo.html">获取云环境</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @return 全部云环境信息列表
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenMaTcbEnvInfoResult getEnvInfo() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/env-management/api_getenvinfo.html">获取云环境</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env 云环境 ID（可选；若传入则只返回该环境相关信息）
   * @return 云环境信息列表
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenMaTcbEnvInfoResult getEnvInfo(String env) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/env-management/api_shareenv.html">环境共享</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env   云环境 ID
   * @param appId 被授权账号 ID
   * @return 微信操作结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult shareEnv(String env, String appId) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/msg-push/api_setcallbackconfig.html">上传消息推送配置</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。
   * 失败异常将进行脱敏以免泄露推送路径或配置明细。</p>
   *
   * @param config 消息推送配置（{@code function_config} 与 {@code container_config} 至少提供一项）
   * @return 微信操作结果
   * @throws IllegalArgumentException 参数缺失或校验失败时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult setCallbackConfig(WxOpenMaTcbCallbackConfig config) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/msg-push/api_getcallbackconfig.html">获取消息推送配置</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。
   * 失败异常将进行脱敏以免泄露推送路径或配置明细。</p>
   *
   * @return 消息推送配置详情
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenMaTcbCallbackConfigResult getCallbackConfig() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/scf-management/api_createfunction.html">创建云函数</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env          云环境 ID
   * @param functionName 云函数名称
   * @return 微信操作结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult createFunction(String env, String functionName) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/scf-management/api_getcodesecret.html">获取代码保护密钥</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。
   * 返回数据包含代码保护密钥，失败异常将进行脱敏。</p>
   *
   * @return 代码保护密钥结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenMaTcbCodeSecretResult getCodeSecret() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/scf-management/api_getyploadsignature.html">获取上传凭证</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。
   * 返回数据包含带签名 headers，失败异常将进行脱敏。</p>
   *
   * @param hashedPayload 上传云函数 POST 数据的 SHA256 hex 签名
   * @return 带签名的上传 headers
   * @throws IllegalArgumentException 参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenMaTcbUploadSignatureResult getUploadSignature(String hashedPayload) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/scf-management/api_getfuntionlist.html">获取云函数列表</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}），默认 {@code offset=0, limit=20}。</p>
   *
   * @param env 云环境 ID
   * @return 云函数总数与列表详情
   * @throws IllegalArgumentException env 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenMaTcbFunctionListResult listFunctions(String env) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/scf-management/api_getfuntionlist.html">获取云函数列表</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env    云环境 ID
   * @param offset 偏移量（必填）
   * @param limit  获取数量限制（必填）
   * @return 云函数总数与列表详情
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenMaTcbFunctionListResult listFunctions(String env, Integer offset, Integer limit) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/scf-management/api_getfuntionlink.html">获取云函数下载地址</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。
   * 返回数据包含临时下载地址，失败异常将进行脱敏。</p>
   *
   * @param env          云环境 ID
   * @param functionName 云函数名称
   * @return 下载地址与 SHA256 校验和
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenMaTcbDownloadFunctionResult downloadFunction(String env, String functionName) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/scf-management/api_getuploadfuntionconfig.html">上传云函数配置</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。
   * 配置内容可能包含环境变量密钥，失败异常将进行脱敏。</p>
   *
   * @param type         配置类型：1 云调用配置，2 定时触发器配置，3 环境配置
   * @param env          云环境 ID
   * @param functionName 云函数名称
   * @param config       配置的 JSON 字符串
   * @return 微信操作结果
   * @throws IllegalArgumentException 参数缺失或配置类型非法时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult uploadFuncConfig(Integer type, String env, String functionName, String config)
    throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/scf-management/api_getuploadfuntionconfig.html">上传云函数配置</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。
   * 配置内容可能包含环境变量密钥，失败异常将进行脱敏。</p>
   *
   * @param request 上传云函数配置请求参数
   * @return 微信操作结果
   * @throws IllegalArgumentException 参数缺失或配置类型非法时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult uploadFuncConfig(WxOpenMaTcbUploadFuncConfigRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/scf-management/api_getfuntionconfig.html">获取云函数配置</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。
   * 返回数据可能包含环境变量密钥，失败异常将进行脱敏。</p>
   *
   * @param type         配置类型：1 云调用配置，2 定时触发器配置，3 环境配置
   * @param env          云环境 ID
   * @param functionName 云函数名称
   * @return 配置的 JSON 字符串结果
   * @throws IllegalArgumentException 参数缺失或配置类型非法时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenMaTcbFuncConfigResult getFuncConfig(Integer type, String env, String functionName)
    throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/wechatpay/api_getwechatpaylist.html">获取授权绑定的商户号列表</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。
   * 返回数据包含商户号及主体名称，失败异常将进行脱敏。</p>
   *
   * @return 已绑定商户号列表及授权状态
   * @throws WxErrorException 微信接口调用失败
   */
  WxOpenMaTcbWxPayListResult getWxPayList() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-common/wechatpay/api_getwechatpayauth.html">申请商户号授权</a>。
   * <p>使用授权小程序 {@code authorizer_access_token} 调用（查询参数名为 {@code access_token}）。
   * 请求包含商户号，失败异常将进行脱敏。</p>
   *
   * @param action       授权动作：{@code bind}、{@code openjsapi}、{@code openrefund}
   * @param merchantCode 商户号
   * @return 微信操作结果
   * @throws IllegalArgumentException action 非法或参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult wxPayOpenAuth(String action, String merchantCode) throws WxErrorException;
}
