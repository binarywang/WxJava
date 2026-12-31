package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpAgent;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.WxCpTpAdmin;
import me.chanjar.weixin.cp.bean.WxCpTpAppMigrateFlagResp;

import java.util.List;

/**
 * <pre>
 *  管理企业号应用
 *  文档地址：<a href="https://work.weixin.qq.com/api/doc#10087">...</a>
 *  Created by huansinho on 2018/4/13.
 * </pre>
 *
 * @author <a href="https://github.com/huansinho">huansinho</a>
 */
public interface WxCpAgentService {
  /**
   * <pre>
   * 获取企业号应用信息
   * 该API用于获取企业号某个应用的基本信息，包括头像、昵称、账号类型、认证类型、可见范围等信息
   * 详情请见: <a href="https://developer.work.weixin.qq.com/document/path/90227">获取指定的应用详情</a>
   * </pre>
   *
   * @param agentId 企业应用的id
   * @return wx cp agent
   * @throws WxErrorException the wx error exception
   */
  WxCpAgent get(Long agentId) throws WxErrorException;

  /**
   * <pre>
   * 设置应用.
   * 仅企业可调用，可设置当前凭证对应的应用；第三方不可调用。
   * 详情请见: <a href="https://work.weixin.qq.com/api/doc#10088">...</a>
   * </pre>
   *
   * @param agentInfo 应用信息
   * @throws WxErrorException the wx error exception
   */
  void set(WxCpAgent agentInfo) throws WxErrorException;

  /**
   * <pre>
   * 获取应用列表.
   * 企业仅可获取当前凭证对应的应用；第三方仅可获取被授权的应用。
   * 详情请见: <a href="https://developer.work.weixin.qq.com/document/path/90227">获取access_token对应的应用列表</a>
   * </pre>
   *
   * @return the list
   * @throws WxErrorException the wx error exception
   */
  List<WxCpAgent> list() throws WxErrorException;

  /**
   * <pre>
   * 获取应用管理员列表
   * 第三方服务商可以用此接口获取授权企业中某个第三方应用或者代开发应用的管理员列表(不包括外部管理员)，
   * 以便服务商在用户进入应用主页之后根据是否管理员身份做权限的区分。
   * 详情请见: <a href="https://developer.work.weixin.qq.com/document/path/90506">文档</a>
   * </pre>
   *
   * @param agentId 应用id
   * @return admin list
   * @throws WxErrorException the wx error exception
   */
  WxCpTpAdmin getAdminList(Long agentId) throws WxErrorException;

  /**
   * 设置历史已授权代开发应用成员敏感信息迁移完成.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/97104">代开发应用安全性升级</a>
   *
   * @param appMigrateType 应用升级或迁移完成的数据类型（1：成员敏感信息权限）
   * @return 设置结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpBaseResp setAppMigrateFlag(Integer appMigrateType) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持设置代开发应用迁移完成标志");
  }

  /**
   * 读取历史已授权代开发应用成员敏感信息迁移状态.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/97104">代开发应用安全性升级</a>
   *
   * @param appMigrateType 应用升级或迁移完成的数据类型（1：成员敏感信息权限）
   * @return 迁移状态结果（0：未迁移；1：迁移完成）
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpAppMigrateFlagResp getAppMigrateFlag(Integer appMigrateType) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持读取代开发应用迁移状态");
  }

}
