package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpAgentWorkBench;
import me.chanjar.weixin.cp.bean.workbench.WxCpWorkBenchDataResult;

/**
 * The interface Wx cp agent work bench service.
 * <a href="https://work.weixin.qq.com/api/doc/90000/90135/92535">工作台自定义展示</a>
 *
 * @author songshiyu
 * created on 16:16 2020/9/27
 */
public interface WxCpAgentWorkBenchService {

  /**
   * Sets work bench template.
   *
   * @param wxCpAgentWorkBench the wx cp agent work bench
   * @throws WxErrorException the wx error exception
   */
  void setWorkBenchTemplate(WxCpAgentWorkBench wxCpAgentWorkBench) throws WxErrorException;

  /**
   * Gets work bench template.
   *
   * @param agentid the agentid
   * @return the work bench template
   * @throws WxErrorException the wx error exception
   */
  String getWorkBenchTemplate(Long agentid) throws WxErrorException;

  /**
   * Sets work bench data.
   *
   * @param wxCpAgentWorkBench the wx cp agent work bench
   * @throws WxErrorException the wx error exception
   */
  void setWorkBenchData(WxCpAgentWorkBench wxCpAgentWorkBench) throws WxErrorException;

  /**
   * Batch sets work bench data.
   *
   * @param wxCpAgentWorkBench the wx cp agent work bench
   * @throws WxErrorException the wx error exception
   */
  void batchSetWorkBenchData(WxCpAgentWorkBench wxCpAgentWorkBench) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/92535">查询应用在指定成员工作台展示的数据</a>。
   *
   * @param agentId 应用 ID
   * @param userId 成员 userid
   * @return 成员的关键数据、图片、列表或网页展示配置
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpWorkBenchDataResult getWorkBenchData(Long agentId, String userId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询应用在指定成员工作台展示的数据");
  }
}
