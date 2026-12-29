package cn.binarywang.wx.miniapp.bean;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import me.chanjar.weixin.common.util.xml.WxXmlImplicit;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayAppleSubscriptionInfo;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayGoodsInfo;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayTeamInfo;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayWeChatPayInfo;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.util.crypt.WxMaCryptUtils;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import cn.binarywang.wx.miniapp.util.xml.XStreamTransformer;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.XmlUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@WxXmlAlias("xml")
@Data
public class WxMaMessage implements Serializable {
  private static final long serialVersionUID = -3586245291677274914L;

  /**
   * 使用dom4j解析的存放所有xml或json属性和值的map.
   */
  private Map<String, Object> allFieldsMap;

  @SerializedName("Encrypt")
  @WxXmlAlias("Encrypt")
  @WxXmlCData
  private String encrypt;

  @SerializedName("ToUserName")
  @WxXmlAlias("ToUserName")
  @WxXmlCData
  private String toUser;

  @SerializedName("FromUserName")
  @WxXmlAlias("FromUserName")
  @WxXmlCData
  private String fromUser;

  @SerializedName("CreateTime")
  @WxXmlAlias("CreateTime")
  private Integer createTime;

  @SerializedName("MsgType")
  @WxXmlAlias("MsgType")
  @WxXmlCData
  private String msgType;

  @SerializedName("MsgDataFormat")
  @WxXmlAlias("MsgDataFormat")
  @WxXmlCData
  private String msgDataFormat;

  @SerializedName("Content")
  @WxXmlAlias("Content")
  @WxXmlCData
  private String content;

  @SerializedName("MsgId")
  @WxXmlAlias(value = "MsgId", alternate = "MsgID")
  private Long msgId;

  @SerializedName("PicUrl")
  @WxXmlAlias("PicUrl")
  @WxXmlCData
  private String picUrl;

  @SerializedName("MediaId")
  @WxXmlAlias("MediaId")
  @WxXmlCData
  private String mediaId;

  @SerializedName("Event")
  @WxXmlAlias("Event")
  @WxXmlCData
  private String event;

  @SerializedName("Title")
  @WxXmlAlias("Title")
  @WxXmlCData
  private String title;

  @SerializedName("AppId")
  @WxXmlAlias("AppId")
  @WxXmlCData
  private String appId;

  @SerializedName("PagePath")
  @WxXmlAlias("PagePath")
  @WxXmlCData
  private String pagePath;

  @SerializedName("ThumbUrl")
  @WxXmlAlias("ThumbUrl")
  @WxXmlCData
  private String thumbUrl;

  @SerializedName("ThumbMediaId")
  @WxXmlAlias("ThumbMediaId")
  @WxXmlCData
  private String thumbMediaId;

  @SerializedName("SessionFrom")
  @WxXmlAlias("SessionFrom")
  @WxXmlCData
  private String sessionFrom;

  /**
   * 以下是异步校验图片/音频是否含有违法违规内容的异步检测结果推送报文中的参数
   */
  @SerializedName("isrisky")
  @WxXmlAlias("isrisky")
  @WxXmlCData
  private String isRisky;

  @SerializedName("extra_info_json")
  @WxXmlAlias("extra_info_json")
  @WxXmlCData
  private String extraInfoJson;

  @SerializedName("appid")
  @WxXmlAlias("appid")
  @WxXmlCData
  private String appid;

  @SerializedName("trace_id")
  @WxXmlAlias("trace_id")
  @WxXmlCData
  private String traceId;

  @SerializedName("status_code")
  @WxXmlAlias("status_code")
  @WxXmlCData
  private String statusCode;

  /**
   * 异步校验图片/音频内容安全 接口版本
   * @since 2.0
   */
  @SerializedName("version")
  @WxXmlAlias("version")
  private Integer version;
  /**
   * 异步校验图片/音频内容安全 综合结果
   * @since 2.0
   */
  @SerializedName("result")
  @WxXmlAlias("result")
  private WxMaMediaAsyncCheckResult.ResultBean result;
  /**
   * 异步校验图片/音频内容安全 详细检测结果
   * @since 2.0
   */
  @SerializedName("detail")
  @WxXmlAlias("detail")
  @WxXmlImplicit
  private List<WxMaMediaAsyncCheckResult.DetailBean> detail;

  @SerializedName("Scene")
  @WxXmlAlias("Scene")
  private Integer scene;

  @SerializedName("Query")
  @WxXmlAlias("Query")
  @WxXmlCData
  private String query;

  @SerializedName("AppID")
  @WxXmlAlias("AppID")
  @WxXmlCData
  private String appID;

  @SerializedName("RevokeInfo")
  @WxXmlAlias("RevokeInfo")
  @WxXmlCData
  private String revokeInfo;

  @SerializedName(value = "OpenID", alternate = {"OpenId"})
  @WxXmlAlias(value = "OpenID", alternate = "OpenId")
  @WxXmlCData
  private String openId;

  @SerializedName("PluginID")
  @WxXmlAlias("PluginID")
  @WxXmlCData
  private String pluginId;

  @SerializedName("OpenPID")
  @WxXmlAlias("OpenPID")
  @WxXmlCData
  private String openPid;

  @WxXmlAlias("SubscribeMsgPopupEvent")
  private WxMaSubscribeMsgEvent.SubscribeMsgPopupEvent subscribeMsgPopupEvent;

  @WxXmlAlias("SubscribeMsgChangeEvent")
  private WxMaSubscribeMsgEvent.SubscribeMsgChangeEvent subscribeMsgChangeEvent;

  @WxXmlAlias("SubscribeMsgSentEvent")
  private WxMaSubscribeMsgEvent.SubscribeMsgSentEvent subscribeMsgSentEvent;

  /**
   * 商户订单号.
   * xpay_goods_deliver_notify
   */
  @SerializedName("OutTradeNo")
  @WxXmlAlias("OutTradeNo")
  @WxXmlCData
  private String outTradeNo;

  /**
   * 微信支付信息.
   * xpay_goods_deliver_notify
   */
  @SerializedName("WeChatPayInfo")
  @WxXmlAlias("WeChatPayInfo")
  private WxMaXPayWeChatPayInfo weChatPayInfo;

  /**
   * 道具信息.
   * xpay_goods_deliver_notify
   */
  @SerializedName("GoodsInfo")
  @WxXmlAlias("GoodsInfo")
  private WxMaXPayGoodsInfo goodsInfo;

  // 小程序基本信息

  //region 小程序基本信息 infoType=notify_3rd_wxa_auth_and_icp

  /**
   * 返回值
   */
  @WxXmlAlias("ret")
  private String ret;

  /**
   * 一级类目id
   */
  @WxXmlAlias("first")
  private String first;

  /**
   * 二级类目id
   */
  @WxXmlAlias("second")
  private String second;

  /**
   * 驳回原因
   */
  @WxXmlAlias("reason")
  private String reason;

  /**
   * 小程序代码审核驳回原因
   */
  @WxXmlAlias("Reason")
  private String weAppReason;

  /**
   * 昵称
   */
  @WxXmlAlias("nickname")
  private String nickname;

  /**
   * 原始通知内容
   */
  private String context;

  /**
   * 微信支付订单号
   */
  @WxXmlAlias("transaction_id")
  private String transactionId;
  /**
   * 商户号
   */
  @WxXmlAlias("merchant_id")
  private String merchantId;
  /**
   * 子商户号
   */
  @WxXmlAlias("sub_merchant_id")
  private String subMerchantId;
  /**
   * 商户订单号
   */
  @WxXmlAlias("merchant_trade_no")
  private String merchantTradeNo;
  /**
   * 支付成功时间，秒级时间戳
   */
  @WxXmlAlias("pay_time")
  private Long payTime;
  /**
   * 消息文本内容
   */
  @WxXmlAlias("msg")
  private String msg;
  /**
   * 发货时间，秒级时间戳
   */
  @WxXmlAlias("shipped_time")
  private Long shippedTime;
  /**
   * 预计结算时间，秒级时间戳。发货时推送才有该字段
   */
  @WxXmlAlias("estimated_settlement_time")
  private Long estimatedSettlementTime;
  /**
   * 确认收货方式：1. 手动确认收货；2. 自动确认收货。结算时推送才有该字段
   */
  @WxXmlAlias("confirm_receive_method")
  private Integer confirmReceiveMethod;
  /**
   * 确认收货时间，秒级时间戳。结算时推送才有该字段
   */
  @WxXmlAlias("confirm_receive_time")
  private Long confirmReceiveTime;
  /**
   * 订单结算时间，秒级时间戳。结算时推送才有该字段
   */
  @WxXmlAlias("settlement_time")
  private Long settlementTime;

  // xpay_refund_notify 退款推送字段

  /**
   * 微信退款单号.
   * xpay_refund_notify
   */
  @SerializedName("WxRefundId")
  @WxXmlAlias("WxRefundId")
  @WxXmlCData
  private String wxRefundId;

  /**
   * 商户退款单号.
   * xpay_refund_notify
   */
  @SerializedName("MchRefundId")
  @WxXmlAlias("MchRefundId")
  @WxXmlCData
  private String mchRefundId;

  /**
   * 退款单对应支付单的微信单号.
   * xpay_refund_notify
   */
  @SerializedName("WxOrderId")
  @WxXmlAlias("WxOrderId")
  @WxXmlCData
  private String wxOrderId;

  /**
   * 退款单对应支付单的商户单号.
   * xpay_refund_notify
   */
  @SerializedName("MchOrderId")
  @WxXmlAlias("MchOrderId")
  @WxXmlCData
  private String mchOrderId;

  /**
   * 退款金额，单位分.
   * xpay_refund_notify
   */
  @SerializedName("RefundFee")
  @WxXmlAlias("RefundFee")
  private Integer refundFee;

  /**
   * 退款结果，0为成功，非0为失败.
   * xpay_refund_notify
   */
  @SerializedName("RetCode")
  @WxXmlAlias("RetCode")
  private Integer retCode;

  /**
   * 退款结果详情，失败时为退款失败的原因.
   * xpay_refund_notify
   */
  @SerializedName("RetMsg")
  @WxXmlAlias("RetMsg")
  @WxXmlCData
  private String retMsg;

  /**
   * 开始退款时间，秒级时间戳.
   * xpay_refund_notify
   */
  @SerializedName("RefundStartTimestamp")
  @WxXmlAlias("RefundStartTimestamp")
  private Long refundStartTimestamp;

  /**
   * 结束退款时间，秒级时间戳.
   * xpay_refund_notify
   */
  @SerializedName("RefundSuccTimestamp")
  @WxXmlAlias("RefundSuccTimestamp")
  private Long refundSuccTimestamp;

  /**
   * 退款单的微信支付单号.
   * xpay_refund_notify
   */
  @SerializedName("WxpayRefundTransactionId")
  @WxXmlAlias("WxpayRefundTransactionId")
  @WxXmlCData
  private String wxpayRefundTransactionId;

  /**
   * 重试次数，从0开始，重试间隔为2 4 8 16...最多15次.
   * xpay_refund_notify
   */
  @SerializedName("RetryTimes")
  @WxXmlAlias("RetryTimes")
  private Integer retryTimes;

  /**
   * 拼团信息.
   * xpay_goods_deliver_notify, xpay_refund_notify
   */
  @SerializedName("TeamInfo")
  @WxXmlAlias("TeamInfo")
  private WxMaXPayTeamInfo teamInfo;

  // xpay_complaint_notify 用户投诉推送字段

  /**
   * 微信支付交易单号.
   * xpay_complaint_notify
   */
  @SerializedName("TransactionId")
  @WxXmlAlias("TransactionId")
  @WxXmlCData
  private String complaintTransactionId;

  /**
   * 投诉单号.
   * xpay_complaint_notify
   */
  @SerializedName("ComplaintId")
  @WxXmlAlias("ComplaintId")
  @WxXmlCData
  private String complaintId;

  /**
   * 投诉详情.
   * xpay_complaint_notify
   */
  @SerializedName("ComplaintDetail")
  @WxXmlAlias("ComplaintDetail")
  @WxXmlCData
  private String complaintDetail;

  /**
   * 投诉时间，秒级时间戳.
   * xpay_complaint_notify
   */
  @SerializedName("ComplaintTime")
  @WxXmlAlias("ComplaintTime")
  private Long complaintTime;

  /**
   * 请求编号.
   * xpay_complaint_notify
   */
  @SerializedName("RequestId")
  @WxXmlAlias("RequestId")
  @WxXmlCData
  private String requestId;

  // xpay_subscribe_ios_refund_query_notify iOS退款查询通知字段

  /**
   * 问询时间，Unix时间戳.
   * xpay_subscribe_ios_refund_query_notify
   */
  @SerializedName("refund_time")
  @WxXmlAlias("refund_time")
  @WxXmlCData
  private String refundTime;

  /**
   * 该笔退款的订单时间（退款订单对应的交易时间），Unix时间戳.
   * xpay_subscribe_ios_refund_query_notify
   */
  @SerializedName("order_time")
  @WxXmlAlias("order_time")
  @WxXmlCData
  private String orderTime;

  /**
   * Apple 支付票据号.
   * xpay_subscribe_ios_refund_query_notify
   */
  @SerializedName("channel_bill")
  @WxXmlAlias("channel_bill")
  @WxXmlCData
  private String channelBill;

  /**
   * 应用的 Apple bundleid.
   * xpay_subscribe_ios_refund_query_notify
   */
  @SerializedName("bundleid")
  @WxXmlAlias("bundleid")
  @WxXmlCData
  private String bundleid;

  /**
   * 道具 id.
   * xpay_subscribe_ios_refund_query_notify
   */
  @SerializedName("product_id")
  @WxXmlAlias("product_id")
  @WxXmlCData
  private String xpayProductId;

  /**
   * 道具/代币数量.
   * xpay_subscribe_ios_refund_query_notify
   */
  @SerializedName("p_count")
  @WxXmlAlias("p_count")
  @WxXmlCData
  private String pCount;

  /**
   * 用户请求退款的原因.
   * xpay_subscribe_ios_refund_query_notify
   */
  @SerializedName("refund_request_reason")
  @WxXmlAlias("refund_request_reason")
  @WxXmlCData
  private String refundRequestReason;

  /**
   * 发货状态，0：未发货 1：已发货 2：发货中.
   * xpay_subscribe_ios_refund_query_notify
   */
  @SerializedName("provide_status")
  @WxXmlAlias("provide_status")
  @WxXmlCData
  private String provideStatus;

  /**
   * 退款对应支付订单号.
   * xpay_subscribe_ios_refund_query_notify
   */
  @SerializedName("pay_order_id")
  @WxXmlAlias("pay_order_id")
  @WxXmlCData
  private String payOrderId;

  // 虚拟支付会员订阅通知字段（安卓/鸿蒙与 iOS）

  /**
   * 虚拟支付环境配置，0：现网环境 1：沙箱环境.
   * xpay_goods_deliver_notify, xpay_subscribe_pay_fail_notify
   */
  @SerializedName("Env")
  @WxXmlAlias("Env")
  private Integer env;

  /**
   * 虚拟支付订阅事件动作类型（contract_notify / cancel_contract_notify / unsubscribe）.
   * xpay_subscribe_signing_result_notify, xpay_apple_subscribe_unsigning_result_notify
   */
  @SerializedName("Action")
  @WxXmlAlias("Action")
  @WxXmlCData
  private String action;

  /**
   * 发起签约时的用户 openid.
   * xpay_subscribe_signing_result_notify
   */
  @SerializedName("UserOpenid")
  @WxXmlAlias("UserOpenid")
  @WxXmlCData
  private String userOpenid;

  /**
   * 签约/解约时间，Unix 秒级时间戳.
   * xpay_subscribe_signing_result_notify
   */
  @SerializedName("OpenorcloseTime")
  @WxXmlAlias("OpenorcloseTime")
  private Long openorcloseTime;

  /**
   * 订阅道具 ID.
   * xpay_subscribe_signing_result_notify
   */
  @SerializedName("ProductId")
  @WxXmlAlias("ProductId")
  @WxXmlCData
  private String xpaySubscribeProductId;

  /**
   * 商户签约协议号.
   * xpay_subscribe_signing_result_notify
   */
  @SerializedName("OutContractCode")
  @WxXmlAlias("OutContractCode")
  @WxXmlCData
  private String outContractCode;

  /**
   * 签约小程序 appid.
   * xpay_subscribe_signing_result_notify, xpay_subscribe_pay_fail_notify
   */
  @SerializedName("ContractWxAppid")
  @WxXmlAlias("ContractWxAppid")
  @WxXmlCData
  private String contractWxAppid;

  /**
   * 签约时透传的 attach.
   * xpay_apple_subscribe_signing_result_notify, xpay_apple_subscribe_unsigning_result_notify
   */
  @SerializedName("Attach")
  @WxXmlAlias("Attach")
  @WxXmlCData
  private String attach;

  /**
   * 苹果订阅签约/发货/解约信息.
   * xpay_apple_subscribe_signing_result_notify, xpay_goods_deliver_notify, xpay_apple_subscribe_unsigning_result_notify
   */
  @SerializedName("AppleSubscriptionInfo")
  @WxXmlAlias("AppleSubscriptionInfo")
  private WxMaXPayAppleSubscriptionInfo appleSubscriptionInfo;

  /**
   * 不要直接使用这个字段，
   * 这个字段只是为了适配 SubscribeMsgPopupEvent SubscribeMsgChangeEvent SubscribeMsgSentEvent
   * 在json里面名称都是List并且有时候是对象有时候是数组的问题
   * 当List只有一个对象的时候，微信服务器推送过来的的List是对象而非数组，当有多个对象的时候推送过来的才是数组
   * 当只有一个对象的时候
   * "List": {
   *         "TemplateId": "hD-ixGOhYmUfjOnI8MCzQMPshzGVeux_2vzyvQu7O68",
   *         "SubscribeStatusString": "accept",
   *         "PopupScene": "0"
   *     }
   * 当有多条数据的时候
   * "List": [   {
   *         "TemplateId": "hD-ixGOhYmUfjOnI8MCzQMPshzGVeux_2vzyvQu7O68",
   *         "SubscribeStatusString": "accept",
   *         "PopupScene": "0"
   *     }, {
   *         "TemplateId": "hD-ixGOhYmUfjOnI8MCzQMPshzGVeux_2vzyvQu7O68",
   *         "SubscribeStatusString": "accept",
   *         "PopupScene": "0"
   *     }]
   */
  @SerializedName("List")
  private WxMaSubscribeMsgEvent.WxMaSubscribeMsgEventJson uselessMsg;

  public static WxMaMessage fromXml(String xml) {
    WxMaMessage message = XStreamTransformer.fromXml(WxMaMessage.class, xml);
    message.setAllFieldsMap(XmlUtils.xml2Map(xml));
    return message;
  }

  @Deprecated
  public static WxMaMessage fromXml(InputStream is) {
    return XStreamTransformer.fromXml(WxMaMessage.class, is);
  }

  /**
   * 从加密字符串转换.
   *
   * @param encryptedXml 密文
   * @param wxMaConfig   配置存储器对象
   * @param timestamp    时间戳
   * @param nonce        随机串
   * @param msgSignature 签名串
   */
  public static WxMaMessage fromEncryptedXml(String encryptedXml,
                                             WxMaConfig wxMaConfig, String timestamp, String nonce,
                                             String msgSignature) {
    String plainText = new WxMaCryptUtils(wxMaConfig).decryptXml(msgSignature, timestamp, nonce, encryptedXml);
    WxMaMessage wxMaMessage = fromXml(plainText);
    wxMaMessage.setContext(plainText);
    return wxMaMessage;
  }

  public static WxMaMessage fromEncryptedXml(InputStream is, WxMaConfig wxMaConfig, String timestamp,
                                             String nonce, String msgSignature) {
    try {
      return fromEncryptedXml(IOUtils.toString(is, StandardCharsets.UTF_8), wxMaConfig,
        timestamp, nonce, msgSignature);
    } catch (IOException e) {
      throw new WxRuntimeException(e);
    }
  }

  public static WxMaMessage fromJson(String json) {
    WxMaMessage message =  WxMaGsonBuilder.create().fromJson(json, WxMaMessage.class);
    // 在这里处理 event的json格式时候的 list 问题，让json和xml的程序接口可以保持一致， 详见 uselessMsg 字段的注释
    if (message.getUselessMsg() != null) {
      if (StringUtils.equals(message.getEvent(), "subscribe_msg_popup_event")) {
        message.setSubscribeMsgPopupEvent(message.getUselessMsg().getPopupEvents());
      } else if (StringUtils.equals(message.getEvent(), "subscribe_msg_change_event")) {
        message.setSubscribeMsgChangeEvent(message.getUselessMsg().getChangeEvents());
      } else if (StringUtils.equals(message.getEvent(), "subscribe_msg_sent_event")) {
        message.setSubscribeMsgSentEvent(message.getUselessMsg().getSentEvent());
      }
      message.setUselessMsg(null);
    }
    message.setAllFieldsMap(WxMaGsonBuilder.create().fromJson(json, Map.class));
    return message;
  }

  public static WxMaMessage fromEncryptedJson(String encryptedJson, WxMaConfig config) {
    try {
      WxMaMessage encryptedMessage = fromJson(encryptedJson);
      String plainText = new WxMaCryptUtils(config).decrypt(encryptedMessage.getEncrypt());
      return fromJson(plainText);
    } catch (Exception e) {
      throw new WxRuntimeException(e);
    }
  }

  /**
   * 从加密字符串转换.
   *
   * @param encryptedJson 密文
   * @param config        配置存储器对象
   * @param timestamp     时间戳
   * @param nonce         随机串
   * @param msgSignature  签名串
   */
  public static WxMaMessage fromEncryptedJson(String encryptedJson, WxMaConfig config,
                                              String timestamp, String nonce, String msgSignature) {
    WxMaMessage encryptedMessage = fromJson(encryptedJson);
    String plainText = new WxMaCryptUtils(config).decryptContent(msgSignature, timestamp, nonce,
      encryptedMessage.getEncrypt());
    return fromJson(plainText);
  }

  public static WxMaMessage fromEncryptedJson(InputStream inputStream, WxMaConfig config) {
    try {
      return fromEncryptedJson(IOUtils.toString(inputStream, StandardCharsets.UTF_8), config);
    } catch (IOException e) {
      throw new WxRuntimeException(e);
    }
  }

  public static WxMaMessage fromEncryptedJson(InputStream inputStream, WxMaConfig config,
                                              String timestamp, String nonce, String msgSignature) {
    try {
      return fromEncryptedJson(IOUtils.toString(inputStream, StandardCharsets.UTF_8), config,
        timestamp, nonce, msgSignature);
    } catch (IOException e) {
      throw new WxRuntimeException(e);
    }
  }

  @Override
  public String toString() {
    return this.toJson();
  }

  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }

  public String getAppid() {
    return appid;
  }

  public void setAppid(String appid) {
    this.appid = appid;
  }

  public String getAppID() {
    return appID;
  }

  public void setAppID(String appID) {
    this.appID = appID;
  }

  public String getAppId() {
    return appId;
  }

  public void setAppId(String appId) {
    this.appId = appId;
  }

}
