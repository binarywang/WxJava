package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.VehicleParkingNotifyResult;
import com.github.binarywang.wxpay.bean.notify.VehicleTransactionNotifyResult;
import com.github.binarywang.wxpay.bean.parking.ParkingCreateRequest;
import com.github.binarywang.wxpay.bean.parking.ParkingCreateResult;
import com.github.binarywang.wxpay.bean.parking.ParkingTransactionRequest;
import com.github.binarywang.wxpay.bean.parking.ParkingTransactionResult;
import com.github.binarywang.wxpay.bean.parking.PlateServiceQueryRequest;
import com.github.binarywang.wxpay.bean.parking.PlateServiceResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * 微信支付分停车服务 API.
 * <p>
 * 官方文档目录：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012077223">微信支付分停车服务</a>
 * </p>
 */
public interface VehicleParkingService {

  /**
   * <pre>
   * 创建停车入场 API
   * 车辆入场以后，商户调用该接口，创建停车入场信息。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4012533937">创建停车入场</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/vehicle/parking/parkings
   * </pre>
   *
   * @param request 创建停车入场请求参数
   * @return 创建停车入场结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingCreateResult createParking(ParkingCreateRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询车牌服务开通信息 API
   * 商户首先请求查询车牌服务开通信息接口，确认该车牌是否被该用户开通车主服务，以及车牌具体服务开通状态。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4012534043">查询车牌服务开通信息</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/vehicle/parking/services/find
   * </pre>
   *
   * @param request 查询车牌服务开通信息请求参数
   * @return 车牌服务开通信息结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  PlateServiceResult findPlateService(PlateServiceQueryRequest request) throws WxPayException;

  /**
   * <pre>
   * 扣费受理 API
   * 商户请求扣费受理接口，会完成订单受理。微信支付进行异步扣款，支付完成后，会将订单支付结果发送给商户。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4012534352">扣费受理</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/vehicle/transactions/parking
   * </pre>
   *
   * @param request 扣费受理请求参数
   * @return 扣费受理订单信息
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingTransactionResult createTransaction(ParkingTransactionRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询订单 API
   * 通过商户订单号查询微信支付分停车服务扣费订单状态。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4012534308">查询订单</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/vehicle/transactions/out-trade-no/{out_trade_no}
   * </pre>
   *
   * @param outTradeNo 商户订单号（必填，长度不超过32）
   * @return 订单查询结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  ParkingTransactionResult queryTransactionByOutTradeNo(String outTradeNo) throws WxPayException;

  /**
   * <pre>
   * 解析订单支付结果通知回调
   * 验签并解密微信支付发送的停车服务订单支付/失败/还款通知（TRANSACTION.SUCCESS / TRANSACTION.FAIL / TRANSACTION.PAY_BACK）。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4012284311">订单支付结果通知</a>
   * </pre>
   *
   * @param notifyData 回调通知原始报文
   * @param header     微信支付回调请求头，若为 null 则跳过签名校验（仅限已完成验签场景）
   * @return 解析后的订单支付结果通知
   * @throws WxPayException 验签、解密失败或通知事件类型不匹配
   */
  VehicleTransactionNotifyResult parseTransactionNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException;

  /**
   * <pre>
   * 解析停车入场状态变更通知回调
   * 验签并解密微信支付发送的停车入场状态变更异步通知。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4012284177">停车入场状态变更通知</a>
   * </pre>
   *
   * @param notifyData 回调通知原始报文
   * @param header     微信支付回调请求头，若为 null 则跳过签名校验（仅限已完成验签场景）
   * @return 解析后的停车入场状态变更通知结果
   * @throws WxPayException 验签、解密失败或通知内容异常
   */
  VehicleParkingNotifyResult parseParkingNotifyResult(String notifyData, SignatureHeader header) throws WxPayException;
}
