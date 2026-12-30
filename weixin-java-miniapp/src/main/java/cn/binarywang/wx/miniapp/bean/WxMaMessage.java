package cn.binarywang.wx.miniapp.bean;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import me.chanjar.weixin.common.util.xml.WxXmlImplicit;
import me.chanjar.weixin.common.util.xml.WxXmlReader;
import cn.binarywang.wx.miniapp.bean.delivery.WxMaDeliveryAgent;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressAction;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressEventCargo;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressEventContact;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressEventGoodDetail;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressEventInsured;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressEventService;
import cn.binarywang.wx.miniapp.bean.live.WxMaLiveFollowNotify;
import cn.binarywang.wx.miniapp.bean.live.WxMaLivePushMessageNotify;
import cn.binarywang.wx.miniapp.bean.vod.WxMaVodAuditEvent;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayAppleSubscriptionInfo;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayGoodsInfo;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayTeamInfo;
import cn.binarywang.wx.miniapp.bean.xpay.WxMaXPayWeChatPayInfo;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import cn.binarywang.wx.miniapp.util.crypt.WxMaCryptUtils;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import cn.binarywang.wx.miniapp.util.xml.XStreamTransformer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.TypeAdapter;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.util.ArrayList;
import java.util.Collections;
import lombok.Data;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.XmlUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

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

  /**
   * 场景值（含物流助手 add_single_waybill / query_single_waybill_fee：1-C端散单，2-B端退货，3-B端发货）.
   *
   * @see cn.binarywang.wx.miniapp.constant.WxMaConstants.SingleWaybillScene
   */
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
   * 退款对应支付订单号 / 物流助手支付完成通知支付订单号.
   * xpay_subscribe_ios_refund_query_notify, notify_single_waybill_pay
   */
  @SerializedName(value = "pay_order_id", alternate = {"PayOrderId"})
  @WxXmlAlias(value = "pay_order_id", alternate = "PayOrderId")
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

  // wxa_punish_event 小程序违规处罚信息通知字段

  /**
   * 事件类型（wxa_punish_event / charge_mp_service_quota_notify / charge_mp_service_validity_notify）.
   *
   * @see cn.binarywang.wx.miniapp.constant.WxMaConstants.ChargeEventType
   */
  @SerializedName("event_type")
  @WxXmlAlias("event_type")
  private Integer eventType;

  /** 违规处罚 ID（wxa_punish_event）. */
  @SerializedName("punish_id")
  @WxXmlAlias("punish_id")
  @WxXmlCData
  private String punishId;

  /** 违规时间，Unix 时间戳（wxa_punish_event）. */
  @SerializedName("punish_time")
  @WxXmlAlias("punish_time")
  private Long punishTime;

  /** 违规原因（wxa_punish_event）. */
  @SerializedName("illegal_reason")
  @WxXmlAlias("illegal_reason")
  @WxXmlCData
  private String illegalReason;

  /** 违规内容列表（wxa_punish_event，兼容单字符串或字符串数组）. */
  @SerializedName("illegal_content")
  @WxXmlAlias("illegal_content")
  @WxXmlImplicit
  @JsonAdapter(FlexibleStringListAdapter.class)
  private List<String> illegalContent;

  /** 违反规则名称（wxa_punish_event）. */
  @SerializedName("rule_name")
  @WxXmlAlias("rule_name")
  @WxXmlCData
  private String ruleName;

  /** 违反规则链接（wxa_punish_event）. */
  @SerializedName("rule_url")
  @WxXmlAlias("rule_url")
  @WxXmlCData
  private String ruleUrl;

  /** 违规申诉及整改指引链接（wxa_punish_event）. */
  @SerializedName("adjust_guide_url")
  @WxXmlAlias("adjust_guide_url")
  @WxXmlCData
  private String adjustGuideUrl;

  /** 违规处罚详情原始 JSON 字符串（wxa_punish_event，避免与内容安全 detail 数组冲突）. */
  private transient String punishDetailJson;

  /** 违规处罚详情结构化对象（wxa_punish_event）. */
  private transient WxMaPunishDetail punishDetail;

  // 物流助手公司侧/商家侧及即时配送推送事件字段

  /** 订单 ID（cancel_waybill / add_waybill / add_express_path）. */
  @SerializedName(value = "OrderID", alternate = {"OrderId"})
  @WxXmlAlias(value = "OrderID", alternate = "OrderId")
  @WxXmlCData
  private String orderId;

  /** 商户 ID（cancel_waybill / check_biz / add_waybill / get_quota）. */
  @SerializedName("BizID")
  @WxXmlAlias("BizID")
  @WxXmlCData
  private String bizId;

  /** 商户密码（cancel_waybill / check_biz / add_waybill / get_quota）. */
  @SerializedName("BizPwd")
  @WxXmlAlias("BizPwd")
  @WxXmlCData
  private String bizPwd;

  /** 商户小程序 AppID（cancel_waybill / check_biz / add_waybill / get_quota）. */
  @SerializedName("ShopAppID")
  @WxXmlAlias("ShopAppID")
  @WxXmlCData
  private String shopAppId;

  /** 运单 ID（cancel_waybill / add_waybill / add_express_path / waybill_notify_query）. */
  @SerializedName(value = "WayBillID", alternate = {"WayBillId", "WaybillId"})
  @WxXmlAlias(value = "WayBillID", alternate = "WayBillId")
  @WxXmlCData
  private String wayBillId;

  /** 商户名称（check_biz）. */
  @SerializedName("ShopName")
  @WxXmlAlias("ShopName")
  @WxXmlCData
  private String shopName;

  /** 商户联系电话（check_biz）. */
  @SerializedName("ShopTelphone")
  @WxXmlAlias("ShopTelphone")
  @WxXmlCData
  private String shopTelphone;

  /** 商户联系人姓名（check_biz）. */
  @SerializedName("ShopContact")
  @WxXmlAlias("ShopContact")
  @WxXmlCData
  private String shopContact;

  /** 预开通的服务类型名称（check_biz）. */
  @SerializedName("ServiceName")
  @WxXmlAlias("ServiceName")
  @WxXmlCData
  private String expressServiceName;

  /** 商户发货省份（check_biz）. */
  @SerializedName("SenderProvince")
  @WxXmlAlias("SenderProvince")
  @WxXmlCData
  private String senderProvince;

  /** 商户发货城市（check_biz）. */
  @SerializedName("SenderCity")
  @WxXmlAlias("SenderCity")
  @WxXmlCData
  private String senderCity;

  /** 商户发货区域（check_biz）. */
  @SerializedName("SenderArea")
  @WxXmlAlias("SenderArea")
  @WxXmlCData
  private String senderArea;

  /** 商户发货地址（check_biz）. */
  @SerializedName("SenderAddress")
  @WxXmlAlias("SenderAddress")
  @WxXmlCData
  private String senderAddress;

  /** 订单 Token（add_waybill）. */
  @SerializedName("Token")
  @WxXmlAlias("Token")
  @WxXmlCData
  private String expressToken;

  /** 快递备注（add_waybill）. */
  @SerializedName("Remark")
  @WxXmlAlias("Remark")
  @WxXmlCData
  private String remark;

  /** 发件人信息（add_waybill）. */
  @SerializedName("Sender")
  @WxXmlAlias("Sender")
  private WxMaExpressEventContact sender;

  /** 收件人信息（add_waybill）. */
  @SerializedName("Receiver")
  @WxXmlAlias("Receiver")
  private WxMaExpressEventContact receiver;

  /** 包裹信息（add_waybill）. */
  @SerializedName("Cargo")
  @WxXmlAlias("Cargo")
  private WxMaExpressEventCargo cargo;

  /** 保价信息（add_waybill）. */
  @SerializedName("Insured")
  @WxXmlAlias("Insured")
  private WxMaExpressEventInsured insured;

  /** 服务类型（add_waybill）. */
  @SerializedName("Service")
  @WxXmlAlias("Service")
  private WxMaExpressEventService expressService;

  /** 寄件人手机号（waybill_notify_query）. */
  @SerializedName("SenderPhone")
  @WxXmlAlias("SenderPhone")
  @WxXmlCData
  private String senderPhone;

  /** 收件人手机号（waybill_notify_query）. */
  @SerializedName("ReceiverPhone")
  @WxXmlAlias("ReceiverPhone")
  @WxXmlCData
  private String receiverPhone;

  /** 快递公司 ID（add_express_path）. */
  @SerializedName("DeliveryID")
  @WxXmlAlias("DeliveryID")
  @WxXmlCData
  private String deliveryIdUpper;

  /** 轨迹版本号（add_express_path）. */
  @SerializedName("Version")
  @WxXmlAlias("Version")
  private Integer expressVersion;

  /** 轨迹节点数（add_express_path）. */
  @SerializedName("Count")
  @WxXmlAlias("Count")
  private Integer expressActionCount;

  /** 轨迹列表（add_express_path）. */
  @SerializedName("Actions")
  @WxXmlAlias("Actions")
  @WxXmlImplicit
  private List<WxMaExpressAction> actions;

  /**
   * 商户在微信端的 AppID（notify_single_waybill_pay / waybill_complaint）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/payment_completion_notification.html">支付完成通知</a></p>
   */
  @SerializedName("WXAppId")
  @WxXmlAlias("WXAppId")
  @WxXmlCData
  private String wxAppId;

  /**
   * 支付金额，单位分（notify_single_waybill_pay）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/payment_completion_notification.html">支付完成通知</a></p>
   */
  @SerializedName("Fee")
  @WxXmlAlias("Fee")
  private Long fee;

  /**
   * 原价，单位分（notify_single_waybill_pay）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/payment_completion_notification.html">支付完成通知</a></p>
   */
  @SerializedName("OriginalFee")
  @WxXmlAlias("OriginalFee")
  private Long originalFee;

  /**
   * 支付成功时间，10 位时间戳（notify_single_waybill_pay）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/payment_completion_notification.html">支付完成通知</a></p>
   */
  @SerializedName("PayFinishTime")
  @WxXmlAlias("PayFinishTime")
  private Long payFinishTime;

  /**
   * 投诉类型（waybill_complaint）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/user_complaints.html">用户投诉事件</a></p>
   *
   * @see cn.binarywang.wx.miniapp.constant.WxMaConstants.WaybillComplainType
   */
  @SerializedName("ComplainType")
  @WxXmlAlias("ComplainType")
  private Integer complainType;

  /**
   * 多张投诉材料图片链接，竖线分割（waybill_complaint，toString 脱敏排除）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/user_complaints.html">用户投诉事件</a></p>
   */
  @SerializedName("Pic")
  @WxXmlAlias("Pic")
  @WxXmlCData
  private String complaintPic;

  /**
   * 投诉联系人姓名（waybill_complaint，toString 脱敏排除）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/user_complaints.html">用户投诉事件</a></p>
   */
  @SerializedName("Name")
  @WxXmlAlias("Name")
  @WxXmlCData
  private String complaintName;

  /**
   * 投诉联系人电话（waybill_complaint，toString 脱敏排除）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/user_complaints.html">用户投诉事件</a></p>
   */
  @SerializedName("Phone")
  @WxXmlAlias("Phone")
  @WxXmlCData
  private String complaintPhone;

  /**
   * 物品详情（add_single_waybill / query_single_waybill_fee）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></p>
   */
  @SerializedName("GoodDetail")
  @WxXmlAlias("GoodDetail")
  private WxMaExpressEventGoodDetail goodDetail;

  /**
   * 期望上门取件起始时间，Unix 时间戳（add_single_waybill）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></p>
   */
  @SerializedName("ExpectStartTime")
  @WxXmlAlias("ExpectStartTime")
  private Long expectStartTime;

  /**
   * 期望上门取件结束时间，Unix 时间戳（add_single_waybill）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></p>
   */
  @SerializedName("ExpectEndTime")
  @WxXmlAlias("ExpectEndTime")
  private Long expectEndTime;

  /**
   * 结算方式：0-现结，1-到付，2-月结，3-支付分（add_single_waybill）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></p>
   */
  @SerializedName("Settingment")
  @WxXmlAlias("Settingment")
  private Integer settingment;

  /**
   * 中通大客户 CompanyID，结算方式为 2 且选中通时需填（add_single_waybill）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></p>
   */
  @SerializedName("CompanyID")
  @WxXmlAlias("CompanyID")
  @WxXmlCData
  private String companyId;

  /**
   * 月结账号，结算方式为 2 时需填（add_single_waybill，toString 脱敏排除）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></p>
   */
  @SerializedName("Account")
  @WxXmlAlias("Account")
  @WxXmlCData
  private String account;

  /**
   * 月结账号密码，结算方式为 2 时需填（add_single_waybill，toString 脱敏排除）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></p>
   */
  @SerializedName("AccountPwd")
  @WxXmlAlias("AccountPwd")
  @WxXmlCData
  private String accountPwd;

  /**
   * 上门时间段开始时间（add_single_waybill）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></p>
   */
  @SerializedName("PickUpStartTime")
  @WxXmlAlias("PickUpStartTime")
  private Long pickUpStartTime;

  /**
   * 上门时间段结束时间（add_single_waybill）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></p>
   */
  @SerializedName("PickUpEndTime")
  @WxXmlAlias("PickUpEndTime")
  private Long pickUpEndTime;

  /**
   * 取消原因 ID（cancel_single_waybill）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/cancel_order.html">取消订单</a></p>
   *
   * @see cn.binarywang.wx.miniapp.constant.WxMaConstants.SingleWaybillCancelId
   */
  @SerializedName("CancelID")
  @WxXmlAlias("CancelID")
  private Integer cancelId;

  /**
   * 取消原因说明（cancel_single_waybill / transport_cancel_order / transport_precancel_order）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/cancel_order.html">取消订单</a></p>
   */
  @SerializedName(value = "CancelReason", alternate = {"cancel_reason"})
  @WxXmlAlias(value = "CancelReason", alternate = "cancel_reason")
  @WxXmlCData
  private String cancelReason;

  /**
   * 省份（waybill_query_expect_time_range）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/check_reservation.html">查询所在城市的预约时间段</a></p>
   */
  @SerializedName("Province")
  @WxXmlAlias("Province")
  @WxXmlCData
  private String province;

  /**
   * 地区/市（waybill_query_expect_time_range）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/check_reservation.html">查询所在城市的预约时间段</a></p>
   */
  @SerializedName("City")
  @WxXmlAlias("City")
  @WxXmlCData
  private String city;

  /**
   * 区/县（waybill_query_expect_time_range）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/check_reservation.html">查询所在城市的预约时间段</a></p>
   */
  @SerializedName("Area")
  @WxXmlAlias("Area")
  @WxXmlCData
  private String area;

  /**
   * 街道（waybill_query_expect_time_range，toString 脱敏排除）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/check_reservation.html">查询所在城市的预约时间段</a></p>
   */
  @SerializedName("Street")
  @WxXmlAlias("Street")
  @WxXmlCData
  private String street;

  /**
   * 详细地址（waybill_query_expect_time_range，toString 脱敏排除）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/check_reservation.html">查询所在城市的预约时间段</a></p>
   */
  @SerializedName("Address")
  @WxXmlAlias("Address")
  @WxXmlCData
  private String address;

  /**
   * 地址 ID（waybill_query_expect_time_range）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/check_reservation.html">查询所在城市的预约时间段</a></p>
   */
  @SerializedName("Id")
  @WxXmlAlias("Id")
  @WxXmlCData
  private String addressId;

  /**
   * 小哥类型：0-取件员，1-派件员（waybill_evaluate_agent）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/rate_my_brother.html">给小哥评价</a></p>
   */
  @SerializedName("CourierType")
  @WxXmlAlias("CourierType")
  private Integer courierType;

  /**
   * 评分：1-5 分（waybill_evaluate_agent）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/rate_my_brother.html">给小哥评价</a></p>
   */
  @SerializedName("Score")
  @WxXmlAlias("Score")
  private Integer score;

  /** 错误码（update_business_bind_result）. */
  @SerializedName("errcode")
  @WxXmlAlias("errcode")
  private Integer errcode;

  /** 错误描述（update_business_bind_result）. */
  @SerializedName("errmsg")
  @WxXmlAlias("errmsg")
  @WxXmlCData
  private String errmsg;

  /** 快递公司 ID（update_business_bind_result）. */
  @SerializedName("delivery_id")
  @WxXmlAlias("delivery_id")
  @WxXmlCData
  private String deliveryId;

  /** 商户 ID（update_business_bind_result）. */
  @SerializedName("biz_id")
  @WxXmlAlias("biz_id")
  @WxXmlCData
  private String bizIdLower;

  /** 事件复合节点（wxainsurance_claim_result / secvod_upload_event）. */
  @SerializedName("upload_event")
  @WxXmlAlias("upload_event")
  private WxMaUploadEvent uploadEvent;

  /** 支付单号（wxainsurance_claim_result 扁平字段）. */
  @SerializedName("OrderNo")
  @WxXmlAlias("OrderNo")
  @WxXmlCData
  private String orderNo;

  /** 保单状态：5-理赔成功，6-理赔失败（wxainsurance_claim_result 扁平字段）. */
  @SerializedName("Status")
  @WxXmlAlias("Status")
  private Integer insuranceStatus;

  /** 理赔成功时间戳（wxainsurance_claim_result 扁平字段）. */
  @SerializedName("FinishTime")
  @WxXmlAlias("FinishTime")
  private Long finishTime;

  /** 理赔失败原因（wxainsurance_claim_result 扁平字段）. */
  @SerializedName("PayFailReason")
  @WxXmlAlias("PayFailReason")
  @WxXmlCData
  private String payFailReason;

  /** 配送公司分配的商家 id（update_waybill_status）. */
  @SerializedName("shopid")
  @WxXmlAlias("shopid")
  @WxXmlCData
  private String shopid;

  /** 商户订单 ID（update_waybill_status）. */
  @SerializedName("shop_order_id")
  @WxXmlAlias("shop_order_id")
  @WxXmlCData
  private String shopOrderId;

  /** 商家门店编号（update_waybill_status）. */
  @SerializedName("shop_no")
  @WxXmlAlias("shop_no")
  @WxXmlCData
  private String shopNo;

  /** 配送单 id（update_waybill_status）. */
  @SerializedName("waybill_id")
  @WxXmlAlias("waybill_id")
  @WxXmlCData
  private String deliveryWaybillId;

  /** 状态变更时间，Unix 时间戳（update_waybill_status）. */
  @SerializedName("action_time")
  @WxXmlAlias("action_time")
  private Long actionTime;

  /** 配送状态（update_waybill_status）. */
  @SerializedName("order_status")
  @WxXmlAlias("order_status")
  private Integer orderStatus;

  /** 附加信息（update_waybill_status）. */
  @SerializedName("action_msg")
  @WxXmlAlias("action_msg")
  @WxXmlCData
  private String actionMsg;

  /** 骑手信息（update_waybill_status）. */
  @SerializedName("agent")
  @WxXmlAlias("agent")
  private WxMaDeliveryAgent agent;

  /**
   * 用配送公司侧提供的 appSecret 加密的校验串（mock_update_order_status / transport_cancel_order / transport_confirm_return_to_biz / transport_precancel_order / transport_query_order_status，toString 脱敏排除）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Simulate_update_order_status_interface.html">模拟更新订单状态接口</a></p>
   */
  @SerializedName("delivery_sign")
  @WxXmlAlias("delivery_sign")
  @WxXmlCData
  private String deliverySign;

  /**
   * 即时配送取消原因 ID（transport_cancel_order / transport_precancel_order）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Cancel_order_operation.html">取消订单操作</a></p>
   *
   * @see cn.binarywang.wx.miniapp.constant.WxMaConstants.DeliveryCancelReasonId
   */
  @SerializedName("cancel_reason_id")
  @WxXmlAlias("cancel_reason_id")
  private Integer cancelReasonId;

  // 微短剧媒资审核与直播长期订阅推送事件字段

  /** 短剧媒资审核状态事件内容（secvod_audit_event）. */
  @SerializedName("audit_event")
  @WxXmlAlias("audit_event")
  private WxMaVodAuditEvent auditEvent;

  /** 直播长期订阅状态通知复合节点（wxalive_follow_notify）. */
  @SerializedName("FollowNotify")
  @WxXmlAlias("FollowNotify")
  private WxMaLiveFollowNotify followNotify;

  /** 直播长期订阅群发结果通知复合节点（wxalive_push_message_notify）. */
  @SerializedName("PushMessageApiNotify")
  @WxXmlAlias("PushMessageApiNotify")
  private WxMaLivePushMessageNotify pushMessageApiNotify;

  /** 房间号（wxalive_follow_notify / wxalive_push_message_notify 扁平字段）. */
  @SerializedName("room_id")
  @WxXmlAlias("room_id")
  private Long roomId;

  /** 订阅者 openid（wxalive_follow_notify 扁平字段）. */
  @SerializedName("user_openid")
  @WxXmlAlias("user_openid")
  @WxXmlCData
  private String userOpenidLower;

  /** 订阅时间戳（wxalive_follow_notify 扁平字段）. */
  @SerializedName("time")
  @WxXmlAlias("time")
  private Long followTime;

  /** 直播间状态（wxalive_follow_notify 扁平字段）. */
  @SerializedName("live_status")
  @WxXmlAlias("live_status")
  private Integer liveStatus;

  /** 订阅行为（wxalive_follow_notify 扁平字段）. */
  @SerializedName("action")
  @WxXmlAlias("action")
  @WxXmlCData
  private String followAction;

  /** 群发消息标识 ID（wxalive_push_message_notify 扁平字段）. */
  @SerializedName("message_id")
  @WxXmlAlias("message_id")
  @WxXmlCData
  private String liveMessageId;

  /** 群发总数（wxalive_push_message_notify 扁平字段）. */
  @SerializedName("total_count")
  @WxXmlAlias("total_count")
  private Long totalCount;

  /** 群发成功数量（wxalive_push_message_notify 扁平字段）. */
  @SerializedName("success_count")
  @WxXmlAlias("success_count")
  private Long successCount;

  /** openid 错误数量（wxalive_push_message_notify 扁平字段）. */
  @SerializedName("openid_error_count")
  @WxXmlAlias("openid_error_count")
  private Long openidErrorCount;

  /** 用户未关注出错数量（wxalive_push_message_notify 扁平字段）. */
  @SerializedName("relation_error_count")
  @WxXmlAlias("relation_error_count")
  private Long relationErrorCount;

  /** 用户接收超限出错数量（wxalive_push_message_notify 扁平字段）. */
  @SerializedName("user_recv_limit_count")
  @WxXmlAlias("user_recv_limit_count")
  private Long userRecvLimitCount;

  /** 其他错误数量（wxalive_push_message_notify 扁平字段）. */
  @SerializedName("internal_error_count")
  @WxXmlAlias("internal_error_count")
  private Long internalErrorCount;

  // 付费管理订单用量与有效期告警事件字段

  /**
   * 购买的商品 SPU_ID（charge_mp_service_quota_notify / charge_mp_service_validity_notify）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/charge/charge_mp_service_quota_notify.html">付费管理订单用量告警事件</a></p>
   */
  @SerializedName("spu_id")
  @WxXmlAlias("spu_id")
  private Long spuId;

  /**
   * 购买的商品 SPU_NAME（charge_mp_service_quota_notify / charge_mp_service_validity_notify）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/charge/charge_mp_service_quota_notify.html">付费管理订单用量告警事件</a></p>
   */
  @SerializedName("spu_name")
  @WxXmlAlias("spu_name")
  @WxXmlCData
  private String spuName;

  /**
   * 所购 SPU 当前总的用量（charge_mp_service_quota_notify）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/charge/charge_mp_service_quota_notify.html">付费管理订单用量告警事件</a></p>
   */
  @SerializedName("total_quota")
  @WxXmlAlias("total_quota")
  private Long totalQuota;

  /**
   * 所购 SPU 当前总已使用的用量（charge_mp_service_quota_notify）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/charge/charge_mp_service_quota_notify.html">付费管理订单用量告警事件</a></p>
   */
  @SerializedName("total_used_quota")
  @WxXmlAlias("total_used_quota")
  private Long totalUsedQuota;

  /**
   * 购买的 SPU 的有效期到期时间（charge_mp_service_validity_notify）.
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/charge/charge_mp_service_validity_notify.html">付费管理订单有效期告警事件</a></p>
   */
  @SerializedName("validity_end_time")
  @WxXmlAlias("validity_end_time")
  @WxXmlCData
  private String validityEndTime;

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
    Map<String, Object> fieldsMap = XmlUtils.xml2Map(xml);
    String xmlForMapper = xml;
    String punishDetailJson = null;
    Object detailRaw = fieldsMap == null ? null : fieldsMap.get("detail");
    if (detailRaw instanceof String) {
      String detailText = ((String) detailRaw).trim();
      if (detailText.startsWith("{")) {
        punishDetailJson = detailText;
        xmlForMapper = stripPlainTextJsonDetail(xml);
      }
    }
    WxMaMessage message = XStreamTransformer.fromXml(WxMaMessage.class, xmlForMapper);
    message.setAllFieldsMap(fieldsMap);
    if (punishDetailJson != null) {
      message.setPunishDetailJson(punishDetailJson);
      message.setPunishDetail(WxMaPunishDetail.fromJson(punishDetailJson));
    }
    if (message.getWayBillId() == null && fieldsMap != null && fieldsMap.get("WaybillId") != null) {
      message.setWayBillId(String.valueOf(fieldsMap.get("WaybillId")));
    }
    return message;
  }

  private static String stripPlainTextJsonDetail(String xml) {
    Document doc = WxXmlReader.read(xml);
    Element root = doc.getDocumentElement();
    if (root == null) {
      return xml;
    }
    boolean removed = false;
    Node child = root.getFirstChild();
    while (child != null) {
      Node next = child.getNextSibling();
      if (child.getNodeType() == Node.ELEMENT_NODE
          && "detail".equals(child.getNodeName())
          && !hasElementChild(child)
          && child.getTextContent() != null
          && child.getTextContent().trim().startsWith("{")) {
        root.removeChild(child);
        removed = true;
      }
      child = next;
    }
    if (!removed) {
      return xml;
    }
    try {
      TransformerFactory factory = TransformerFactory.newInstance();
      factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
      Transformer transformer = factory.newTransformer();
      transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
      StringWriter writer = new StringWriter();
      transformer.transform(new DOMSource(doc), new StreamResult(writer));
      return writer.toString();
    } catch (TransformerException e) {
      throw new WxRuntimeException(e);
    }
  }

  private static boolean hasElementChild(Node node) {
    for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling()) {
      if (child.getNodeType() == Node.ELEMENT_NODE) {
        return true;
      }
    }
    return false;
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
    JsonObject root = GsonParser.parse(json);
    String punishDetailJson = null;
    if (root.has("detail") && root.get("detail").isJsonPrimitive()) {
      JsonElement detailEl = root.remove("detail");
      if (detailEl.getAsJsonPrimitive().isString()) {
        punishDetailJson = detailEl.getAsString();
      }
    }
    WxMaMessage message = WxMaGsonBuilder.create().fromJson(root, WxMaMessage.class);
    if (punishDetailJson != null) {
      message.setPunishDetailJson(punishDetailJson);
      message.setPunishDetail(WxMaPunishDetail.fromJson(punishDetailJson));
    }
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
    boolean isWaybillPay = WxMaConstants.EventType.NOTIFY_SINGLE_WAYBILL_PAY.equalsIgnoreCase(this.event);
    boolean isWaybillComplaint = WxMaConstants.EventType.WAYBILL_COMPLAINT.equalsIgnoreCase(this.event);
    boolean isExpressProviderEvent = isWaybillPay || isWaybillComplaint
      || WxMaConstants.EventType.REMIND_WAYBILL.equalsIgnoreCase(this.event)
      || WxMaConstants.EventType.ADD_SINGLE_WAYBILL.equalsIgnoreCase(this.event)
      || WxMaConstants.EventType.CANCEL_SINGLE_WAYBILL.equalsIgnoreCase(this.event)
      || WxMaConstants.EventType.QUERY_SINGLE_WAYBILL_FEE.equalsIgnoreCase(this.event)
      || WxMaConstants.EventType.QUERY_SINGLE_WAYBILL.equalsIgnoreCase(this.event)
      || WxMaConstants.EventType.WAYBILL_QUERY_EXPECT_TIME_RANGE.equalsIgnoreCase(this.event)
      || WxMaConstants.EventType.WAYBILL_EVALUATE_AGENT.equalsIgnoreCase(this.event)
      || this.accountPwd != null || this.account != null;
    boolean isDeliveryProviderEvent =
      WxMaConstants.EventType.MOCK_UPDATE_ORDER_STATUS.equalsIgnoreCase(this.event)
        || WxMaConstants.EventType.TRANSPORT_CANCEL_ORDER.equalsIgnoreCase(this.event)
        || WxMaConstants.EventType.TRANSPORT_CONFIRM_RETURN_TO_BIZ.equalsIgnoreCase(this.event)
        || WxMaConstants.EventType.TRANSPORT_PRECANCEL_ORDER.equalsIgnoreCase(this.event)
        || WxMaConstants.EventType.TRANSPORT_QUERY_ORDER_STATUS.equalsIgnoreCase(this.event)
        || this.deliverySign != null;
    boolean isChargeNotify =
      WxMaConstants.EventType.CHARGE_MP_SERVICE_QUOTA_NOTIFY.equalsIgnoreCase(this.event)
        || WxMaConstants.EventType.CHARGE_MP_SERVICE_VALIDITY_NOTIFY.equalsIgnoreCase(this.event)
        || (this.spuId != null && (Integer.valueOf(WxMaConstants.ChargeEventType.QUOTA_NOTIFY).equals(this.eventType)
          || Integer.valueOf(WxMaConstants.ChargeEventType.VALIDITY_NOTIFY).equals(this.eventType)));
    boolean hasComplaintSensitiveFields =
      this.complaintName != null || this.complaintPhone != null || this.complaintPic != null;
    if (!hasComplaintSensitiveFields && !isExpressProviderEvent && !isDeliveryProviderEvent && !isChargeNotify) {
      return this.toJson();
    }
    JsonObject obj = WxMaGsonBuilder.create().toJsonTree(this).getAsJsonObject();
    obj.remove("context");
    if (isChargeNotify) {
      obj.remove("FromUserName");
      if (obj.has("allFieldsMap") && obj.get("allFieldsMap").isJsonObject()) {
        obj.getAsJsonObject("allFieldsMap").remove("FromUserName");
      }
    }
    if (hasComplaintSensitiveFields || isExpressProviderEvent) {
      removeExpressSensitiveKeys(obj, isWaybillComplaint);
      if (obj.has("allFieldsMap") && obj.get("allFieldsMap").isJsonObject()) {
        removeExpressSensitiveKeys(obj.getAsJsonObject("allFieldsMap"), isWaybillComplaint);
      }
    }
    if (isDeliveryProviderEvent) {
      removeDeliverySensitiveKeys(obj);
      if (obj.has("allFieldsMap") && obj.get("allFieldsMap").isJsonObject()) {
        removeDeliverySensitiveKeys(obj.getAsJsonObject("allFieldsMap"));
      }
    }
    return obj.toString();
  }

  private static void removeDeliverySensitiveKeys(JsonObject target) {
    target.remove("delivery_sign");
    target.remove("shop_order_id");
    target.remove("waybill_id");
    target.remove("FromUserName");
  }

  private static void removeExpressSensitiveKeys(JsonObject target, boolean includeContent) {
    target.remove("Name");
    target.remove("Phone");
    target.remove("Pic");
    target.remove("Token");
    target.remove("PayOrderId");
    target.remove("pay_order_id");
    target.remove("OrderID");
    target.remove("OrderId");
    target.remove("WayBillID");
    target.remove("WayBillId");
    target.remove("WaybillId");
    target.remove("FromUserName");
    target.remove("Account");
    target.remove("AccountPwd");
    target.remove("BizPwd");
    target.remove("CompanyID");
    target.remove("Sender");
    target.remove("Receiver");
    target.remove("Street");
    target.remove("Address");
    if (includeContent) {
      target.remove("Content");
    }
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

  /**
   * 兼容字符串与字符串数组的 Gson 适配器.
   */
  public static class FlexibleStringListAdapter extends TypeAdapter<List<String>> {
    @Override
    public void write(JsonWriter out, List<String> value) throws IOException {
      if (value == null) {
        out.nullValue();
        return;
      }
      out.beginArray();
      for (String item : value) {
        out.value(item);
      }
      out.endArray();
    }

    @Override
    public List<String> read(JsonReader in) throws IOException {
      JsonToken token = in.peek();
      if (token == JsonToken.NULL) {
        in.nextNull();
        return null;
      }
      if (token == JsonToken.STRING) {
        return Collections.singletonList(in.nextString());
      }
      if (token == JsonToken.BEGIN_ARRAY) {
        List<String> list = new ArrayList<>();
        in.beginArray();
        while (in.hasNext()) {
          if (in.peek() == JsonToken.NULL) {
            in.nextNull();
          } else {
            list.add(in.nextString());
          }
        }
        in.endArray();
        return list;
      }
      in.skipValue();
      return null;
    }
  }

}
