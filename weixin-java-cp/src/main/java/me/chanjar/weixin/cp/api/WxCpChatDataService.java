package me.chanjar.weixin.cp.api;

import java.io.File;
import java.io.InputStream;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAsyncProgramResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAsyncProgramTaskRequest;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAsyncProgramTaskResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAuthUserListResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataCheckDebugModeResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataCorpAuthInfoResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataHideSensitiveInfoConfig;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataHideSensitiveInfoResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataLogLevelResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataSyncCallProgramRequest;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataSyncCallProgramResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataUploadMediaResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpDocDataAuthInfoResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpDocDataAuthUserListResult;

/**
 * 企业微信数据与智能专区接口.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99961">数据与智能专区</a></p>
 *
 * @author Binary Wang
 */
public interface WxCpChatDataService {

  /**
   * 专区临时文件类型：普通文件.
   */
  String MEDIA_TYPE_FILE = "file";

  /**
   * 设置公钥（RSA-2048 PEM 格式公钥），设置公钥之后消息才开始存档.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99961">设置公钥</a></p>
   *
   * @param publicKey    开发者为该企业生成的 PEM 格式公钥
   * @param publicKeyVer 公钥版本号（重复更换时要求比旧公钥版本号大，须为正整数）
   * @return 接口响应
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpBaseResp setPublicKey(String publicKey, int publicKeyVer) throws WxErrorException;

  /**
   * 获取会话存档授权成员列表.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99962">获取会话存档授权成员列表</a></p>
   *
   * @param cursor 上一次调用时返回的 next_cursor，第一次拉取可传 null
   * @param limit  本次查询返回的最大条数，不超过 1000，默认 200，可传 null
   * @return 授权成员列表及分页信息
   * @throws IllegalArgumentException limit 超出 1~1000 范围
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpChatDataAuthUserListResult getAuthUserList(String cursor, Integer limit) throws WxErrorException;

  /**
   * 设置专区接收回调事件（设置接收回调的程序 ID）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99963">设置专区接收回调事件</a></p>
   *
   * @param programId 应用关联的程序 ID，必填
   * @return 接口响应
   * @throws IllegalArgumentException programId 为空
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpBaseResp setReceiveCallback(String programId) throws WxErrorException;

  /**
   * 设置成员会话组件敏感信息隐藏配置（手机号、身份证号、银行卡号是否打星）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100139">设置成员会话组件敏感信息隐藏配置</a></p>
   *
   * @param userid 成员的 userid，必填
   * @param config 敏感信息隐藏配置，必填
   * @return 接口响应
   * @throws IllegalArgumentException 参数为空
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpBaseResp setHideSensitiveInfoConfig(String userid, WxCpChatDataHideSensitiveInfoConfig config)
      throws WxErrorException;

  /**
   * 获取成员会话组件敏感信息隐藏配置.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100139">获取成员会话组件敏感信息隐藏配置</a></p>
   *
   * @param userid 成员的密文 userid，必填
   * @return 敏感信息隐藏配置响应
   * @throws IllegalArgumentException userid 为空
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpChatDataHideSensitiveInfoResult getHideSensitiveInfoConfig(String userid) throws WxErrorException;

  /**
   * 设置专区模型或程序的日志打印级别（1: ERR, 2: INFO, 3: DBG）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100108">设置日志打印级别</a></p>
   *
   * @param programId 应用关联的程序 ID，必填
   * @param logLevel  日志级别（1: ERR, 2: INFO, 3: DBG）
   * @return 接口响应
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpBaseResp setLogLevel(String programId, int logLevel) throws WxErrorException;

  /**
   * 获取指定模型或程序的当前日志打印级别.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100108">获取当前日志打印级别</a></p>
   *
   * @param programId 应用关联的程序 ID，必填
   * @return 当前日志级别响应
   * @throws IllegalArgumentException programId 为空
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpChatDataLogLevelResult getLogLevel(String programId) throws WxErrorException;

  /**
   * 上传普通临时文件到数据专区（默认 type=file，media_id 仅 3 天内有效，文件大小 6B~60MB）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100174">上传临时文件到专区</a></p>
   *
   * @param file 待上传文件（大小须在 6B~60MB 之间）
   * @return 上传结果（含 media_id 与 created_at）
   * @throws IllegalArgumentException 文件不合法或大小超出 6B~60MB
   * @throws WxErrorException         微信接口调用失败
   */
  default WxCpChatDataUploadMediaResult uploadMedia(File file) throws WxErrorException {
    return uploadMedia(MEDIA_TYPE_FILE, file);
  }

  /**
   * 上传临时文件到数据专区（media_id 仅 3 天内有效，文件大小 6B~60MB）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100174">上传临时文件到专区</a></p>
   *
   * @param type 文件类型，目前仅支持 file
   * @param file 待上传文件（大小须在 6B~60MB 之间）
   * @return 上传结果（含 media_id 与 created_at）
   * @throws IllegalArgumentException 参数或文件大小不合法
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpChatDataUploadMediaResult uploadMedia(String type, File file) throws WxErrorException;

  /**
   * 通过字节数组上传临时文件到数据专区（media_id 仅 3 天内有效，文件大小 6B~60MB）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100174">上传临时文件到专区</a></p>
   *
   * @param type     文件类型，目前仅支持 file
   * @param fileName 展示文件名，不能为空且不含路径分隔符
   * @param content  文件字节内容（长度须在 6B~60MB 之间）
   * @return 上传结果（含 media_id 与 created_at）
   * @throws IllegalArgumentException 参数或文件大小不合法
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpChatDataUploadMediaResult uploadMedia(String type, String fileName, byte[] content) throws WxErrorException;

  /**
   * 通过输入流上传临时文件到数据专区（内部会校验大小并在读取结束后自动关闭流）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100174">上传临时文件到专区</a></p>
   *
   * @param type        文件类型，目前仅支持 file
   * @param fileName    展示文件名，不能为空且不含路径分隔符
   * @param inputStream 文件输入流（读取内容须在 6B~60MB 之间，调用方传入后将由本方法关闭）
   * @return 上传结果（含 media_id 与 created_at）
   * @throws IllegalArgumentException 参数或文件大小不合法
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpChatDataUploadMediaResult uploadMedia(String type, String fileName, InputStream inputStream)
      throws WxErrorException;

  /**
   * 获取文件内容存档授权成员列表.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101873">获取文件内容存档授权成员列表</a></p>
   *
   * @param cursor 上一次调用时返回的 next_cursor，第一次拉取可传 null
   * @param limit  本次查询返回的最大条数，不超过 1000，默认 200，可传 null
   * @return 授权成员列表及分页信息
   * @throws IllegalArgumentException limit 超出 1~1000 范围
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpDocDataAuthUserListResult getDocDataAuthUserList(String cursor, Integer limit) throws WxErrorException;

  /**
   * 应用同步调用专区程序.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99965">应用同步调用专区程序</a></p>
   *
   * @param request 同步调用请求参数
   * @return 同步调用输出响应
   * @throws IllegalArgumentException 必填参数缺失
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpChatDataSyncCallProgramResult syncCallProgram(WxCpChatDataSyncCallProgramRequest request)
      throws WxErrorException;

  /**
   * 创建专区程序异步调用任务.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99966">应用异步调用专区程序</a></p>
   *
   * @param request 异步调用任务请求参数
   * @return 包含 jobid 的响应结果
   * @throws IllegalArgumentException 必填参数缺失
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpChatDataAsyncProgramTaskResult asyncProgramTask(WxCpChatDataAsyncProgramTaskRequest request)
      throws WxErrorException;

  /**
   * 获取专区程序异步任务结果.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99966">获取专区程序任务结果</a></p>
   *
   * @param jobId 异步任务 ID，必填
   * @return 异步任务执行错误码与输出结果
   * @throws IllegalArgumentException jobId 为空
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpChatDataAsyncProgramResult getAsyncProgramResult(String jobId) throws WxErrorException;

  /**
   * 开启专区调试模式.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100087">开启专区调试模式</a></p>
   *
   * @param programId  应用关联的程序 ID，必填
   * @param debugToken 程序的调试凭证，必填
   * @return 接口响应
   * @throws IllegalArgumentException 参数为空
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpBaseResp openDebugMode(String programId, String debugToken) throws WxErrorException;

  /**
   * 关闭专区调试模式.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100088">关闭专区调试模式</a></p>
   *
   * @param programId 应用关联的程序 ID，必填
   * @return 接口响应
   * @throws IllegalArgumentException programId 为空
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpBaseResp closeDebugMode(String programId) throws WxErrorException;

  /**
   * 获取专区调试模式状态（1 为关闭，2 为开启）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100113">获取专区调试模式状态</a></p>
   *
   * @param programId 应用关联的程序 ID，必填
   * @return 调试模式状态响应
   * @throws IllegalArgumentException programId 为空
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpChatDataCheckDebugModeResult checkDebugMode(String programId) throws WxErrorException;

  /**
   * 获取数据与智能专区授权信息.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100244">获取数据与智能专区授权信息</a></p>
   *
   * @return 企业授权的会话版本及存档范围列表
   * @throws WxErrorException 微信接口调用失败
   */
  default WxCpChatDataCorpAuthInfoResult getCorpAuthInfo() throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取数据与智能专区授权信息");
  }

  /**
   * 获取文件内容存档授权信息.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101488">获取文件内容存档授权信息</a></p>
   *
   * @return 文件内容存档授权状态与存档范围
   * @throws WxErrorException 微信接口调用失败
   */
  default WxCpDocDataAuthInfoResult getDocDataAuthInfo() throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取文件内容存档授权信息");
  }
}
