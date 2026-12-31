package me.chanjar.weixin.cp.tp.service;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.WxCpTpChatIdConvertResult;
import me.chanjar.weixin.cp.bean.WxCpTpConvertTmpExternalUserIdResult;
import me.chanjar.weixin.cp.bean.WxCpTpMassCallTicketResp;
import me.chanjar.weixin.cp.bean.WxCpTpOpenKfIdConvertResult;
import me.chanjar.weixin.cp.bean.WxCpTpOpenidMigrationResp;
import me.chanjar.weixin.cp.bean.WxCpTpTagIdListConvertResult;
import me.chanjar.weixin.cp.bean.WxCpTpUnionidToExternalUseridResult;
import me.chanjar.weixin.cp.bean.external.WxCpNewExternalUserIdList;

import java.util.List;

/**
 * <pre>
 *  企业微信三方应用ID转换接口
 *
 * </pre>
 *
 * @author cocoa
 */
public interface WxCpTpIdConvertService {

  /**
   * unionid与external_userid的关联
   * <a href="https://developer.work.weixin.qq.com/document/path/95900">查看文档</a>
   *
   * @param cropId      企业ID
   * @param unionid     微信客户的unionid
   * @param openid      微信客户的openid
   * @param subjectType 程序或公众号的主体类型： 0表示主体名称是企业的，1表示主体名称是服务商的
   * @return 转换结果
   * @throws WxErrorException 。
   */
  WxCpTpUnionidToExternalUseridResult unionidToExternalUserid(String cropId, String unionid, String openid,
                                                              Integer subjectType) throws WxErrorException;


  /**
   * 将企业主体下的客户标签ID转换成服务商主体下的客户标签ID.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96169">客户标签ID的转换</a>
   *
   * @param corpId            企业微信 ID
   * @param externalTagIdList 企业主体下的客户标签ID列表，最多不超过1000个
   * @return 客户标签转换结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpTpTagIdListConvertResult externalTagId(String corpId, String... externalTagIdList) throws WxErrorException;

  /**
   * 将企业主体下的微信客服ID转换成服务商主体下的微信客服ID.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/97064">微信客服ID的转换</a>
   *
   * @param corpId       企业微信 ID
   * @param openKfIdList 微信客服ID列表，最多不超过1000个
   * @return 微信客服ID转换结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpTpOpenKfIdConvertResult ConvertOpenKfId(String corpId, String... openKfIdList) throws WxErrorException;

  /**
   * 将应用获取的外部用户临时id tmp_external_userid，转换为 external_userid.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98741">tmp_external_userid的转换</a>
   *
   * @param corpId                企业微信Id
   * @param businessType          业务类型。1-会议 2-收集表 3-智能表
   * @param userType              转换的目标用户类型。1-客户 2-企业互联 3-上下游 4-互联企业（圈子）
   * @param tmpExternalUserIdList 外部用户临时id，最多不超过100个
   * @return 转换成功的结果列表
   * @throws WxErrorException .
   */
  WxCpTpConvertTmpExternalUserIdResult convertTmpExternalUserId(String corpId, int businessType, int userType, String... tmpExternalUserIdList) throws WxErrorException;

  /**
   * 获取接口大批量调用凭据
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96168">获取接口大批量调用凭据</a>
   *
   * @param corpId 授权企业corpid
   * @return 大批量调用凭据
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpMassCallTicketResp applyMassCallTicket(String corpId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取接口大批量调用凭据");
  }

  /**
   * unionid与external_userid的关联（支持大批量调用凭据）
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96168">获取接口大批量调用凭据</a>
   *
   * @param corpId         企业ID
   * @param unionid        微信客户的unionid
   * @param openid         微信客户的openid
   * @param subjectType    程序或公众号的主体类型：0表示企业，1表示服务商
   * @param massCallTicket 大批量调用凭据，可为null
   * @return 转换结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpUnionidToExternalUseridResult unionidToExternalUserid(String corpId, String unionid, String openid,
                                                                       Integer subjectType, String massCallTicket) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持带 mass_call_ticket 的 unionid 转换");
  }

  /**
   * 完成第三方应用 external_userid 迁移
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96516">企业微信账号ID安全性全面升级</a>
   *
   * @param corpId 授权企业corpid
   * @return 设置结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpBaseResp finishExternalUseridMigration(String corpId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持完成 external_userid 迁移");
  }

  /**
   * 获取企业 ID 迁移状态
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96518">代开发应用安全性升级</a>
   *
   * @param corpId 授权企业corpid
   * @return 企业 ID 迁移状态
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpOpenidMigrationResp getOpenidMigration(String corpId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取企业 ID 迁移状态");
  }

  /**
   * ID 迁移完成状态的设置（适用于第三方应用全量升级，不指定代开发 agentId）.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99378">ID迁移完成状态的设置</a>
   *
   * @param corpId      授权企业corpid
   * @param openidTypes id类型列表：1-userid与corpid; 3-external_userid、external_tagid、kfid和msgid
   * @return 设置结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpBaseResp finishOpenidMigration(String corpId, List<Integer> openidTypes) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持设置 ID 迁移完成状态");
  }

  /**
   * ID 迁移完成状态的设置（支持代开发应用按 agentId 维度设置迁移完成）.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99378">ID迁移完成状态的设置</a>
   *
   * @param corpId      授权企业corpid
   * @param agentId     企业代开发应用id（仅代开发应用需传入；为 null 时更新该企业下同服务商所有第三方应用对应状态）
   * @param openidTypes id类型列表：1-userid与corpid; 3-external_userid、external_tagid、kfid和msgid
   * @return 设置结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpBaseResp finishOpenidMigration(String corpId, Integer agentId, List<Integer> openidTypes)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持设置 ID 迁移完成状态");
  }

  /**
   * 申请代开发应用群 ID 升级.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99601">群ID的升级转换</a>
   *
   * @param corpId      授权企业 corpid
   * @param upgradeTime 完成升级的时间戳（不得早于当前时间或 7 天之后）
   * @return 设置结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpBaseResp applyToUpgradeChatId(String corpId, Long upgradeTime) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持申请群 ID 升级");
  }

  /**
   * 代开发应用群 ID 转换（升级前企业主体群 ID 转服务商主体群 ID）.
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99601">群ID的升级转换</a>
   *
   * @param corpId     授权企业 corpid
   * @param chatIdList 需要转换的群 ID 列表（最多 100 个）
   * @return 转换结果
   * @throws WxErrorException 微信错误异常
   */
  default WxCpTpChatIdConvertResult convertChatId(String corpId, List<String> chatIdList) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持群 ID 转换");
  }

  /**
   * 转换 external_userid（企业主体转服务商主体加密 external_userid）.
   * <p>
   * 仅代开发自建应用或第三方应用可调用；external_userid 对应的跟进人需要在应用可见范围内。
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/97104">代开发应用安全性升级</a>
   *
   * @param corpId             授权企业 corpid
   * @param externalUserIdList 旧外部联系人 id 列表，最多不超过 1000 个
   * @return 转换结果列表
   * @throws WxErrorException 微信错误异常
   */
  default WxCpNewExternalUserIdList getNewExternalUserId(String corpId, String... externalUserIdList)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持转换 external_userid");
  }

  /**
   * 转换客户群成员 external_userid.
   * <p>
   * 仅代开发自建应用或第三方应用可调用；客户群的群主需要在应用可见范围内。
   * <p>
   * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/97104">代开发应用安全性升级</a>
   *
   * @param corpId             授权企业 corpid
   * @param chatId             客户群 ID
   * @param externalUserIdList 旧外部联系人 id 列表，最多不超过 1000 个
   * @return 转换结果列表
   * @throws WxErrorException 微信错误异常
   */
  default WxCpNewExternalUserIdList getGroupChatNewExternalUserId(String corpId, String chatId,
                                                                  String... externalUserIdList)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持转换客户群成员 external_userid");
  }
}
