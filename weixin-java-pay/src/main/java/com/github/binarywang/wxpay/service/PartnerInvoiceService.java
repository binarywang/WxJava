package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.invoice.InviteUrlResult;
import com.github.binarywang.wxpay.bean.invoice.InviteUrlRequest;
import com.github.binarywang.wxpay.bean.invoice.GeneralInvoiceRequest;
import com.github.binarywang.wxpay.bean.invoice.PassengerTransportInvoiceRequest;
import com.github.binarywang.wxpay.bean.invoice.InvoiceResult;
import com.github.binarywang.wxpay.bean.invoice.InvoiceFileResult;
import com.github.binarywang.wxpay.bean.invoice.ReverseInvoiceRequest;
import com.github.binarywang.wxpay.bean.invoice.SubMerchantInvoiceStatus;
import com.github.binarywang.wxpay.bean.invoice.CardTemplateRequest;
import com.github.binarywang.wxpay.bean.invoice.CardTemplateResult;
import com.github.binarywang.wxpay.bean.invoice.DevelopmentConfigRequest;
import com.github.binarywang.wxpay.bean.invoice.DevelopmentConfigResult;
import com.github.binarywang.wxpay.bean.invoice.TitleUrlRequest;
import com.github.binarywang.wxpay.bean.invoice.TitleUrlResult;
import com.github.binarywang.wxpay.bean.invoice.BuyerInformation;
import com.github.binarywang.wxpay.bean.invoice.IndustryInvoiceRequest;
import com.github.binarywang.wxpay.bean.invoice.InsertCardRequest;
import com.github.binarywang.wxpay.bean.invoice.InviteMerchantQuery;
import com.github.binarywang.wxpay.bean.invoice.InviteMerchantResult;
import com.github.binarywang.wxpay.bean.invoice.InvoiceFileUploadRequest;
import com.github.binarywang.wxpay.bean.invoice.InvoiceFileUploadResult;
import com.github.binarywang.wxpay.bean.invoice.InvoiceStatusNotifyResult;
import com.github.binarywang.wxpay.bean.invoice.InvoiceUserAppliedNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import java.io.IOException;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * 微信支付服务商电子发票 API。
 *
 * @author binarywang
 */
public interface PartnerInvoiceService {

  /**
   * 获取开通服务商电子发票能力邀请链接。
   *
   * @param subMchId 可选，指定要邀请开通能力的子商户号
   * @return 邀请链接
   * @throws WxPayException 微信支付异常
   * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4015941495">官方文档</a>
   */
  InviteUrlResult getInviteUrl(String subMchId) throws WxPayException;

  InviteUrlResult getInviteUrl(InviteUrlRequest request) throws WxPayException;

  /**
   * 开具通用行业电子发票。接口受理成功后，请通过查询电子发票接口获取处理结果。
   *
   * @param request 开票申请
   * @throws WxPayException 微信支付异常
   * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4015792574">官方文档</a>
   */
  void issueGeneralInvoice(GeneralInvoiceRequest request) throws WxPayException;

  /**
   * 开具旅客运输行业电子发票。
   *
   * <p>接口受理成功时返回 HTTP 202 Accepted，无应答包体。受理成功不代表开票完成，
   * 请通过开票结果回调或查询电子发票接口获取处理结果。</p>
   *
   * @param request 开票申请
   * @throws WxPayException 微信支付异常
   * @throws UnsupportedOperationException 当前实现不支持开具旅客运输行业电子发票
   * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4025863376">官方文档</a>
   */
  default void issuePassengerTransportInvoice(PassengerTransportInvoiceRequest request) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持开具旅客运输行业电子发票");
  }

  /**
   * 查询电子发票。
   *
   * @param fapiaoApplyId 开票申请单号
   * @param subMchId 子商户号
   * @param fapiaoId 可选，商户发票单号
   * @return 发票信息
   * @throws WxPayException 微信支付异常
   */
  InvoiceResult getInvoice(String fapiaoApplyId, String subMchId, String fapiaoId) throws WxPayException;

  /**
   * 冲红电子发票。
   *
   * @param request 冲红申请
   * @throws WxPayException 微信支付异常
   */
  void reverseInvoice(ReverseInvoiceRequest request) throws WxPayException;

  /**
   * 获取发票文件下载信息。
   *
   * @param fapiaoApplyId 开票申请单号
   * @param subMchId 子商户号
   * @param fapiaoId 可选，商户发票单号
   * @return 发票文件下载信息
   * @throws WxPayException 微信支付异常
   */
  InvoiceFileResult getInvoiceFileDownloadInfo(String fapiaoApplyId, String subMchId, String fapiaoId) throws WxPayException;

  /**
   * 检查子商户开票功能状态。
   *
   * @param subMchId 子商户号
   * @return 子商户电子发票能力状态
   * @throws WxPayException 微信支付异常
   */
  SubMerchantInvoiceStatus getSubMerchantInvoiceStatus(String subMchId) throws WxPayException;

  CardTemplateResult createCardTemplate(CardTemplateRequest request) throws WxPayException;

  DevelopmentConfigResult updateDevelopmentConfig(DevelopmentConfigRequest request) throws WxPayException;

  TitleUrlResult getUserTitleUrl(TitleUrlRequest request) throws WxPayException;

  BuyerInformation getUserTitle(String subMchId, String scene, String fapiaoApplyId) throws WxPayException;

  void issueRealEstateLeasingInvoice(IndustryInvoiceRequest request) throws WxPayException;

  void issueRefinedOilInvoice(IndustryInvoiceRequest request) throws WxPayException;

  void insertCards(InsertCardRequest request) throws WxPayException;

  InviteMerchantResult listInviteMerchants(InviteMerchantQuery query) throws WxPayException;

  InvoiceFileUploadResult uploadInvoiceFile(InvoiceFileUploadRequest request) throws WxPayException, IOException;

  /**
   * <pre>
   * 解析用户发票抬头填写完成通知（FAPIAO.USER_APPLIED）
   * 完成请求头签名校验并使用 APIv3 密钥解密回调业务数据。
   * 文档详见：<a href="https://pay.weixin.qq.com/doc/v3/partner/4015792559">用户发票抬头填写完成通知</a>
   * </pre>
   *
   * @param notifyData 回调通知报文体（JSON）
   * @param header     微信支付回调请求头（可选；传入时强制校验签名）
   * @return 解析并解密后的用户发票抬头填写完成通知结果
   * @throws WxPayException 签名校验或解密失败时抛出
   * @throws UnsupportedOperationException 当前实现未覆写该方法时抛出
   */
  default InvoiceUserAppliedNotifyResult parseUserAppliedNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持解析用户发票抬头填写完成通知");
  }

  /**
   * <pre>
   * 解析电子发票状态变更回调通知
   * 涵盖 FAPIAO.ISSUED、FAPIAO.CARD_INSERTED、FAPIAO.REVERSED 与 FAPIAO.CARD_DISCARDED 事件，
   * 完成请求头签名校验并使用 APIv3 密钥解密回调业务数据。
   * 文档详见：
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015792570">发票开具结果通知</a>、
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015792578">发票插入用户卡包成功通知</a>、
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015792571">发票冲红结果通知</a>、
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015792560">发票卡券作废通知</a>
   * </pre>
   *
   * @param notifyData 回调通知报文体（JSON）
   * @param header     微信支付回调请求头（可选；传入时强制校验签名）
   * @return 解析并解密后的电子发票状态变更通知结果
   * @throws WxPayException 签名校验或解密失败时抛出
   * @throws UnsupportedOperationException 当前实现未覆写该方法时抛出
   */
  default InvoiceStatusNotifyResult parseInvoiceStatusNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持解析电子发票状态变更通知");
  }
}
