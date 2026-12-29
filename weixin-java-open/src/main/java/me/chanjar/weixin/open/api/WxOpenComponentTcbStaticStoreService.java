package me.chanjar.weixin.open.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbDescribeStaticStoreResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbStaticFileListRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbStaticFileListResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbStaticUploadFileResult;

/**
 * 微信开放平台第三方平台批量代云开发静态网站管理接口（使用 {@code component_access_token} 调用）.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxOpenComponentTcbStaticStoreService {

  /**
   * 查看静态网站状态接口地址.
   */
  String API_DESCRIBE_STATIC_STORE = "https://api.weixin.qq.com/componenttcb/describestaticstore";

  /**
   * 开通静态网站接口地址.
   */
  String API_CREATE_STATIC_STORE = "https://api.weixin.qq.com/componenttcb/createstaticstore";

  /**
   * 获取上传静态网站文件链接接口地址.
   */
  String API_STATIC_UPLOAD_FILE = "https://api.weixin.qq.com/componenttcb/staticuploadfile";

  /**
   * 获取静态网站文件列表接口地址.
   */
  String API_STATIC_FILE_LIST = "https://api.weixin.qq.com/componenttcb/staticfilelist";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/staticstore-management/api_getstaticstore.html">查看静态网站状态</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env 云环境 ID
   * @return 静态网站状态信息列表
   * @throws IllegalArgumentException env 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbDescribeStaticStoreResult describeStaticStore(String env) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/staticstore-management/api_createstaticstore.html">开通静态网站</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env 云环境 ID
   * @return 微信操作结果
   * @throws IllegalArgumentException env 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult createStaticStore(String env) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/staticstore-management/api_getuploadstaticstorefile.html">获取上传静态网站文件链接</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 返回数据包含上传签名链接与临时凭证，失败异常将进行脱敏。</p>
   *
   * @param env      云环境 ID
   * @param fileName 上传文件路径
   * @return 签名上传链接与 token
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbStaticUploadFileResult getStaticUploadFileLink(String env, String fileName) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/staticstore-management/api_getstaticstorefile.html">获取静态网站文件列表</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env 云环境 ID
   * @return 静态网站文件列表及是否截断标志
   * @throws IllegalArgumentException env 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbStaticFileListResult getStaticFileList(String env) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/staticstore-management/api_getstaticstorefile.html">获取静态网站文件列表</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param request 获取静态网站文件列表请求参数（{@code env} 必填）
   * @return 静态网站文件列表及是否截断标志
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbStaticFileListResult getStaticFileList(WxOpenTcbStaticFileListRequest request) throws WxErrorException;
}
