package me.chanjar.weixin.cp.api;

import java.util.List;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceBatchResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceImportRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceImportResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityTrustDeviceListResult;

/** 企业微信安全管理可信设备接口。 */
public interface WxCpSecurityTrustDeviceService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98920">导入可信企业设备</a>。
   * 仅自建应用可调用，每次调用最多导入100条可信企业设备记录。
   *
   * @param request 待导入的设备信息列表
   * @return 导入结果列表，含成功设备编码及冲突设备编码
   * @throws IllegalArgumentException 设备列表为空、超过100条或必填硬件标识缺失
   * @throws WxErrorException         企业微信接口调用失败
   */
  WxCpSecurityTrustDeviceImportResult importDevices(WxCpSecurityTrustDeviceImportRequest request)
    throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98920">获取设备信息</a>。
   * 仅自建应用可调用。当获取未确认为可信企业设备的记录（status为2、4、6）时，MAC地址、序列号、主板UUID等将返回脱敏数据。
   *
   * @param type   查询设备类型：1-可信企业设备，2-未知设备，3-可信个人设备
   * @param cursor 分页游标，首次查询传null
   * @param limit  最大记录数（1~100），传null默认100
   * @return 设备列表及下一页游标
   * @throws IllegalArgumentException 参数不符合要求
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpSecurityTrustDeviceListResult listDevices(int type, String cursor, Integer limit)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现未提供获取设备信息接口");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98920">获取成员使用设备</a>。
   * 仅自建应用可调用。当获取未确认为可信企业设备的记录（status为2、4、6）时，MAC地址、序列号、主板UUID等将返回脱敏数据。
   *
   * @param lastLoginUserId 最后登录的成员userid
   * @param type            查询设备类型：1-可信企业设备，2-未知设备，3-可信个人设备
   * @return 成员使用的设备列表
   * @throws IllegalArgumentException 参数不符合要求
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpSecurityTrustDeviceListResult getDevicesByUser(String lastLoginUserId, int type)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现未提供获取成员使用设备接口");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98920">删除设备信息</a>。
   * 仅自建应用可调用，每次调用最多可删除100个设备。
   *
   * @param type           删除设备类型：1-可信企业设备，2-未知设备，3-可信个人设备
   * @param deviceCodeList 设备编码列表（1~100个）
   * @throws IllegalArgumentException 参数不符合要求
   * @throws WxErrorException         企业微信接口调用失败
   */
  default void deleteDevices(int type, List<String> deviceCodeList) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现未提供删除可信设备接口");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98920">确认为可信设备</a>。
   * 仅自建应用可调用，每次最多确认100个待管理员通过状态（status为3或4）的设备。
   *
   * @param deviceCodeList 设备编码列表（1~100个）
   * @return 确认成功与失败的设备编码列表
   * @throws IllegalArgumentException 设备列表不符合要求
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpSecurityTrustDeviceBatchResult approveDevices(List<String> deviceCodeList) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现未提供确认可信设备接口");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98920">驳回可信设备申请</a>。
   * 仅自建应用可调用，每次最多驳回100个待管理员通过状态（status为3或4）的设备。
   *
   * @param deviceCodeList 设备编码列表（1~100个）
   * @return 驳回成功与失败的设备编码列表
   * @throws IllegalArgumentException 设备列表不符合要求
   * @throws WxErrorException         企业微信接口调用失败
   */
  default WxCpSecurityTrustDeviceBatchResult rejectDevices(List<String> deviceCodeList) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现未提供驳回可信设备申请接口");
  }
}
