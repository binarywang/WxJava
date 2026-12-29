package me.chanjar.weixin.open.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchDeleteFileResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchDownloadFileRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchDownloadFileResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbGetBucketRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbGetBucketResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbUploadFileResult;

import java.util.List;

/**
 * 微信开放平台第三方平台批量代云开发文件存储管理接口（使用 {@code component_access_token} 调用）.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxOpenComponentTcbFileService {

  /**
   * 获取上传文件链接接口地址.
   */
  String API_UPLOAD_FILE = "https://api.weixin.qq.com/componenttcb/uploadfile";

  /**
   * 删除云存储文件接口地址.
   */
  String API_BATCH_DELETE_FILE = "https://api.weixin.qq.com/componenttcb/batchdeletefile";

  /**
   * 获取文件列表接口地址.
   */
  String API_GET_BUCKET = "https://api.weixin.qq.com/componenttcb/getbucket";

  /**
   * 获取下载文件链接接口地址.
   */
  String API_BATCH_DOWNLOAD_FILE = "https://api.weixin.qq.com/componenttcb/batchdownloadfile";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/file-mgnt/api_getuploadfilelink.html">获取上传文件链接</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 返回数据包含上传临时凭证，失败异常将进行脱敏。</p>
   *
   * @param env  云环境 ID
   * @param path 上传路径
   * @return 上传链接与临时签名凭证信息
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbUploadFileResult getUploadFileLink(String env, String path) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/file-mgnt/api_deletetcbfile.html">删除文件</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env        云环境 ID
   * @param fileIdList 待删除文件 ID 列表
   * @return 每个文件的删除结果列表
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbBatchDeleteFileResult batchDeleteFile(String env, List<String> fileIdList) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/file-mgnt/api_gettcbfile.html">获取文件列表</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param env 云环境 ID
   * @return 文件列表及是否截断标志
   * @throws IllegalArgumentException env 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbGetBucketResult getBucket(String env) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/file-mgnt/api_gettcbfile.html">获取文件列表</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。</p>
   *
   * @param request 获取文件列表请求参数（{@code env} 必填）
   * @return 文件列表及是否截断标志
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbGetBucketResult getBucket(WxOpenTcbGetBucketRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/file-mgnt/api_getdownloadfilelink.html">获取下载文件链接</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 返回数据包含签名下载链接，失败异常将进行脱敏。</p>
   *
   * @param env      云环境 ID
   * @param fileList 待获取下载链接的文件列表
   * @return 下载链接列表
   * @throws IllegalArgumentException 参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbBatchDownloadFileResult batchDownloadFile(
    String env, List<WxOpenTcbBatchDownloadFileRequest.FileDownloadItem> fileList) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/file-mgnt/api_getdownloadfilelink.html">获取下载文件链接</a>。
   * <p>使用 {@code component_access_token} 调用（查询参数名为 {@code access_token}）。
   * 返回数据包含签名下载链接，失败异常将进行脱敏。</p>
   *
   * @param request 获取下载文件链接请求参数
   * @return 下载链接列表
   * @throws IllegalArgumentException 参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenTcbBatchDownloadFileResult batchDownloadFile(WxOpenTcbBatchDownloadFileRequest request)
    throws WxErrorException;
}
