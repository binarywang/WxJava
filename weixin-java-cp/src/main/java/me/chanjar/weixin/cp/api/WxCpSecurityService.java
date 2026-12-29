package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityAdminOperLogRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityAdminOperLogResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityFileOperRecordRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityFileOperRecordResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityMemberOperLogRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityMemberOperLogResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityScreenOperRecordRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityScreenOperRecordResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityServerDomainIp;

/** 企业微信安全管理与审计日志接口。 */
public interface WxCpSecurityService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/100079">获取企业微信域名IP信息</a>。
   * 仅自建应用可调用，须配置到「我的企业 - 设置 - 域名IP - 可调用API的应用」中。
   *
   * @return 最新域名与IP信息列表
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpSecurityServerDomainIp getServerDomainIp() throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98079">获取文件操作记录</a>。
   * 启用「文件防泄漏」的企业可通过本接口查询文件上传、下载、转发等操作记录，单次查询时间跨度不超过14天。
   *
   * @param request 查询条件（startTime、endTime必填）
   * @return 文件操作记录及分页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpSecurityFileOperRecordResult getFileOperRecord(WxCpSecurityFileOperRecordRequest request)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现未提供获取文件操作记录接口");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/100128">获取截屏/录屏操作记录</a>。
   * 启用「截屏/录屏管理」的企业可通过本接口查询截屏与录屏操作记录，单次查询时间跨度不超过14天。
   *
   * @param request 查询条件（startTime、endTime必填）
   * @return 截屏/录屏操作记录及分页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpSecurityScreenOperRecordResult getScreenOperRecord(WxCpSecurityScreenOperRecordRequest request)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现未提供获取截屏/录屏操作记录接口");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/100178">获取成员操作记录</a>。
   * 需具有「获取成员操作记录」权限，且仅返回操作人在应用可见范围内的记录，单次查询时间跨度不超过7天。
   *
   * @param request 查询条件（startTime、endTime必填）
   * @return 成员操作记录及分页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpSecurityMemberOperLogResult listMemberOperLog(WxCpSecurityMemberOperLogRequest request)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现未提供获取成员操作记录接口");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/100179">获取管理端操作日志</a>。
   * 需具有「获取管理端操作日志」权限，单次查询时间跨度不超过7天。
   *
   * @param request 查询条件（startTime、endTime必填）
   * @return 管理端操作日志及分页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpSecurityAdminOperLogResult listAdminOperLog(WxCpSecurityAdminOperLogRequest request)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现未提供获取管理端操作日志接口");
  }
}
