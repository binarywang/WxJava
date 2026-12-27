package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainContact;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainCorpInfoResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainCorpListResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainExternalUserResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainGroupResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainImportResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainListResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainPendingIdListResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainPendingIdResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainRule;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainRuleIdResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainRuleIdsResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainRuleInfoResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainUserIdResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpCorpGroupCorp;

import java.util.List;

/**
 * 企业互联相关接口
 *
 * @author libo <422423229@qq.com>
 * @since 2023-02-27 9:57 PM
 */
public interface WxCpCorpGroupService {
  /**
   * List app share info list.
   *
   * @param agentId      the agent id
   * @param businessType the business type
   * @param corpId       the corp id
   * @param limit        the limit
   * @param cursor       the cursor
   * @return the list
   * @throws WxErrorException the wx error exception
   */
  List<WxCpCorpGroupCorp> listAppShareInfo(Long agentId, Integer businessType, String corpId, Integer limit, String cursor) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95820">获取上下游列表</a>。
   *
   * @return 应用可见的上下游 ID 及名称
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainListResult getChainList() throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取上下游列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95820">获取上下游通讯录分组</a>。
   *
   * @param chainId 上下游 ID
   * @param groupId 可选，传 null 查询所有分组
   * @return 指定分组或所有可见分组
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainGroupResult getChainGroup(String chainId, Long groupId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取上下游通讯录分组");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95820">获取上下游分组中的企业</a>。
   *
   * @param chainId 上下游 ID
   * @param groupId 可选，传 null 查询根分组
   * @param needPending 可选，是否返回未加入的企业
   * @param cursor 可选，续查时使用上次返回的 nextCursor
   * @param limit 可选，传正数开启分页
   * @return 当前分组的企业和分页游标，子分组需另行查询
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainCorpListResult getChainCorpInfoList(
    String chainId, Long groupId, Boolean needPending, String cursor, Integer limit)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取上下游分组中的企业");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95820">查询上下游企业详情</a>。
   *
   * @param chainId 上下游 ID
   * @param corpId 已加入企业 ID，与 pendingCorpId 至少传一个，同时传时优先
   * @param pendingCorpId 待加入企业 ID
   * @return 企业所属分组、自定义 ID 及加入状态
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainCorpInfoResult getChainCorpInfo(String chainId, String corpId, String pendingCorpId)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询上下游企业详情");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97441">查询上下游成员自定义 ID</a>。
   *
   * @param chainId 上下游 ID
   * @param corpId 企业 ID
   * @param userId 企业成员 userid
   * @return 导入时指定的成员自定义 ID
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainUserIdResult getChainUserCustomId(String chainId, String corpId, String userId)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询上下游成员自定义 ID");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97442">查询下级企业加入的上下游</a>。
   *
   * @param corpId 可选，已加入的企业 ID
   * @return 下级企业加入的上下游列表
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainListResult getCorpSharedChainList(String corpId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询下级企业加入的上下游");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95822">从上下游移除企业</a>。
   *
   * @param chainId 上下游 ID
   * @param corpId 已加入企业 ID，与 pendingCorpId 至少传一个，同时传时优先
   * @param pendingCorpId 待加入企业 ID
   * @return 移除结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp removeChainCorp(String chainId, String corpId, String pendingCorpId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持从上下游移除企业");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95821">批量导入上下游联系人</a>。
   *
   * @param chainId 上下游 ID
   * @param contactList 企业及其联系人，同一时间仅允许一个导入任务，含管理后台任务
   * @return 异步任务 ID，提交成功后调用 WxCpService.getTaskResult(jobId) 查询实际结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainImportResult importChainContact(String chainId, List<WxCpChainContact> contactList)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持批量导入上下游联系人");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95818">查询上下游已添加客户的外部联系人 ID</a>。
   *
   * @param unionId 微信客户 unionid
   * @param openId 微信客户 openid
   * @param corpId 可选，省略则查询所有企业
   * @param massCallTicket 可选，用于数据初始化的大批量调用凭据
   * @return 按企业区分的外部联系人 ID
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainExternalUserResult unionIdToExternalUserId(
    String unionId, String openId, String corpId, String massCallTicket) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询上下游已添加客户的外部联系人 ID");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97357">获取上下游未添加客户的临时外部联系人 ID</a>。
   *
   * @param unionId 微信客户 unionid
   * @param openId 微信客户 openid
   * @return 未添加客户的 pendingId
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainPendingIdResult unionIdToPendingId(String unionId, String openId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取上下游未添加客户的临时外部联系人 ID");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97357">批量查询上下游客户原有的临时外部联系人 ID</a>。
   *
   * @param externalUserIds 外部联系人 ID，最多 100 个，上游应用须已调用 unionIdToPendingId
   * @param chatId 可选，传入后仅查询该群内客户
   * @return 外部联系人 ID 与 pendingId 的对应关系
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainPendingIdListResult externalUserIdToPendingId(List<String> externalUserIds, String chatId)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持批量查询上下游客户原有的临时外部联系人 ID");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95631">获取上下游对接规则 ID 列表</a>。
   *
   * @param chainId 上下游 ID
   * @return 当前上下游的对接规则 ID
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainRuleIdsResult listChainRuleIds(String chainId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取上下游对接规则 ID 列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95633">查询上下游对接规则详情</a>。
   *
   * @param chainId 上下游 ID
   * @param ruleId 对接规则 ID
   * @return 上游可联系的部门与成员以及下游适用范围
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainRuleInfoResult getChainRuleInfo(String chainId, Long ruleId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询上下游对接规则详情");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95634">新增上下游对接规则</a>。
   *
   * @param chainId 上下游 ID
   * @param ruleInfo 同时包含上下游两侧的对接范围
   * @return 创建的规则 ID
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainRuleIdResult addChainRule(String chainId, WxCpChainRule ruleInfo) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持新增上下游对接规则");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95635">更新上下游对接规则</a>。
   *
   * @param chainId 上下游 ID
   * @param ruleId 对接规则 ID
   * @param ruleInfo 同时包含上下游两侧的对接范围
   * @return 更新结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp modifyChainRule(String chainId, Long ruleId, WxCpChainRule ruleInfo) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持更新上下游对接规则");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95632">删除上下游对接规则</a>。
   *
   * @param chainId 上下游 ID
   * @param ruleId 对接规则 ID
   * @return 删除结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp deleteChainRule(String chainId, Long ruleId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持删除上下游对接规则");
  }
}
