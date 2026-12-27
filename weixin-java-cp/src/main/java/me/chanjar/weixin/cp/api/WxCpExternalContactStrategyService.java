package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.external.WxCpUserExternalTagGroupInfo;
import me.chanjar.weixin.cp.bean.external.WxCpUserExternalTagGroupList;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpCustomerStrategyCreateRequest;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpCustomerStrategyEditRequest;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpCustomerStrategyInfo;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpMomentStrategyCreateRequest;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpMomentStrategyEditRequest;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpMomentStrategyInfo;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyCreateResult;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyList;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyRange;

import java.util.List;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyTagAddRequest;

/**
 * 客户联系和客户朋友圈规则组管理。应用只能管理本应用创建的规则组和标签。
 * 子规则组继承父组权限，管理范围必须是父组的子集，最多支持五层。
 * 创建和编辑规则组时请串行调用。
 */
public interface WxCpExternalContactStrategyService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94883">获取客户联系规则组列表</a>。
   *
   * @param cursor 首次查询传 null，续查传上一页的 nextCursor
   * @param limit 每页条数，传 null 时默认 1000，最大 1000
   * @return 规则组 ID 和下一页游标
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpStrategyList getCustomerStrategyList(String cursor, Integer limit) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94883">获取客户联系规则组详情</a>。
   *
   * @param strategyId 规则组 ID
   * @return 包含管理员和权限的规则组信息
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpCustomerStrategyInfo getCustomerStrategy(long strategyId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94883">获取客户联系规则组管理范围</a>。
   *
   * @param strategyId 规则组 ID
   * @param cursor 首次查询传 null，续查传上一页的 nextCursor
   * @param limit 每页条数，传 null 时默认 1000，最大 1000
   * @return 成员、部门节点和下一页游标
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpStrategyRange getCustomerStrategyRange(long strategyId, String cursor, Integer limit)
    throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94883">创建客户联系规则组</a>。
   * 请串行创建，子组继承父组权限。
   *
   * @param request 名称、管理员、权限和管理范围。单次最多 100 个管理节点。
   * @return 新规则组 ID
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpStrategyCreateResult createCustomerStrategy(WxCpCustomerStrategyCreateRequest request)
    throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94883">编辑客户联系规则组及管理范围</a>。
   * 请串行编辑，传入管理员列表或权限时会覆盖相应的原配置。
   *
   * @param request 规则组 ID 和需变更的字段。单次最多 100 个管理节点。
   * @return 编辑结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpBaseResp editCustomerStrategy(WxCpCustomerStrategyEditRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94883">删除客户联系规则组</a>。
   *
   * @param strategyId 规则组 ID
   * @return 删除结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpBaseResp deleteCustomerStrategy(long strategyId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94890">获取客户朋友圈规则组列表</a>。
   *
   * @param cursor 首次查询传 null，续查传上一页的 nextCursor
   * @param limit 每页条数，传 null 时默认 1000，最大 1000
   * @return 规则组 ID 和下一页游标
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpStrategyList getMomentStrategyList(String cursor, Integer limit) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94890">获取客户朋友圈规则组详情</a>。
   *
   * @param strategyId 规则组 ID
   * @return 包含管理员和权限的规则组信息
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMomentStrategyInfo getMomentStrategy(long strategyId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94890">获取客户朋友圈规则组管理范围</a>。
   *
   * @param strategyId 规则组 ID
   * @param cursor 首次查询传 null，续查传上一页的 nextCursor
   * @param limit 每页条数，传 null 时默认 1000，最大 1000
   * @return 成员、部门节点和下一页游标
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpStrategyRange getMomentStrategyRange(long strategyId, String cursor, Integer limit)
    throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94890">创建客户朋友圈规则组</a>。
   * 请串行创建，子组继承父组权限。
   *
   * @param request 名称、管理员、权限和管理范围。
   * @return 新规则组 ID
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpStrategyCreateResult createMomentStrategy(WxCpMomentStrategyCreateRequest request)
    throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94890">编辑客户朋友圈规则组及管理范围</a>。
   * 请串行编辑，传入管理员列表或权限时会覆盖相应的原配置。
   *
   * @param request 规则组 ID 和需变更的字段。
   * @return 编辑结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpBaseResp editMomentStrategy(WxCpMomentStrategyEditRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94890">删除客户朋友圈规则组</a>。
   *
   * @param strategyId 规则组 ID
   * @return 删除结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpBaseResp deleteMomentStrategy(long strategyId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94882">获取规则组下的客户标签</a>。
   * 两种 ID 列表均为空时查询全部标签。
   *
   * @param strategyId 可选的规则组 ID
   * @param tagIds 可选的标签 ID 列表
   * @param groupIds 可选的标签组 ID 列表，非空时忽略标签 ID
   * @return 标签组及其所属规则组和标签
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpUserExternalTagGroupList getStrategyTagList(
    Long strategyId, List<String> tagIds, List<String> groupIds) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94882">为一级规则组添加客户标签</a>。
   * 组名称已存在时加入同名标签组，不支持创建空标签组。
   *
   * @param request 一级规则组、标签组和待添加的标签
   * @return 标签组及新建的标签
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpUserExternalTagGroupInfo addStrategyTag(WxCpStrategyTagAddRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94882">编辑规则组下的客户标签或标签组</a>。
   * 此接口不能更换所属规则组。
   *
   * @param id 标签或标签组 ID
   * @param name 新名称，最多 30 个字符，不修改传 null
   * @param order 排序值，0 至 4294967295，不修改传 null
   * @return 编辑结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpBaseResp editStrategyTag(String id, String name, Long order) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94882">删除规则组下的客户标签或标签组</a>。
   * 两种 ID 列表可同时传入。删除组内最后一个标签时企业微信会自动删除该组。
   *
   * @param tagIds 待删除的标签 ID 列表
   * @param groupIds 待删除的标签组 ID 列表
   * @return 删除结果
   * @throws IllegalArgumentException 两种 ID 列表同时为空
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpBaseResp deleteStrategyTag(List<String> tagIds, List<String> groupIds) throws WxErrorException;
}
