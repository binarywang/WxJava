package me.chanjar.weixin.mp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxDownloadBillRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderListRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderListResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMicropayRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMicropayResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMockNotificationRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMockQueryFeeRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxNotifyInconsistentOrderRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxQueryFeeRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxQueryFeeResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxRefundRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxRefundResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxUnifiedOrderRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxUnifiedOrderResult;

/**
 * 微信非税缴费接口.
 * <p>
 * 官方文档目录：<a href="https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxqueryfee.html">微信非税缴费</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxMpNontaxPayService {

  /**
   * 查询应收信息.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/nontax/queryfee?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxqueryfee.html
   * </pre>
   *
   * @param request 查询应收信息请求参数
   * @return 应收信息结果
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxMpNontaxQueryFeeResult queryFee(WxMpNontaxQueryFeeRequest request) throws WxErrorException;

  /**
   * 缴费支付下单.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/nontax/unifiedorder?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxunifiedorder.html
   * </pre>
   *
   * @param request 缴费支付下单请求参数
   * @return 下单返回结果
   * @throws IllegalArgumentException 必填参数缺失或二选一条件不满足时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxMpNontaxUnifiedOrderResult unifiedOrder(WxMpNontaxUnifiedOrderRequest request) throws WxErrorException;

  /**
   * 下载缴费对帐单（请每天早上 6 点后拉取）.
   * <p>
   * 成功时返回 CSV 文本表格（含用户与交易明细，请勿直接打印到日志）。
   * </p>
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/nontax/downloadbill?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxdownloadbill.html
   * </pre>
   *
   * @param request 下载缴费对帐单请求参数
   * @return CSV 格式对账单文本
   * @throws IllegalArgumentException 必填参数缺失或日期/账单类型格式无效时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  String downloadBill(WxMpNontaxDownloadBillRequest request) throws WxErrorException;

  /**
   * 通知不一致订单.
   * <p>
   * 对账发现微信对账单存在而业务方无记录的订单时，调用本接口触发微信后台重新推送支付通知。
   * </p>
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/nontax/notifyinconsistentorder?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxnotifyinconsistentorder.html
   * </pre>
   *
   * @param request 通知不一致订单请求参数
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  void notifyInconsistentOrder(WxMpNontaxNotifyInconsistentOrderRequest request) throws WxErrorException;

  /**
   * 模拟支付结果通知.
   * <p>
   * 用于联调前调试支付通知接口的加解密、验签等基本逻辑。
   * </p>
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/nontax/mocknotification?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxmocknotification.html
   * </pre>
   *
   * @param request 模拟支付结果通知请求参数
   * @throws IllegalArgumentException 必填参数缺失或版本号无效时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  void mockNotification(WxMpNontaxMockNotificationRequest request) throws WxErrorException;

  /**
   * 模拟查询应收信息.
   * <p>
   * 用于联调前调试查询应收信息接口的加解密、验签等基本逻辑。
   * </p>
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/nontax/mockqueryfee?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxmockqueryfee.html
   * </pre>
   *
   * @param request 模拟查询应收信息请求参数
   * @throws IllegalArgumentException 必填参数缺失或版本号无效时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  void mockQueryFee(WxMpNontaxMockQueryFeeRequest request) throws WxErrorException;

  /**
   * 提交刷卡支付.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/nontax/micropay?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxmicropay.html
   * </pre>
   *
   * @param request 刷卡支付请求参数
   * @return 刷卡支付返回结果（包含 order_id）
   * @throws IllegalArgumentException 必填参数缺失或金额为负时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxMpNontaxMicropayResult micropay(WxMpNontaxMicropayRequest request) throws WxErrorException;

  /**
   * 获取缴费订单列表.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/nontax/getorderlist?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxgetorderlist.html
   * </pre>
   *
   * @param request 获取缴费订单列表请求参数
   * @return 订单列表结果（包含 order_id_list 与 paid_order_id）
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxMpNontaxGetOrderListResult getOrderList(WxMpNontaxGetOrderListRequest request) throws WxErrorException;

  /**
   * 缴费订单退款.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/nontax/refund?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxrefund.html
   * </pre>
   *
   * @param request 缴费订单退款请求参数
   * @return 退款结果（包含 refund_order_id）
   * @throws IllegalArgumentException 必填参数缺失或部分退款参数不完整时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxMpNontaxRefundResult refund(WxMpNontaxRefundRequest request) throws WxErrorException;

  /**
   * 获取缴费订单详情.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/nontax/getorder?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxgetorder.html
   * </pre>
   *
   * @param request 获取缴费订单详情请求参数
   * @return 缴费订单详情
   * @throws IllegalArgumentException 必填参数缺失时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxMpNontaxGetOrderResult getOrder(WxMpNontaxGetOrderRequest request) throws WxErrorException;
}
