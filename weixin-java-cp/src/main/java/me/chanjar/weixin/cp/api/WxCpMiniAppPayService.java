package me.chanjar.weixin.cp.api;

import java.io.File;
import java.time.LocalDate;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayApplyMchRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayApplyMchResult;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayApplymentStatus;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayBill;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayNotification;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayOrder;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayOrderRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayPrepay;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefund;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefundDetail;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayRefundRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPaySign;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayUploadImageResult;

/** 企业微信小程序收款。自建应用须配置为对外收款可调用接口的应用。 */
public interface WxCpMiniAppPayService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98972">提交图片</a>（上传对外收款账户申请图片）。
   * 图片按应用隔离，大小须在5B至2MB之间，后缀仅支持JPG/JPEG、PNG、BMP。
   * 返回的图片ID有效期为30天，且所有相关申请单全部走完流程后会立即失效。
   *
   * @param file 待上传的图片文件，须存在且为常规文件
   * @return 包含open_wx_pay_media_id的上传结果
   * @throws IllegalArgumentException 文件为空、不存在、格式不支持或大小超出限制
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMiniAppPayUploadImageResult uploadImage(File file) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98972">提交图片</a>（上传对外收款账户申请图片）。
   * 图片按应用隔离，大小须在5B至2MB之间，文件名后缀仅支持JPG/JPEG、PNG、BMP。
   * 返回的图片ID有效期为30天，且所有相关申请单全部走完流程后会立即失效。
   *
   * @param fileName 图片文件名（含合法后缀，如license.png），不得包含路径分隔符
   * @param content 图片字节数组，长度须在5B至2MB之间
   * @return 包含open_wx_pay_media_id的上传结果
   * @throws IllegalArgumentException 文件名非法、格式不支持或内容大小超出限制
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMiniAppPayUploadImageResult uploadImage(String fileName, byte[] content) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98973">提交创建对外收款账户的申请单</a>。
   * 仅限配置到「对外收款-可调用接口的应用」中的自建应用，且申请单中使用的图片ID须由本应用预先上传。
   * 同一个提现人员最多申请200个商户号，同一个企业最多申请2000个商户号。
   *
   * @param request 申请单资料，含主体信息、法人及受益人证件、超级管理员、结算银行账户及经营场景等
   * @return 受理结果及可选错误描述，后续可通过 {@code getApplymentStatus} 查询申请进度
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMiniAppPayApplyMchResult applyMch(WxCpMiniAppPayApplyMchRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98974">查询申请单状态</a>。
   * 只能使用该应用本身提交的业务申请编号查询，可获取当前申请阶段、签约阶段、签约链接、二级商户号及汇款账户验证信息等。
   *
   * @param outRequestNo 业务申请编号，长度限制为1~32个字符
   * @return 申请单当前状态、审核详情、签约及账户验证信息
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMiniAppPayApplymentStatus getApplymentStatus(String outRequestNo) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97322">小程序下单</a>。
   * 仅限已绑定收款账户和小程序、配置可信IP且获授权的自建应用。
   *
   * @param order 下单参数，商户订单号须在商户内唯一，金额为人民币分
   * @return 两小时内有效的预支付会话标识，供获取支付签名时使用
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMiniAppPayPrepay createOrder(WxCpMiniAppPayOrderRequest order) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98130">获取支付签名</a>。
   * 企业微信使用RSA生成签名，客户端调起支付时须复用本次参数。
   *
   * @param appId 下单使用的小程序appid
   * @param prepayId 两小时内的预支付会话标识
   * @param nonce 随机字符串，1至32位字母或数字
   * @param timestamp 当前Unix时间戳，单位秒
   * @return 调起支付所需的签名
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMiniAppPaySign getSign(String appId, String prepayId, String nonce, long timestamp)
    throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97323">查询订单</a>。
   * 未收到通知或交易状态不确定时可主动查询。
   *
   * @param mchId 二级商户号
   * @param outTradeNo 商户订单号
   * @return 订单状态、支付信息和优惠明细
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMiniAppPayOrder getOrder(String mchId, String outTradeNo) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97324">关闭订单</a>。
   * 订单生成至少5分钟后才能关单。超时或状态不明时应先查询支付状态。
   *
   * @param mchId 二级商户号
   * @param outTradeNo 待关闭的商户订单号
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  void closeOrder(String mchId, String outTradeNo) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97333">申请退款</a>。
   * 同一笔退款重试须保持退款单号不变，分次退款须使用不同单号。
   * 原支付订单一年内可退，最多分50次，单笔订单每分钟最多申请一次。
   *
   * @param request 原订单、退款单号及以分为单位的金额，累计退款不得超过原订单金额
   * @return 受理信息，最终结果应调用getRefundDetail查询
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMiniAppPayRefund refund(WxCpMiniAppPayRefundRequest request) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97352">查询退款</a>。
   * 退款受理后到账有延迟，处理中可稍后重查。
   *
   * @param mchId 二级商户号
   * @param outRefundNo 申请退款时使用的商户退款单号
   * @return 退款状态、入账信息及优惠退款明细
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMiniAppPayRefundDetail getRefundDetail(String mchId, String outRefundNo) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98115">申请交易账单</a>。
   * 按日申请，下载地址30秒内有效，压缩文件须先解压再校验摘要。
   *
   * @param mchId 商户号，8至32字符
   * @param billDate 最近三个月内的账单日期
   * @param billType ALL、SUCCESS或REFUND，传null默认ALL
   * @param tarType 传GZIP获取压缩包，传null获取原始数据流
   * @return 下载地址、可选授权头和原始账单摘要
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMiniAppPayBill getBill(
    String mchId, LocalDate billDate, String billType, String tarType) throws WxErrorException;

  /**
   * 验签并解密<a href="https://developer.work.weixin.qq.com/document/path/97478">小程序收款回调</a>。
   * <a href="https://developer.work.weixin.qq.com/document/path/97335">普通支付通知</a>使用对外收款应用的
   * Token 和 EncodingAESKey，亦支持<a href="https://developer.work.weixin.qq.com/document/path/97338">退款通知</a>。
   * 仅接受时间偏差不超过5分钟的请求，业务方须按通知ID去重并核对订单和金额。
   *
   * @param body 原始XML或JSON请求体
   * @param signature 回调查询参数msg_signature
   * @param timestamp 回调查询参数timestamp，单位秒
   * @param nonce 回调查询参数nonce
   * @return 验证后的通知及业务信息
   * @throws me.chanjar.weixin.common.error.WxRuntimeException 验签、解密、格式或类型校验失败
   */
  WxCpMiniAppPayNotification parseNotification(String body, String signature, String timestamp, String nonce);
}
