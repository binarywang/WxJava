package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureApplyIdListRequest;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureApplyIdListResult;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureApprovalInfoResult;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureSetApprovalDetailRequest;

/**
 * 企业微信高级功能成员申请管理接口.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99860">高级功能</a></p>
 *
 * @author Binary Wang
 */
public interface WxCpAdvancedFeatureService {

  /**
   * 设置企业成员高级功能申请单的审批信息.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99880">设置审批单审批信息</a></p>
   *
   * @param request 审批详情设置请求
   * @return 接口响应
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpBaseResp setApprovalDetail(WxCpAdvancedFeatureSetApprovalDetailRequest request) throws WxErrorException;

  /**
   * 批量获取企业成员高级功能申请单的 ID 信息.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99883">批量获取申请单ID</a></p>
   *
   * @param request 批量查询请求参数
   * @return 申请单 ID 列表及分页信息
   * @throws IllegalArgumentException 参数不合法
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpAdvancedFeatureApplyIdListResult getApplyIdList(WxCpAdvancedFeatureApplyIdListRequest request)
      throws WxErrorException;

  /**
   * 获取企业成员高级功能申请单的详细信息.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99885">获取申请单详细信息</a></p>
   *
   * @param applyId 申请 ID，不能为空
   * @return 申请单详细信息
   * @throws IllegalArgumentException applyId 为空
   * @throws WxErrorException         微信接口调用失败
   */
  WxCpAdvancedFeatureApprovalInfoResult getApprovalInfo(String applyId) throws WxErrorException;
}
