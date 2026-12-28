package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.report.WxCpGridMembership;

/**
 * 居民联系的网格与事件分类服务。
 * 自建应用需配置到居民联系可调用接口的应用中，代开发应用须勾选居民联系权限。
 */
public interface WxCpGridService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94482">查询成员管理和参与的网格</a>。
   *
   * @param userId 成员的 userid
   * @return 成员管理的网格和作为成员参与的网格
   * @throws WxErrorException 企业微信接口调用失败
   * @throws IllegalArgumentException 参数为空或不符合接口约束
   */
  WxCpGridMembership getUserGridInfo(String userId) throws WxErrorException;
}
