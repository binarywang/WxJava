package me.chanjar.weixin.aispeech.api;

import java.util.List;
import me.chanjar.weixin.aispeech.bean.dialog.AsyncTaskResult;
import me.chanjar.weixin.aispeech.bean.dialog.BotIntent;
import me.chanjar.weixin.aispeech.bean.dialog.DialogQueryRequest;
import me.chanjar.weixin.aispeech.bean.dialog.DialogResult;
import me.chanjar.weixin.aispeech.bean.dialog.PublishProgress;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 微信智能对话接口服务.
 * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/dialog/token.html">接入智能对话</a></p>
 */
public interface WxAispeechDialogService {
  /**
   * 获取 AccessToken（/v2/token）.
   * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/dialog/token.html">获取 AccessToken</a></p>
   *
   * @param appid   开放接口接入的 AppID（为空时使用配置中的 appid）
   * @param account 操作管理员 ID（可选）
   * @return 2 小时有效的 AccessToken
   * @throws WxErrorException 调用异常
   */
  String getAccessToken(String appid, String account) throws WxErrorException;

  /**
   * 简单问答批量导入（/v2/bot/import/json）.
   * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/dialog/bot/import.html">简单问答导入</a></p>
   *
   * @param mode 导入模式：0-导入+覆盖(已存在的)，1-全量覆盖
   * @param data 技能意图列表
   * @return 异步任务 ID（task_id）
   * @throws WxErrorException 调用异常
   */
  String importBotJson(int mode, List<BotIntent> data) throws WxErrorException;

  /**
   * 将机器人 Bot 发布到线上（/v2/bot/publish）.
   * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/dialog/bot/publish.html">发布</a></p>
   *
   * @return 异步发布任务 ID（task_id，若平台未返回则回退 request_id）
   * @throws WxErrorException 调用异常
   */
  String publishBot() throws WxErrorException;

  /**
   * 查询机器人发布进度（/v2/bot/effective_progress）.
   * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/dialog/bot/progress.html">发布进度查询</a></p>
   *
   * @param env 查询环境：online-正式环境，debug-调试环境
   * @return 发布进度结果
   * @throws WxErrorException 调用异常
   */
  PublishProgress getPublishProgress(String env) throws WxErrorException;

  /**
   * 查询异步任务进度（/v2/async/fetch）.
   * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/dialog/bot/fetch.html">异步进度查询</a></p>
   *
   * @param taskId 异步任务 ID
   * @return 异步任务结果
   * @throws WxErrorException 调用异常
   */
  AsyncTaskResult queryAsyncTask(String taskId) throws WxErrorException;

  /**
   * 调用机器人智能对话（/v2/bot/query，AES-CBC 加密传输）.
   * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/dialog/bot/query.html">机器人对话</a></p>
   *
   * @param request 对话请求参数
   * @return 对话命中结果
   * @throws WxErrorException 调用异常
   */
  DialogResult query(DialogQueryRequest request) throws WxErrorException;
}
