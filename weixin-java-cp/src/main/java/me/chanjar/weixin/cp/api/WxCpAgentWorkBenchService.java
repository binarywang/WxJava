package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpAgentWorkBench;
import me.chanjar.weixin.cp.bean.workbench.WxCpWorkBenchDataResult;

/**
 * The interface Wx cp agent work bench service.
 * <a href="https://developer.work.weixin.qq.com/document/path/92535">工作台自定义展示</a>
 *
 * @author songshiyu
 * created on 16:16 2020/9/27
 */
public interface WxCpAgentWorkBenchService {

  /**
   * 设置应用在工作台展示的模版.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/92535">设置应用在工作台展示的模版</a>
   *
   * @param wxCpAgentWorkBench 工作台模板配置
   * @throws WxErrorException 企业微信接口调用失败
   */
  void setWorkBenchTemplate(WxCpAgentWorkBench wxCpAgentWorkBench) throws WxErrorException;

  /**
   * 获取应用在工作台展示的模版.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/92535">获取应用在工作台展示的模版</a>
   *
   * @param agentid 应用id
   * @return 模板配置JSON字符串
   * @throws WxErrorException 企业微信接口调用失败
   */
  String getWorkBenchTemplate(Long agentid) throws WxErrorException;

  /**
   * 设置应用在用户工作台展示的数据.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/92535">设置应用在用户工作台展示的数据</a>
   *
   * @param wxCpAgentWorkBench 工作台用户数据配置
   * @throws WxErrorException 企业微信接口调用失败
   */
  void setWorkBenchData(WxCpAgentWorkBench wxCpAgentWorkBench) throws WxErrorException;

  /**
   * 批量设置应用在用户工作台展示的数据（每次最多1000个userid）.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/92535">批量设置应用在用户工作台展示的数据</a>
   *
   * @param wxCpAgentWorkBench 工作台批量用户数据配置
   * @throws WxErrorException 企业微信接口调用失败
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
