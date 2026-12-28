package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.merchanttransfer.*;
import com.github.binarywang.wxpay.bean.transfer.ReservationTransferBatchGetResult;
import com.github.binarywang.wxpay.bean.transfer.ReservationTransferBatchRequest;
import com.github.binarywang.wxpay.bean.transfer.ReservationTransferBatchResult;
import com.github.binarywang.wxpay.bean.transfer.ReservationTransferNotifyResult;
import com.github.binarywang.wxpay.bean.transfer.UserAuthorizationStatusResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import java.io.File;
import java.io.IOException;

/**
 * 商家转账到零钱（直联商户）
 *
 * @author glz
 * created on  2022-6-11
 */
public interface MerchantTransferService {

  /**
   * 发起商家转账API
   * <p>
   * 适用对象：直连商户
   * 文档详见: https://pay.weixin.qq.com/wiki/doc/apiv3/apis/chapter4_3_1.shtml
   * 请求URL：https://api.mch.weixin.qq.com/v3/transfer/batches
   * 请求方式：POST
   * 接口限频： 单个商户 50QPS，如果超过频率限制，会报错FREQUENCY_LIMITED，请降低频率请求。
   * 是否需要证书：是
   *
   * @param request the request
   * @return transfer create result
   * @throws WxPayException the wx pay exception
   */
  TransferCreateResult createTransfer(TransferCreateRequest request) throws WxPayException;

  /**
   * 微信批次单号查询批次单API
   * <p>
   * 适用对象：直连商户
   * 文档详见: https://pay.weixin.qq.com/wiki/doc/apiv3/apis/chapter4_3_2.shtml
   * 请求URL：https://api.mch.weixin.qq.com/v3/transfer/batches/batch-id/{batch_id}
   * 请求方式：GET
   * 接口限频： 单个商户 50QPS，如果超过频率限制，会报错FREQUENCY_LIMITED，请降低频率请求。
   *
   * @param request the request
   * @return batches query result
   * @throws WxPayException the wx pay exception
   */
  BatchesQueryResult queryWxBatches(WxBatchesQueryRequest request) throws WxPayException;

  /**
   * 微信明细单号查询明细单API
   * <p>
   * 适用对象：直连商户
   * 文档详见: https://pay.weixin.qq.com/wiki/doc/apiv3/apis/chapter4_3_3.shtml
   * 请求URL：https://api.mch.weixin.qq.com/v3/transfer/batches/batch-id/{batch_id}/details/detail-id/{detail_id}
   * 请求方式：GET
   * 接口限频： 单个商户 50QPS，如果超过频率限制，会报错FREQUENCY_LIMITED，请降低频率请求。
   *
   * @param request the request
   * @return details query result
   * @throws WxPayException the wx pay exception
   */
  DetailsQueryResult queryWxDetails(WxDetailsQueryRequest request) throws WxPayException;

  /**
   * 商家批次单号查询批次单API
   * <p>
   * 适用对象：直连商户
   * 文档详见: https://pay.weixin.qq.com/wiki/doc/apiv3/apis/chapter4_3_5.shtml
   * 请求URL：https://api.mch.weixin.qq.com/v3/transfer/batches/out-batch-no/{out_batch_no}
   * 请求方式：GET
   * 接口限频： 单个商户 50QPS，如果超过频率限制，会报错FREQUENCY_LIMITED，请降低频率请求。
   *
   * @param request the request
   * @return batches query result
   * @throws WxPayException the wx pay exception
   */
  BatchesQueryResult queryMerchantBatches(MerchantBatchesQueryRequest request) throws WxPayException;

  /**
   * 商家明细单号查询明细单API
   * <p>
   * 适用对象：直连商户
   * 文档详见: https://pay.weixin.qq.com/wiki/doc/apiv3/apis/chapter4_3_6.shtml
   * 请求URL：https://api.mch.weixin.qq.com/v3/transfer/batches/out-batch-no/{out_batch_no}/details/out-detail-no/{out_detail_no}
   * 请求方式：GET
   * 接口限频： 单个商户 50QPS，如果超过频率限制，会报错FREQUENCY_LIMITED，请降低频率请求。
   *
   * @param request the request
   * @return details query result
   * @throws WxPayException the wx pay exception
   */
  DetailsQueryResult queryMerchantDetails(MerchantDetailsQueryRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/merchant/4012716452">商户单号申请电子回单</a>。
   * 仅限六个月内、已提供收款人姓名且成功的用户确认模式转账。受理后须查询生成结果。
   *
   * @param request 商户转账单号，使用 outBatchNo 属性
   * @return 申请状态和创建时间，状态通过 getSignatureStatus 获取
   * @throws WxPayException 调用微信支付失败或单号无效
   */
  ElectronicBillResult applyElectronicBill(ElectronicBillApplyRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/merchant/4012716436">商户单号查询电子回单</a>。
   * 生成中建议间隔至少两分钟再查询。完成后下载链接有效期为十分钟，过期请重新查询。
   *
   * @param outBillNo 商户转账单号，传入未经编码的原文
   * @return 生成状态、时间及完成后的文件摘要和临时下载地址
   * @throws WxPayException 调用微信支付失败或单号无效
   */
  ElectronicBillResult queryElectronicBill(String outBillNo) throws WxPayException;

  /**
   * 转账明细电子回单受理API
   * <p>
   * 适用对象：直连商户
   * 文档详见: https://pay.weixin.qq.com/wiki/doc/apiv3/apis/chapter4_3_9.shtml
   * 请求URL：https://api.mch.weixin.qq.com/v3/transfer-detail/electronic-receipts
   * 请求方式：POST
   * 接口限频： 单个商户 20QPS，如果超过频率限制，会报错FREQUENCY_LIMITED，请降低频率请求。
   * 前置条件：只支持受理最近30天内的转账明细单
   *
   * @param request the request
   * @return detail electronic bill result
   * @throws WxPayException the wx pay exception
   */
  DetailElectronicBillResult applyDetailElectronicBill(DetailElectronicBillRequest request) throws WxPayException;


  /**
   * 查询转账明细电子回单受理结果API
   * <p>
   * 适用对象：直连商户
   * 文档详见: https://pay.weixin.qq.com/wiki/doc/apiv3/apis/chapter4_3_10.shtml
   * 请求URL：https://api.mch.weixin.qq.com/v3/transfer-detail/electronic-receipts
   * 请求方式：GET
   * 前置条件：只支持查询最近90天内的转账明细单
   *
   * @param request the request
   * @return detail electronic bill result
   * @throws WxPayException the wx pay exception
   */
  DetailElectronicBillResult queryDetailElectronicBill(DetailElectronicBillRequest request) throws WxPayException;

  /**
   * 商户查询用户授权信息接口.
   *
   * 文档详见: https://pay.weixin.qq.com/doc/v3/merchant/4014399293
   * 请求URL：https://api.mch.weixin.qq.com/v3/fund-app/mch-transfer/authorization/openid/{openid}
   *
   * @param openid          用户在直连商户应用下的用户标识
   * @param transferSceneId 转账场景ID
   * @return 用户授权信息
   * @throws WxPayException the wx pay exception
   */
  UserAuthorizationStatusResult getUserAuthorizationStatus(String openid, String transferSceneId) throws WxPayException;

  /**
   * 批量预约商家转账接口.
   *
   * 文档详见: https://pay.weixin.qq.com/doc/v3/merchant/4014399293
   * 请求URL：https://api.mch.weixin.qq.com/v3/fund-app/mch-transfer/reservation/transfer-batches
   *
   * @param request 批量预约商家转账请求参数
   * @return 批量预约商家转账结果
   * @throws WxPayException the wx pay exception
   */
  ReservationTransferBatchResult reservationTransferBatch(ReservationTransferBatchRequest request) throws WxPayException;

  /**
   * 商户预约批次单号查询批次单接口.
   *
   * 文档详见: https://pay.weixin.qq.com/doc/v3/merchant/4014399293
   * 请求URL：https://api.mch.weixin.qq.com/v3/fund-app/mch-transfer/reservation/transfer-batches/out-batch-no/{out_batch_no}
   *
   * @param outBatchNo      商户预约批次单号
   * @param needQueryDetail 是否需要查询明细
   * @param offset          分页偏移量
   * @param limit           分页大小
   * @param detailState     明细状态（PROCESSING/SUCCESS/FAIL）
   * @return 批量预约商家转账批次查询结果
   * @throws WxPayException the wx pay exception
   */
  ReservationTransferBatchGetResult getReservationTransferBatchByOutBatchNo(String outBatchNo, Boolean needQueryDetail,
                                                                             Integer offset, Integer limit, String detailState) throws WxPayException;

  /**
   * 微信预约批次单号查询批次单接口.
   *
   * 文档详见: https://pay.weixin.qq.com/doc/v3/merchant/4014399293
   * 请求URL：https://api.mch.weixin.qq.com/v3/fund-app/mch-transfer/reservation/transfer-batches/reservation-batch-no/{reservation_batch_no}
   *
   * @param reservationBatchNo 微信预约批次单号
   * @param needQueryDetail    是否需要查询明细
   * @param offset             分页偏移量
   * @param limit              分页大小
   * @param detailState        明细状态（PROCESSING/SUCCESS/FAIL）
   * @return 批量预约商家转账批次查询结果
   * @throws WxPayException the wx pay exception
   */
  ReservationTransferBatchGetResult getReservationTransferBatchByReservationBatchNo(String reservationBatchNo, Boolean needQueryDetail,
                                                                                     Integer offset, Integer limit, String detailState) throws WxPayException;

  /**
   * 解析预约商家转账通知回调结果.
   *
   * 文档详见: https://pay.weixin.qq.com/doc/v3/merchant/4014399293
   *
   * @param notifyData 通知数据
   * @param header     通知头部数据，不传则表示不校验头
   * @return 预约商家转账通知结果
   * @throws WxPayException the wx pay exception
   */
  ReservationTransferNotifyResult parseReservationTransferNotifyResult(String notifyData, SignatureHeader header) throws WxPayException;

  /**
   * 关闭预约商家转账批次接口.
   *
   * 文档详见: https://pay.weixin.qq.com/doc/v3/merchant/4014399293
   * 请求URL：https://api.mch.weixin.qq.com/v3/fund-app/mch-transfer/reservation/transfer-batches/out-batch-no/{out_batch_no}/close
   *
   * @param outBatchNo 商户预约批次单号
   * @throws WxPayException the wx pay exception
   */
  void closeReservationTransferBatch(String outBatchNo) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/merchant/4012716456">微信单号申请电子回单</a>。
   * 仅限六个月内、已提供收款人姓名且成功的用户确认模式转账。受理后须查询生成结果。
   *
   * @param transferBillNo 微信转账单号，最长64个字符
   * @return 申请状态和创建时间，状态通过 getSignatureStatus 获取
   * @throws WxPayException 调用微信支付失败或单号无效
   */
  default ElectronicBillResult applyElectronicBillByTransferBillNo(String transferBillNo) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持微信单号申请电子回单");
  }

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/merchant/4012716455">微信单号查询电子回单</a>。
   * 生成中建议间隔至少两分钟再查询。完成后下载链接有效期为十分钟，过期请重新查询。
   *
   * @param transferBillNo 微信转账单号，传入未经编码的原文
   * @return 生成状态、时间及完成后的文件摘要和临时下载地址
   * @throws WxPayException 调用微信支付失败或单号无效
   */
  default ElectronicBillResult queryElectronicBillByTransferBillNo(String transferBillNo) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持微信单号查询电子回单");
  }

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/merchant/4013866774">下载电子回单</a>。
   * 仅传入已验签的微信支付查单结果。按原地址签名下载，文件非空并通过摘要校验后才原子替换目标文件。
   * 支持 SHA256、SM3 和旧版 SHA1，SM3 需要可选依赖 bcprov-jdk18on。
   *
   * @param bill 状态为 FINISHED 的电子回单查询结果，链接有效期十分钟
   * @param target 本地文件，父目录需存在并支持原子移动
   * @throws WxPayException 结果不完整、下载失败或文件摘要不一致
   * @throws IOException 读写文件失败
   */
  default void downloadElectronicBill(ElectronicBillResult bill, File target) throws WxPayException, IOException {
    throw new UnsupportedOperationException("当前实现不支持下载电子回单");
  }
}
