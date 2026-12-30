package me.chanjar.weixin.cp.api;

import java.util.List;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.pstncc.WxCpPstnccCallResult;
import me.chanjar.weixin.cp.bean.pstncc.WxCpPstnccStatesResult;

/**
 * 企业微信紧急通知应用接口.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/91623">紧急通知应用</a></p>
 *
 * @author Binary Wang
 */
public interface WxCpPstnccService {

  /**
   * 发起语音电话，提醒员工查看应用推送的重要消息.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/91627">发起语音电话</a></p>
   *
   * @param calleeUserIds 需要呼叫的成员 userid 列表，不能为空
   * @return 呼叫状态列表
   * @throws IllegalArgumentException calleeUserIds 为空或包含空白元素
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpPstnccCallResult call(List<String> calleeUserIds) throws WxErrorException;

  /**
   * 获取语音电话接听状态（仅支持查询七天内的 callid 状态）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/91628">获取接听状态</a></p>
   *
   * @param calleeUserId 用户 ID，不能为空
   * @param callId       发起自动语音来电返回的 callid，不能为空
   * @return 接听状态与通话信息
   * @throws IllegalArgumentException calleeUserId 或 callId 为空
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpPstnccStatesResult getStates(String calleeUserId, String callId) throws WxErrorException;
}
