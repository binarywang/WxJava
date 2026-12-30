package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationListResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationQueryResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationSubmitRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationSubmitResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingApplicationWithdrawResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingEntrySyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingEntrySyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExitSyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExitSyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExtPaymentSyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingExtPaymentSyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingFeeQueryRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingFeeQueryResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingLotQueryResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingPaymentSyncRequest;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingPaymentSyncResult;
import com.github.binarywang.wxpay.bean.parkingreminder.ParkingQueryTransInfoNotifyResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * 微信支付停车缴费提醒服务 API.
 * <p>
 * 官方文档目录：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557780">停车缴费服务</a>
 * </p>
 */
public interface ParkingReminderService {

  /**
   * <pre>
   * 提交停车场进件申请 API
   * 停车场接入停车缴费提醒服务时，向微信支付提交停车场基础信息及计费规则进件申请。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4019557780">提交停车场进件申请</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/parking/reminders/application
   * </pre>
   *
   * @param request 停车场进件申请参数
   * @return 进件申请应答结果（含停车场进件审核单号）
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingApplicationSubmitResult submitApplication(ParkingApplicationSubmitRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询停车场进件申请单 API
   * 根据停车场进件审核单号和商户停车场ID查询进件审核进度与审核意见。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4019557794">查询停车场进件申请单</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/parking/reminders/application/query
   * </pre>
   *
   * @param parkingLotAuditNo 停车场进件审核单号，必填，长度不超过64
   * @param outParkingLotId   商户停车场ID，必填，长度不超过64
   * @return 进件申请单详情及微信停车场ID
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingApplicationQueryResult queryApplication(String parkingLotAuditNo, String outParkingLotId) throws WxPayException;

  /**
   * <pre>
   * 批量查询停车场进件申请单 API
   * 根据商户停车场ID分页查询进件申请单列表。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4019557811">批量查询停车场进件申请单</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/parking/reminders/applications
   * </pre>
   *
   * @param outParkingLotId 商户停车场ID，必填，长度不超过64
   * @param offset          分页偏移量，选填，从0开始
   * @param limit           每页返回条数，选填，默认10
   * @return 进件申请单列表及微信停车场ID
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingApplicationListResult listApplications(String outParkingLotId, Long offset, Long limit) throws WxPayException;

  /**
   * <pre>
   * 撤回停车场进件申请 API
   * 撤回尚未审核完成的停车场进件申请。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4019557799">撤回停车场进件申请</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/parking/reminders/application/withdraw
   * </pre>
   *
   * @param parkingLotAuditNo 停车场进件审核单号，必填，长度不超过64
   * @param outParkingLotId   商户停车场ID，必填，长度不超过64
   * @return 撤回进件申请应答结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingApplicationWithdrawResult withdrawApplication(String parkingLotAuditNo, String outParkingLotId)
    throws WxPayException;

  /**
   * <pre>
   * 同步车辆入场通知 API
   * 车辆进入停车场时同步入场信息，触发后续停车缴费提醒服务链路。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4019557757">同步车辆入场通知</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/parking/reminders/entry
   * </pre>
   *
   * @param request 车辆入场同步请求参数
   * @return 同步车辆入场应答结果（含微信停车单号）
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingEntrySyncResult syncEntry(ParkingEntrySyncRequest request) throws WxPayException;

  /**
   * <pre>
   * 同步车辆离场通知 API
   * 车辆离开停车场时同步离场信息，并可选携带支付结果信息。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4019557725">同步车辆离场通知</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/parking/reminders/exit
   * </pre>
   *
   * @param request 车辆离场同步请求参数
   * @return 同步车辆离场应答结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingExitSyncResult syncExit(ParkingExitSyncRequest request) throws WxPayException;

  /**
   * <pre>
   * 同步支付结果通知 API
   * 车辆缴费完成后向微信支付同步支付结果通知。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4019557765">同步支付结果通知</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/parking/reminders/payment
   * </pre>
   *
   * @param request 支付结果同步请求参数
   * @return 同步支付结果应答
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingPaymentSyncResult syncPayment(ParkingPaymentSyncRequest request) throws WxPayException;

  /**
   * <pre>
   * 同步外部支付结果通知 API
   * 同步月卡、季卡、会员等外部支付结果通知。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4020338487">同步外部支付结果通知</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/parking/reminders/ext-payment
   * </pre>
   *
   * @param request 外部支付结果同步请求参数
   * @return 同步外部支付结果应答
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingExtPaymentSyncResult syncExtPayment(ParkingExtPaymentSyncRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询停车场信息 API
   * 根据商户停车场ID或微信停车场ID查询已入驻停车场基础配置及开启状态（两者至少传一个，同时传入时以微信停车场ID为准）。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4023070758">查询停车场信息</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/parking/reminders/parking-lot
   * </pre>
   *
   * @param outParkingLotId 商户停车场ID，选填，长度不超过64
   * @param wxParkingLotId  微信停车场ID，选填，长度不超过64
   * @return 停车场信息及开启状态
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingLotQueryResult queryParkingLot(String outParkingLotId, String wxParkingLotId) throws WxPayException;

  /**
   * <pre>
   * 查询停车费用 API
   * 根据商户停车单号（及可选车牌号、商户停车场ID）查询当前停车状态与计费金额详情。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4019557825">查询停车费用</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/parking/reminders/parking-fee
   * </pre>
   *
   * @param request 查询停车费用请求参数
   * @return 停车费用查询结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingFeeQueryResult queryParkingFee(ParkingFeeQueryRequest request) throws WxPayException;

  /**
   * <pre>
   * 解析停车缴费服务商户查费回调通知（PARKING_FEE.QUERY_TRANS_INFO）
   * 完成请求头签名校验并使用 APIv3 密钥解密回调业务参数。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4024070065">商户查费回调</a>
   * </pre>
   *
   * @param notifyData 回调通知报文体（JSON）
   * @param header     微信支付回调请求头（可选；传入时强制校验签名）
   * @return 解析并解密后的查费请求参数（包含商户停车单号、车牌号与商户停车场ID）
   * @throws WxPayException 签名校验或解密失败时抛出
   * @throws UnsupportedOperationException 当前实现未覆写该方法时抛出
   */
  default ParkingQueryTransInfoNotifyResult parseQueryTransInfoNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持解析停车缴费服务商户查费回调通知");
  }
}
