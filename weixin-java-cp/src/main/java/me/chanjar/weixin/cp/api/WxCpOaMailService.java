package me.chanjar.weixin.cp.api;

import java.util.List;
import lombok.NonNull;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailAliases;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailCommonSendRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailContent;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailGroup;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailGroupSearch;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailMeetingSendRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailPage;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailScheduleSendRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailUnreadCount;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailUserOption;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailUserOptions;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailVipPage;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailVipResult;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailAuthCodeList;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailList;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailResult;

/**
 * 企业微信邮件相关接口。请先在邮件应用配置调用权限，避免记录邮件原文、成员信息或客户端专用密码。
 * <a href="https://developer.work.weixin.qq.com/document/path/95486">邮件</a>
 *
 * @author Hugo
 */
public interface WxCpOaMailService {

  /**
   * 发送普通邮件
   * 应用可以通过该接口发送普通邮件，支持附件能力。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/exmail/app/compose_send?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 发送普通邮件请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp mailCommonSend(@NonNull WxCpMailCommonSendRequest request) throws WxErrorException;

  /**
   * 发送日程邮件
   * 应用可以通过该接口发送日程邮件。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/exmail/app/compose_send?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 发送日程邮件请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp mailScheduleSend(@NonNull WxCpMailScheduleSendRequest request) throws WxErrorException;

  /**
   * 发送会议邮件
   * 应用可以通过该接口发送会议邮件。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/exmail/app/compose_send?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 发送会议邮件请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  WxCpBaseResp mailMeetingSend(@NonNull WxCpMailMeetingSendRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97369">分页查询应用收件箱</a>。
   *
   * @param beginTime 开始时间，Unix时间戳，单位秒
   * @param endTime 结束时间，Unix时间戳，单位秒
   * @param cursor 上一页返回的游标，首页可为空
   * @param limit 每页数量，默认100，最多1000
   * @return 邮件ID列表、游标及是否还有下一页
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMailPage listAppMails(
    long beginTime, long endTime, String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持分页查询应用收件箱");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97979">读取应用邮箱邮件原文</a>。
   *
   * @param mailId 收件箱列表中的邮件ID
   * @return 未经转换的EML邮件内容
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMailContent readAppMail(String mailId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持读取应用邮箱邮件原文");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97373">更新应用邮箱账号</a>。
   * 原账号作为别名继续收信，仅已授权的自建应用可调用。
   *
   * @param newEmail 新的应用邮箱地址
   * @return 更新结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp updateAppEmailAlias(String newEmail) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持更新应用邮箱账号");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97991">查询应用邮箱账号及别名</a>。
   * 仅已授权的自建应用可调用。
   *
   * @return 主邮箱地址和收信别名
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMailAliases getAppEmailAlias() throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询应用邮箱账号及别名");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95510">创建邮件群组</a>。
   * 仅已授权的自建应用可调用。自定义发信权限时须指定允许的邮箱、部门或标签。
   *
   * @param group 群组邮箱、名称及至少一项非空的成员范围
   * @return 创建结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp createMailGroup(WxCpMailGroup group) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持创建邮件群组");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97995">更新邮件群组</a>。
   * 只可修改本应用创建的群组。省略列表保持原值，空列表清空对应成员，不能清空所有成员。
   *
   * @param group 必填群组邮箱，其余字段按需设置
   * @return 更新结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp updateMailGroup(WxCpMailGroup group) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持更新邮件群组");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97996">删除邮件群组</a>。
   *
   * @param groupId 本应用创建的群组邮箱
   * @return 删除结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp deleteMailGroup(String groupId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持删除邮件群组");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97997">获取邮件群组详情</a>。
   *
   * @param groupId 本应用创建的群组邮箱
   * @return 群组成员和发信权限
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMailGroup getMailGroup(String groupId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取邮件群组详情");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97998">搜索邮件群组</a>。
   *
   * @param fuzzy 是否模糊搜索，false获取全部
   * @param groupId 可选的群组邮箱关键词
   * @return 本应用创建的匹配群组及数量
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMailGroupSearch searchMailGroups(boolean fuzzy, String groupId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持搜索邮件群组");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95511">创建公共邮箱</a>。
   * 仅已授权的自建应用可调用，默认不申请客户端专用密码。
   *
   * @param request 邮箱地址、名称及至少一项非空的使用权限
   * @return 公共邮箱ID及按需生成的客户端专用密码，密码仅返回一次
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpPublicMailResult createPublicMailbox(WxCpPublicMailRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持创建公共邮箱");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98000">更新公共邮箱</a>。
   * 列表省略时保持原值，传空列表清空对应范围。别名覆盖更新。通过接口创建的有效客户端专用密码最多10个。
   *
   * @param id 本应用创建的公共邮箱ID
   * @param request 仅指定需要更新的字段，不支持修改邮箱地址
   * @return 更新结果及按需生成的客户端专用密码，密码仅返回一次
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpPublicMailResult updatePublicMailbox(long id, WxCpPublicMailRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持更新公共邮箱");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98001">删除公共邮箱</a>。
   *
   * @param id 本应用创建的公共邮箱ID
   * @return 删除结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp deletePublicMailbox(long id) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持删除公共邮箱");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98002">批量查询公共邮箱详情</a>。
   *
   * @param ids 本应用创建的非空公共邮箱ID列表
   * @return 公共邮箱详情，包含使用权限和别名
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpPublicMailList getPublicMailboxes(List<Long> ids) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持批量查询公共邮箱详情");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98003">搜索公共邮箱</a>。
   *
   * @param fuzzy 是否模糊搜索，false获取全部
   * @param email 可选的公共邮箱名称或邮箱地址
   * @return 本应用创建的匹配公共邮箱，包含ID、名称和地址
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpPublicMailList searchPublicMailboxes(boolean fuzzy, String email) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持搜索公共邮箱");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99316">批量分配邮箱高级功能</a>。
   * 仅已授权的自建应用可调用。接口成功时仍应检查失败列表。
   *
   * @param userIds 应用可见范围内的1至100个成员用户ID
   * @return 成功和失败的成员列表
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMailVipResult batchAddMailVip(List<String> userIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持批量分配邮箱高级功能");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99317">批量撤销邮箱高级功能</a>。
   * 仅已授权的自建应用可调用。接口成功时仍应检查失败列表。
   *
   * @param userIds 应用可见范围内的1至100个成员用户ID
   * @return 成功和失败的成员列表
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMailVipResult batchDeleteMailVip(List<String> userIds) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持批量撤销邮箱高级功能");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/100183">查询公共邮箱客户端专用密码元数据</a>。
   *
   * @param id 公共邮箱ID
   * @return 客户端专用密码ID、创建时间、最后使用时间和备注，不含密码原文
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpPublicMailAuthCodeList listPublicMailboxAuthCodes(long id) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询公共邮箱客户端专用密码元数据");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/100184">删除公共邮箱客户端专用密码</a>。
   *
   * @param id 公共邮箱ID
   * @param authCodeId 待删除的客户端专用密码ID
   * @return 删除结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp deletePublicMailboxAuthCode(long id, long authCodeId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持删除公共邮箱客户端专用密码");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99318">分页查询邮箱高级功能账号</a>。
   * 请根据 has_more 判断是否继续翻页，每页可能少于指定条数。
   *
   * @param cursor 上一页返回的游标，首页可为空
   * @param limit 单页上限，默认100，最大200
   * @return 应用可见的高级功能成员及翻页信息
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMailVipPage listMailVipMembers(String cursor, Integer limit) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持分页查询邮箱高级功能账号");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95512">启用或禁用邮箱账号</a>。
   * 仅已授权的自建应用可调用，不能禁用超级管理员和企业创建人的邮箱。
   *
   * @param userId 成员用户ID，与业务邮箱ID至少指定一项
   * @param publicEmailId 业务邮箱ID，同时指定时只操作成员邮箱
   * @param enabled true启用，false禁用
   * @return 操作结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp setMailboxEnabled(String userId, Long publicEmailId, boolean enabled)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持启用或禁用邮箱账号");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95514">查询成员邮箱未读数</a>。
   *
   * @param userId 成员用户ID
   * @return 当前未读邮件数
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMailUnreadCount getUnreadMailCount(String userId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询成员邮箱未读数");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95513">获取成员邮箱功能属性</a>。
   *
   * @param userId 成员用户ID
   * @param types 功能类型，1强制安全登录，2为IMAP/SMTP，3为POP/SMTP，4安全登录
   * @return 功能类型和当前开关状态
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpMailUserOptions getMailUserOptions(String userId, List<Integer> types) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取成员邮箱功能属性");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98008">更新成员邮箱功能属性</a>。
   *
   * @param userId 成员用户ID
   * @param options 要修改的功能列表，取值为字符串1或0
   * @return 更新结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp updateMailUserOptions(String userId, List<WxCpMailUserOption> options)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持更新成员邮箱功能属性");
  }
}
