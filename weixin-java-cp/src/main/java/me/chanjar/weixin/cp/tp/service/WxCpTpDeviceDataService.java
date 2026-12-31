package me.chanjar.weixin.cp.tp.service;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlDataRequest;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlDataResult;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlRuleGetResult;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlRuleRequest;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlRuleResult;
import me.chanjar.weixin.cp.bean.devicedata.WxCpDeviceAuthInfoResult;
import me.chanjar.weixin.cp.bean.devicedata.WxCpDeviceCheckinDataResult;
import me.chanjar.weixin.cp.bean.devicedata.WxCpDeviceTemperatureDataResult;

/** 第三方应用获取企业授权的智慧硬件数据。 */
public interface WxCpTpDeviceDataService {
  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/96029">获取门禁通行原始数据</a>。
   * 应用须具有门禁通行原始数据权限，企业须安装并二次授权设备。仅返回应用可见范围内的记录。
   * 通过 {@link WxCpTpService#getCorpToken(String, String)} 预先取得授权企业的应用凭据。
   *
   * @param request 按设备或成员筛选的查询条件，时间跨度不超过一个月，套件应用须填写 agentid
   * @param corpId 授权企业ID
   * @return 按设备上传时间排序的通行记录，nextCursor 非空时可继续查询，调用方负责去重
   * @throws IllegalArgumentException 查询条件无效
   * @throws WxErrorException 缺少授权企业凭据或企业微信调用失败
   */
  WxCpAccessControlDataResult getAccessControlData(WxCpAccessControlDataRequest request, String corpId)
    throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/96027">获取考勤打卡原始数据</a>。
   *
   * @param request 按设备或成员筛选的查询条件，时间跨度不超过一个月，套件应用须填写 agentid
   * @param corpId 授权企业ID
   * @return 考勤打卡原始数据分页结果
   * @throws IllegalArgumentException 查询条件无效
   * @throws WxErrorException 缺少授权企业凭据或企业微信调用失败
   */
  default WxCpDeviceCheckinDataResult getCheckinData(WxCpAccessControlDataRequest request, String corpId)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取考勤打卡原始数据");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/96028">获取温度检测原始数据</a>。
   *
   * @param request 按设备或成员筛选的查询条件，时间跨度不超过一个月，套件应用须填写 agentid
   * @param corpId 授权企业ID
   * @return 温度检测原始数据分页结果
   * @throws IllegalArgumentException 查询条件无效
   * @throws WxErrorException 缺少授权企业凭据或企业微信调用失败
   */
  default WxCpDeviceTemperatureDataResult getTemperatureData(WxCpAccessControlDataRequest request, String corpId)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取温度检测原始数据");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/96097">获取硬件授权结果</a>。
   *
   * @param agentId 应用id，仅套件应用需要填写该字段，可为null
   * @param corpId 授权企业ID
   * @return 企业授权读取数据的设备列表
   * @throws IllegalArgumentException corpId 为空或 agentId 无效
   * @throws WxErrorException 缺少授权企业凭据或企业微信调用失败
   */
  default WxCpDeviceAuthInfoResult getDeviceAuthInfo(Long agentId, String corpId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取硬件授权结果");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/96030">读取门禁通行规则</a>。
   *
   * @param deviceSn 打卡/门禁设备SN
   * @param corpId 授权企业ID
   * @return 已设置的门禁规则与远程开门规则
   * @throws IllegalArgumentException deviceSn 或 corpId 为空
   * @throws WxErrorException 缺少授权企业凭据或企业微信调用失败
   */
  default WxCpAccessControlRuleGetResult getAccessControlRule(String deviceSn, String corpId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持读取门禁通行规则");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/96031">写入门禁通行规则</a>。
   *
   * @param request 门禁规则创建请求（需至少包含 passRule 或 remotePassRule 之一）
   * @param corpId 授权企业ID
   * @return 创建结果（含 ruleId）
   * @throws IllegalArgumentException 请求参数无效
   * @throws WxErrorException 缺少授权企业凭据或企业微信调用失败
   */
  default WxCpAccessControlRuleResult addAccessControlRule(WxCpAccessControlRuleRequest request, String corpId)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持写入门禁通行规则");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/96221">修改门禁通行规则</a>。
   *
   * @param request 门禁规则修改请求（ruleId 必填，且至少包含 passRule 或 remotePassRule 之一）
   * @param corpId 授权企业ID
   * @return 修改结果
   * @throws IllegalArgumentException 请求参数无效
   * @throws WxErrorException 缺少授权企业凭据或企业微信调用失败
   */
  default WxCpAccessControlRuleResult modAccessControlRule(WxCpAccessControlRuleRequest request, String corpId)
    throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持修改门禁通行规则");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/96227">删除门禁通行规则</a>。
   *
   * @param ruleId 门禁规则标识 ID
   * @param corpId 授权企业ID
   * @return 接口响应
   * @throws IllegalArgumentException ruleId 或 corpId 为空
   * @throws WxErrorException 缺少授权企业凭据或企业微信调用失败
   */
  default WxCpBaseResp delAccessControlRule(String ruleId, String corpId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持删除门禁通行规则");
  }
}
