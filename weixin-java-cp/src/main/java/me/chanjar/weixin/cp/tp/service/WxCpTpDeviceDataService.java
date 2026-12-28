package me.chanjar.weixin.cp.tp.service;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlDataRequest;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlDataResult;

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
}
