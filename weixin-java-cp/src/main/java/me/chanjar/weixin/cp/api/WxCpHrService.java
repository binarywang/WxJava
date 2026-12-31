package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.hr.WxCpHrEmployeeFieldData;
import me.chanjar.weixin.cp.bean.hr.WxCpHrEmployeeFieldDataResp;
import me.chanjar.weixin.cp.bean.hr.WxCpHrEmployeeFieldInfoResp;
import me.chanjar.weixin.cp.bean.hr.WxCpHrGetStaffInfoRequest;
import me.chanjar.weixin.cp.bean.hr.WxCpHrUpdateStaffInfoRequest;
import me.chanjar.weixin.cp.bean.hr.WxCpHrUpdateStaffInfoResp;

import java.util.List;

/**
 * 人事助手相关接口.
 * 官方文档：<a href="https://developer.work.weixin.qq.com/document/path/99131">获取员工字段配置</a>
 *
 * @author copilot
 */
public interface WxCpHrService {

  /**
   * 获取员工档案字段配置（无参推荐入口）.
   * <p>
   * 请求方式：GET（HTTPS）
   * 请求地址：https://qyapi.weixin.qq.com/cgi-bin/hr/get_fields?access_token=ACCESS_TOKEN
   * 官方文档：<a href="https://developer.work.weixin.qq.com/document/path/99131">获取员工字段配置</a>
   *
   * @return 字段配置信息响应
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpHrEmployeeFieldInfoResp getFieldInfo() throws WxErrorException {
    return getFieldInfo(null);
  }

  /**
   * 获取员工档案字段信息.
   * <p>
   * 请求方式：GET（HTTPS）
   * 请求地址：<a href="https://qyapi.weixin.qq.com/cgi-bin/hr/get_fields?access_token=ACCESS_TOKEN">获取员工字段配置</a>
   * 官方文档：<a href="https://developer.work.weixin.qq.com/document/path/99131">获取员工字段配置</a>
   *
   * @param fields 历史兼容保留参数（官方 GET 接口不接收 body 过滤参数）
   * @return 字段信息响应 wx cp hr employee field info resp
   * @throws WxErrorException the wx error exception
   */
  WxCpHrEmployeeFieldInfoResp getFieldInfo(List<String> fields) throws WxErrorException;

  /**
   * 获取员工档案数据.
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址：<a href="https://qyapi.weixin.qq.com/cgi-bin/hr/get_staff_info?access_token=ACCESS_TOKEN">获取员工花名册信息</a>
   * 官方文档：<a href="https://developer.work.weixin.qq.com/document/path/99132">获取员工花名册信息</a>
   *
   * @param userid 员工userid
   * @param fields 指定字段 ID 列表
   * @return 员工档案数据响应 wx cp hr employee field data resp
   * @throws WxErrorException the wx error exception
   */
  WxCpHrEmployeeFieldDataResp getEmployeeFieldInfo(String userid, List<String> fields) throws WxErrorException;

  /**
   * 获取员工档案数据.
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址：<a href="https://qyapi.weixin.qq.com/cgi-bin/hr/get_staff_info?access_token=ACCESS_TOKEN">获取员工花名册信息</a>
   * 官方文档：<a href="https://developer.work.weixin.qq.com/document/path/99132">获取员工花名册信息</a>
   *
   * @param userid 员工userid
   * @param getAll 是否获取全部字段信息
   * @param fields 指定字段 ID 列表（getAll 为 false 时不能为空）
   * @return 员工档案数据响应
   * @throws WxErrorException the wx error exception
   */
  WxCpHrEmployeeFieldDataResp getEmployeeFieldInfo(String userid, boolean getAll, List<String> fields) throws WxErrorException;

  /**
   * 获取员工花名册信息（支持指定 fieldid 与 sub_idx）.
   * <p>
   * 官方文档：<a href="https://developer.work.weixin.qq.com/document/path/99132">获取员工花名册信息</a>
   *
   * @param request 获取员工花名册信息请求
   * @return 员工花名册数据响应
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpHrEmployeeFieldDataResp getEmployeeFieldInfo(WxCpHrGetStaffInfoRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持 WxCpHrGetStaffInfoRequest");
  }

  /**
   * 更新员工档案数据.
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址：<a href="https://qyapi.weixin.qq.com/cgi-bin/hr/update_staff_info?access_token=ACCESS_TOKEN">更新员工花名册信息</a>
   * 官方文档：<a href="https://developer.work.weixin.qq.com/document/path/99133">更新员工花名册信息</a>
   *
   * @param userid    员工userid
   * @param fieldList 字段数据列表（作为 update_items 发送）
   * @throws WxErrorException the wx error exception
   */
  void updateEmployeeFieldInfo(String userid, List<WxCpHrEmployeeFieldData.FieldItem> fieldList) throws WxErrorException;

  /**
   * 更新员工花名册信息（完整支持 update_items / remove_items / insert_items）.
   * <p>
   * 官方文档：<a href="https://developer.work.weixin.qq.com/document/path/99133">更新员工花名册信息</a>
   *
   * @param request 更新请求
   * @return 更新结果响应
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpHrUpdateStaffInfoResp updateEmployeeFieldInfo(WxCpHrUpdateStaffInfoRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持 WxCpHrUpdateStaffInfoRequest");
  }
}
