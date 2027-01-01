package me.chanjar.weixin.mp.bean.message;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlCData;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.google.gson.JsonObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.XmlUtils;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import me.chanjar.weixin.mp.constant.WxMpEventConstants;
import me.chanjar.weixin.mp.util.crypto.WxMpCryptUtil;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;
import me.chanjar.weixin.mp.util.xml.XStreamTransformer;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * <pre>
 * 微信推送过来的消息，xml格式.
 * 部分未注释的字段的解释请查阅相关微信开发文档：
 * <a href="http://mp.weixin.qq.com/wiki?t=resource/res_main&id=mp1421140453&token=&lang=zh_CN">接收普通消息</a>
 * <a href="http://mp.weixin.qq.com/wiki?t=resource/res_main&id=mp1421140454&token=&lang=zh_CN">接收事件推送</a>
 * </pre>
 *
 * @author chanjarster
 */
@Getter
@Setter
@EqualsAndHashCode
@Slf4j
@WxXmlAlias("xml")
@JacksonXmlRootElement(localName = "xml")
public class WxMpXmlMessage implements Serializable {
  private static final long serialVersionUID = -3586245291677274914L;

  /**
   * 使用dom4j解析的存放所有xml属性和值的map.
   */
  private Map<String, Object> allFieldsMap;

  ///////////////////////
  // 以下都是微信推送过来的消息的xml的element所对应的属性
  ///////////////////////

  @WxXmlAlias("ToUserName")
  @WxXmlCData
  @JacksonXmlProperty(localName = "ToUserName")
  @JacksonXmlCData
  private String toUser;

  @WxXmlAlias("FromUserName")
  @WxXmlCData
  @JacksonXmlProperty(localName = "FromUserName")
  @JacksonXmlCData
  private String fromUser;

  @WxXmlAlias("CreateTime")
  @JacksonXmlProperty(localName = "CreateTime")
  private Long createTime;

  @WxXmlAlias("MsgType")
  @WxXmlCData
  @JacksonXmlProperty(localName = "MsgType")
  @JacksonXmlCData
  private String msgType;

  @WxXmlAlias("Content")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Content")
  @JacksonXmlCData
  private String content;

  @WxXmlAlias("MenuId")
  @JacksonXmlProperty(localName = "MenuId")
  private Long menuId;

  @WxXmlAlias(value = "MsgId", alternate = "MsgID")
  @JacksonXmlProperty(localName = "MsgId")
  private Long msgId;

  @WxXmlAlias("PicUrl")
  @WxXmlCData
  @JacksonXmlProperty(localName = "PicUrl")
  @JacksonXmlCData
  private String picUrl;

  @WxXmlAlias("MediaId")
  @WxXmlCData
  @JacksonXmlProperty(localName = "MediaId")
  @JacksonXmlCData
  private String mediaId;

  @WxXmlAlias("Format")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Format")
  @JacksonXmlCData
  private String format;

  @WxXmlAlias("ThumbMediaId")
  @WxXmlCData
  @JacksonXmlProperty(localName = "ThumbMediaId")
  @JacksonXmlCData
  private String thumbMediaId;

  @WxXmlAlias("Location_X")
  @JacksonXmlProperty(localName = "Location_X")
  private Double locationX;

  @WxXmlAlias("Location_Y")
  @JacksonXmlProperty(localName = "Location_Y")
  private Double locationY;

  @WxXmlAlias("Scale")
  @JacksonXmlProperty(localName = "Scale")
  private Double scale;

  @WxXmlAlias("Label")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Label")
  @JacksonXmlCData
  private String label;

  @WxXmlAlias("Title")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Title")
  @JacksonXmlCData
  private String title;

  @WxXmlAlias("Description")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Description")
  @JacksonXmlCData
  private String description;

  @WxXmlAlias("Url")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Url")
  @JacksonXmlCData
  private String url;

  @WxXmlAlias("Event")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Event")
  @JacksonXmlCData
  private String event;

  @WxXmlAlias("EventKey")
  @WxXmlCData
  @JacksonXmlProperty(localName = "EventKey")
  @JacksonXmlCData
  private String eventKey;

  @WxXmlAlias("Ticket")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Ticket")
  @JacksonXmlCData
  private String ticket;

  @WxXmlAlias("Latitude")
  @JacksonXmlProperty(localName = "Latitude")
  private Double latitude;

  @WxXmlAlias("Longitude")
  @JacksonXmlProperty(localName = "Longitude")
  private Double longitude;

  @WxXmlAlias("Precision")
  @JacksonXmlProperty(localName = "Precision")
  private Double precision;

  @WxXmlAlias("Recognition")
  @JacksonXmlProperty(localName = "Recognition")
  @WxXmlCData
  private String recognition;

  @WxXmlAlias("UnionId")
  @WxXmlCData
  @JacksonXmlProperty(localName = "UnionId")
  @JacksonXmlCData
  private String unionId;

  @WxXmlAlias("ret")
  @JacksonXmlProperty(localName = "ret")
  private Integer ret;
  
  @WxXmlAlias("nickname")
  @JacksonXmlProperty(localName = "nickname")
  private String nickname;

  @WxXmlAlias("first")
  @JacksonXmlProperty(localName = "first")
  private String first;
  
  @WxXmlAlias("second")
  @JacksonXmlProperty(localName = "second")
  private String second;

  ///////////////////////////////////////
  // 群发消息返回的结果
  ///////////////////////////////////////
  /**
   * 群发的消息ID
   */
  @WxXmlAlias("MsgID")
  @JacksonXmlProperty(localName = "MsgID")
  private Long massMsgId;
  /**
   * 群发的结果.
   */
  @WxXmlAlias("Status")
  @WxXmlCData
  @JacksonXmlProperty(localName = "Status")
  @JacksonXmlCData
  private String status;
  /**
   * group_id下粉丝数；或者openid_list中的粉丝数.
   */
  @WxXmlAlias("TotalCount")
  @JacksonXmlProperty(localName = "TotalCount")
  private Integer totalCount;
  /**
   * 过滤（过滤是指特定地区、性别的过滤、用户设置拒收的过滤，用户接收已超4条的过滤）后，准备发送的粉丝数.
   * 原则上，filterCount = sentCount + errorCount
   */
  @WxXmlAlias("FilterCount")
  @JacksonXmlProperty(localName = "FilterCount")
  private Integer filterCount;
  /**
   * 发送成功的粉丝数.
   */
  @WxXmlAlias("SentCount")
  @JacksonXmlProperty(localName = "SentCount")
  private Integer sentCount;
  /**
   * 发送失败的粉丝数.
   */
  @WxXmlAlias("ErrorCount")
  @JacksonXmlProperty(localName = "ErrorCount")
  private Integer errorCount;

  ///////////////////////////////////////
  // 客服会话管理相关事件推送
  ///////////////////////////////////////
  /**
   * 创建或关闭客服会话时的客服帐号.
   */
  @WxXmlAlias("KfAccount")
  @JacksonXmlProperty(localName = "KfAccount")
  private String kfAccount;
  /**
   * 转接客服会话时的转入客服帐号.
   */
  @WxXmlAlias("ToKfAccount")
  @JacksonXmlProperty(localName = "ToKfAccount")
  private String toKfAccount;
  /**
   * 转接客服会话时的转出客服帐号.
   */
  @WxXmlAlias("FromKfAccount")
  @JacksonXmlProperty(localName = "FromKfAccount")
  private String fromKfAccount;

  ///////////////////////////////////////
  // 卡券相关事件推送
  ///////////////////////////////////////

  @WxXmlAlias("CardId")
  @WxXmlCData
  @JacksonXmlProperty(localName = "CardId")
  @JacksonXmlCData
  private String cardId;

  @WxXmlAlias("FriendUserName")
  @WxXmlCData
  @JacksonXmlProperty(localName = "FriendUserName")
  @JacksonXmlCData
  private String friendUserName;

  /**
   * 是否为转赠，1代表是，0代表否.
   */
  @WxXmlAlias("IsGiveByFriend")
  @JacksonXmlProperty(localName = "IsGiveByFriend")
  private Integer isGiveByFriend;

  @WxXmlAlias("UserCardCode")
  @WxXmlCData
  @JacksonXmlProperty(localName = "UserCardCode")
  @JacksonXmlCData
  private String userCardCode;

  @WxXmlAlias("OldUserCardCode")
  @WxXmlCData
  @JacksonXmlProperty(localName = "OldUserCardCode")
  @JacksonXmlCData
  private String oldUserCardCode;

  @WxXmlAlias("OuterId")
  @JacksonXmlProperty(localName = "OuterId")
  private Integer outerId;

  /**
   * 用户删除会员卡后可重新找回，当用户本次操作为找回时，该值为1，否则为0.
   */
  @WxXmlAlias("IsRestoreMemberCard")
  @JacksonXmlProperty(localName = "IsRestoreMemberCard")
  private String isRestoreMemberCard;

  /**
   * <pre>
   * 领取场景值，用于领取渠道数据统计。可在生成二维码接口及添加Addcard接口中自定义该字段的字符串值.
   * 核销卡券时：开发者发起核销时传入的自定义参数，用于进行核销渠道统计
   * 另外：
   * 官网文档中，微信卡券>>卡券事件推送>>2.7 进入会员卡事件推送 user_view_card
   * OuterStr：商户自定义二维码渠道参数，用于标识本次扫码打开会员卡来源来自于某个渠道值的二维码
   * </pre>
   */
  @WxXmlAlias("OuterStr")
  @JacksonXmlProperty(localName = "OuterStr")
  private String outerStr;

  /**
   * 是否转赠退回，0代表不是，1代表是.
   */
  @WxXmlAlias("IsReturnBack")
  @JacksonXmlProperty(localName = "IsReturnBack")
  private String isReturnBack;

  /**
   * 是否是群转赠，0代表不是，1代表是.
   */
  @WxXmlAlias("IsChatRoom")
  @JacksonXmlProperty(localName = "IsChatRoom")
  private String isChatRoom;

  /**
   * 核销来源.
   * 支持开发者统计API核销（FROM_API）、公众平台核销（FROM_MP）、卡券商户助手核销（FROM_MOBILE_HELPER）（核销员微信号）
   */
  @WxXmlAlias("ConsumeSource")
  @JacksonXmlProperty(localName = "ConsumeSource")
  private String consumeSource;

  /**
   * 门店名称.
   * 当前卡券核销的门店名称（只有通过自助核销和买单核销时才会出现该字段）
   */
  @WxXmlAlias("LocationName")
  @JacksonXmlProperty(localName = "LocationName")
  private String locationName;

  /**
   * 核销该卡券核销员的openid（只有通过卡券商户助手核销时才会出现）.
   */
  @WxXmlAlias("StaffOpenId")
  @JacksonXmlProperty(localName = "StaffOpenId")
  private String staffOpenId;

  /**
   * 自助核销时，用户输入的验证码.
   */
  @WxXmlAlias("VerifyCode")
  @JacksonXmlProperty(localName = "VerifyCode")
  private String verifyCode;

  /**
   * 自助核销时，用户输入的备注金额.
   */
  @WxXmlAlias("RemarkAmount")
  @JacksonXmlProperty(localName = "RemarkAmount")
  private String remarkAmount;

  /**
   * <pre>
   * 官网文档中，微信卡券>>卡券事件推送>>2.10 库存报警事件card_sku_remind
   * Detail：报警详细信息.
   * </pre>
   */
  @WxXmlAlias("Detail")
  @JacksonXmlProperty(localName = "Detail")
  private String detail;

  /**
   * <pre>
   * 官网文档中，微信卡券>>卡券事件推送>>2.9 会员卡内容更新事件 update_member_card
   * ModifyBonus：变动的积分值.
   * </pre>
   */
  @WxXmlAlias("ModifyBonus")
  @JacksonXmlProperty(localName = "ModifyBonus")
  private String modifyBonus;

  /**
   * <pre>
   * 官网文档中，微信卡券>>卡券事件推送>>2.9 会员卡内容更新事件 update_member_card
   * ModifyBalance：变动的余额值.
   * </pre>
   */
  @WxXmlAlias("ModifyBalance")
  @JacksonXmlProperty(localName = "ModifyBalance")
  private String modifyBalance;

  /**
   * <pre>
   * 官网文档中，微信卡券>>卡券事件推送>>2.6 买单事件推送 User_pay_from_pay_cell
   * TransId：微信支付交易订单号（只有使用买单功能核销的卡券才会出现）.
   * </pre>
   */
  @WxXmlAlias("TransId")
  @JacksonXmlProperty(localName = "TransId")
  private String transId;

  /**
   * <pre>
   * 官网文档中，微信卡券>>卡券事件推送>>2.6 买单事件推送 User_pay_from_pay_cell
   * LocationId：门店ID，当前卡券核销的门店ID（只有通过卡券商户助手和买单核销时才会出现）
   * </pre>
   */
  @WxXmlAlias("LocationId")
  @JacksonXmlProperty(localName = "LocationId")
  private String locationId;

  /**
   * <pre>
   * 官网文档中，微信卡券>>卡券事件推送>>2.6 买单事件推送 User_pay_from_pay_cell
   * Fee：实付金额，单位为分
   * </pre>
   */
  @WxXmlAlias("Fee")
  @JacksonXmlProperty(localName = "Fee")
  private String fee;

  /**
   * <pre>
   * 官网文档中，微信卡券>>卡券事件推送>>2.6 买单事件推送 User_pay_from_pay_cell
   * OriginalFee：应付金额，单位为分
   * </pre>
   */
  @WxXmlAlias("OriginalFee")
  @JacksonXmlProperty(localName = "OriginalFee")
  private String originalFee;

  @WxXmlAlias("ScanCodeInfo")
  @JacksonXmlProperty(localName = "ScanCodeInfo")
  private ScanCodeInfo scanCodeInfo = new ScanCodeInfo();

  @WxXmlAlias("SendPicsInfo")
  @JacksonXmlProperty(localName = "SendPicsInfo")
  private SendPicsInfo sendPicsInfo = new SendPicsInfo();

  @WxXmlAlias("SendLocationInfo")
  @JacksonXmlProperty(localName = "SendLocationInfo")
  private SendLocationInfo sendLocationInfo = new SendLocationInfo();

  @WxXmlAlias("ArticleUrlResult")
  @JacksonXmlProperty(localName = "ArticleUrlResult")
  private ArticleUrlResult articleUrlResult = new ArticleUrlResult();

  @WxXmlAlias("CopyrightCheckResult")
  @JacksonXmlProperty(localName = "CopyrightCheckResult")
  private CopyrightCheckResult copyrightCheckResult = new CopyrightCheckResult();

  /**
   * 审核不通过原因
   */
  @WxXmlAlias("RefuseReason")
  @JacksonXmlProperty(localName = "RefuseReason")
  private String refuseReason;

  /**
   * 是否为朋友推荐，0代表否，1代表是
   */
  @WxXmlAlias("IsRecommendByFriend")
  @JacksonXmlProperty(localName = "IsRecommendByFriend")
  private String isRecommendByFriend;

  /**
   * 购买券点时，实际支付成功的时间
   */
  @WxXmlAlias("PayFinishTime")
  @JacksonXmlProperty(localName = "PayFinishTime")
  private String payFinishTime;

  /**
   * 购买券点时，支付二维码的生成时间
   */
  @WxXmlAlias("CreateOrderTime")
  @JacksonXmlProperty(localName = "CreateOrderTime")
  private String createOrderTime;

  /**
   * 购买券点时，支付二维码的生成时间
   */
  @WxXmlAlias("Desc")
  @JacksonXmlProperty(localName = "Desc")
  private String desc;

  /**
   * 剩余免费券点数量
   */
  @WxXmlAlias("FreeCoinCount")
  @JacksonXmlProperty(localName = "FreeCoinCount")
  private String freeCoinCount;

  /**
   * 剩余付费券点数量
   */
  @WxXmlAlias("PayCoinCount")
  @JacksonXmlProperty(localName = "PayCoinCount")
  private String payCoinCount;

  /**
   * 本次变动的免费券点数量
   */
  @WxXmlAlias("RefundFreeCoinCount")
  @JacksonXmlProperty(localName = "RefundFreeCoinCount")
  private String refundFreeCoinCount;

  /**
   * 本次变动的付费券点数量
   */
  @WxXmlAlias("RefundPayCoinCount")
  @JacksonXmlProperty(localName = "RefundPayCoinCount")
  private String refundPayCoinCount;

  /**
   * <pre>
   *    所要拉取的订单类型 ORDER_TYPE_SYS_ADD 平台赠送券点 ORDER_TYPE_WXPAY 充值券点 ORDER_TYPE_REFUND 库存未使用回退券点
   *    ORDER_TYPE_REDUCE 券点兑换库存 ORDER_TYPE_SYS_REDUCE 平台扣减
   * </pre>
   */
  @WxXmlAlias("OrderType")
  @JacksonXmlProperty(localName = "OrderType")
  private String orderType;

  /**
   * 系统备注，说明此次变动的缘由，如开通账户奖励、门店奖励、核销奖励以及充值、扣减。
   */
  @WxXmlAlias("Memo")
  @JacksonXmlProperty(localName = "Memo")
  private String memo;

  /**
   * 所开发票的详情
   */
  @WxXmlAlias("ReceiptInfo")
  @JacksonXmlProperty(localName = "ReceiptInfo")
  private String receiptInfo;

  /**
   * 微信礼品卡货架的 ID（礼品卡事件推送 {@code giftcard_pay_done}/{@code giftcard_send_to_friend}/{@code giftcard_user_accept}）.
   * <p>官方文档：<a href="https://developers.weixin.qq.com/doc/subscription/guide/product/card/Coupons_Vouchers_and_Cards_Event_Push_Messages.html">卡券事件推送</a>
   */
  @WxXmlAlias("PageId")
  @WxXmlCData
  @JacksonXmlProperty(localName = "PageId")
  @JacksonXmlCData
  private String pageId;

  ///////////////////////////////////////
  // 门店审核事件推送
  ///////////////////////////////////////
  /**
   * 商户自己内部ID，即字段中的sid.
   */
  @WxXmlAlias("UniqId")
  @JacksonXmlProperty(localName = "UniqId")
  private String storeUniqId;

  /**
   * 微信的门店ID，微信内门店唯一标示ID.
   */
  @WxXmlAlias("PoiId")
  @JacksonXmlProperty(localName = "PoiId")
  private String poiId;

  /**
   * 审核结果，成功succ 或失败fail.
   * <p>
   * 在商品审核结果推送时，verify_ok表示审核通过，verify_not_pass表示审核未通过。
   */
  @WxXmlAlias("Result")
  @JacksonXmlProperty(localName = "Result")
  private String result;

  /**
   * 成功的通知信息，或审核失败的驳回理由.
   */
  @WxXmlAlias("msg")
  @JacksonXmlProperty(localName = "msg")
  private String msg;

  ///////////////////////////////////////
  // 微信认证事件推送
  ///////////////////////////////////////
  // event=wx_verify_pay_succ支付完成
  // event=wx_verify_dispatch分配审核提供商
  // event=wx_verify_refill拒绝需重新提交
  // event=wx_verify_fail拒绝(不可重新提交)
  /**
   * 资质认证成功/名称认证成功: 有效期 (整形)，指的是时间戳，将于该时间戳认证过期.
   * 年审通知: 有效期 (整形)，指的是时间戳，将于该时间戳认证过期，需尽快年审
   * 认证过期失效通知: 有效期 (整形)，指的是时间戳，表示已于该时间戳认证过期，需要重新发起微信认证
   */
  @WxXmlAlias("ExpiredTime")
  @JacksonXmlProperty(localName = "ExpiredTime")
  private Long expiredTime;
  /**
   * 失败发生时间 (整形)，时间戳.
   */
  @WxXmlAlias("FailTime")
  @JacksonXmlProperty(localName = "FailTime")
  private Long failTime;
  /**
   * 认证失败的原因.
   */
  @WxXmlAlias("FailReason")
  @JacksonXmlProperty(localName = "FailReason")
  private String failReason;

  /**
   * 重新填写时间戳（秒数）
   */
  @WxXmlAlias("RefillTime")
  @JacksonXmlProperty(localName = "RefillTime")
  private Long refillTime;

  /**
   * 重新填写原因
   */
  @WxXmlAlias("RefillReason")
  @JacksonXmlProperty(localName = "RefillReason")
  private String refillReason;

  ///////////////////////////////////////
  // 微信小店 6.1订单付款通知
  ///////////////////////////////////////
  /**
   * 订单ID.
   */
  @WxXmlAlias("OrderId")
  @WxXmlCData
  @JacksonXmlProperty(localName = "OrderId")
  @JacksonXmlCData
  private String orderId;

  /**
   * 订单状态.
   */
  @WxXmlAlias("OrderStatus")
  @JacksonXmlProperty(localName = "OrderStatus")
  private String orderStatus;

  /**
   * 商品ID.
   */
  @WxXmlAlias("ProductId")
  @WxXmlCData
  @JacksonXmlProperty(localName = "ProductId")
  @JacksonXmlCData
  private String productId;

  /**
   * 商品SKU信息.
   */
  @WxXmlAlias("SkuInfo")
  @WxXmlCData
  @JacksonXmlProperty(localName = "SkuInfo")
  @JacksonXmlCData
  private String skuInfo;

  ///////////////////////////////////////
  // 微信硬件平台相关事件推送
  ///////////////////////////////////////
  /**
   * 设备类型.
   * 目前为"公众账号原始ID"
   */
  @WxXmlAlias("DeviceType")
  @WxXmlCData
  @JacksonXmlProperty(localName = "DeviceType")
  @JacksonXmlCData
  private String deviceType;

  /**
   * 设备ID.
   * 第三方提供
   */
  @WxXmlAlias("DeviceID")
  @WxXmlCData
  @JacksonXmlProperty(localName = "DeviceID")
  @JacksonXmlCData
  private String deviceId;

  /**
   * 微信客户端生成的session id，用于request和response对应，
   * 因此响应中该字段第三方需要原封不变的带回
   */
  @WxXmlAlias("SessionID")
  @WxXmlCData
  @JacksonXmlProperty(localName = "SessionID")
  @JacksonXmlCData
  private String sessionId;

  /**
   * 微信用户账号的OpenID.
   */
  @WxXmlAlias("OpenID")
  @WxXmlCData
  @JacksonXmlProperty(localName = "OpenID")
  @JacksonXmlCData
  private String openId;

  @WxXmlAlias("HardWare")
  @JacksonXmlProperty(localName = "HardWare")
  private HardWare hardWare = new HardWare();

  /**
   * 请求类型.
   * 0：退订设备状态；
   * 1：心跳；（心跳的处理方式跟订阅一样）
   * 2：订阅设备状态
   */
  @WxXmlAlias("OpType")
  @JacksonXmlProperty(localName = "OpType")
  private Integer opType;

  /**
   * 设备状态.
   * 0：未连接；1：已连接
   */
  @WxXmlAlias("DeviceStatus")
  @JacksonXmlProperty(localName = "DeviceStatus")
  private Integer deviceStatus;

  ///////////////////////////////////////
  // 小程序 审核事件
  ///////////////////////////////////////
  /**
   * 审核成功时的时间（整形），时间戳
   */
  @WxXmlAlias("SuccTime")
  @JacksonXmlProperty(localName = "SuccTime")
  private Long successTime;

  /**
   * 审核失败的原因
   */
  @WxXmlAlias("Reason")
  @JacksonXmlProperty(localName = "Reason")
  private String reason;

  /**
   * 审核延后时的时间（整形），时间戳
   */
  @WxXmlAlias("DelayTime")
  @JacksonXmlProperty(localName = "DelayTime")
  private Long delayTime;

  /**
   * 审核不通过的截图示例。用 | 分隔的 media_id 的列表
   */
  @WxXmlAlias("ScreenShot")
  @JacksonXmlProperty(localName = "ScreenShot")
  private String screenShot;

  ///////////////////////////////////////
  // 扫一扫事件推送
  ///////////////////////////////////////
  /**
   * 商品编码标准
   */
  @WxXmlAlias("KeyStandard")
  @JacksonXmlProperty(localName = "KeyStandard")
  private String keyStandard;
  /**
   * 商品编码内容
   */
  @WxXmlAlias("KeyStr")
  @JacksonXmlProperty(localName = "KeyStr")
  private String keyStr;

  /**
   * 用户在微信内设置的国家
   */
  @WxXmlAlias("Country")
  @JacksonXmlProperty(localName = "Country")
  private String country;

  /**
   * 用户在微信内设置的省份
   */
  @WxXmlAlias("Province")
  @JacksonXmlProperty(localName = "Province")
  private String province;

  /**
   * 用户在微信内设置的城市
   */
  @WxXmlAlias("City")
  @JacksonXmlProperty(localName = "City")
  private String city;

  /**
   * 用户的性别，1为男性，2为女性，0代表未知
   */
  @WxXmlAlias("Sex")
  @JacksonXmlProperty(localName = "Sex")
  private String sex;

  /**
   * 打开商品主页的场景，1为扫码，2为其他打开场景（如会话、收藏或朋友圈）
   */
  @WxXmlAlias("Scene")
  @JacksonXmlProperty(localName = "Scene")
  private String scene;

  /**
   * 调用“获取商品二维码接口”时传入的extinfo，为标识参数
   */
  @WxXmlAlias("ExtInfo")
  @JacksonXmlProperty(localName = "ExtInfo")
  private String extInfo;

  /**
   * 用户的实时地理位置信息（目前只精确到省一级），可在国家统计局网站查到对应明细： http://www.stats.gov.cn/tjsj/tjbz/xzqhdm/201504/t20150415_712722.html
   */
  @WxXmlAlias("RegionCode")
  @JacksonXmlProperty(localName = "RegionCode")
  private String regionCode;

  /**
   * 审核未通过的原因.
   */
  @WxXmlAlias("ReasonMsg")
  @JacksonXmlProperty(localName = "ReasonMsg")
  private String reasonMsg;

  /**
   * 给用户发菜单消息类型的客服消息后，用户所点击的菜单ID.
   */
  @WxXmlAlias("bizmsgmenuid")
  @JacksonXmlProperty(localName = "bizmsgmenuid")
  private String bizMsgMenuId;

  /*------------------ 电子发票 ------------------*/
  /**
   * 授权成功的订单号，与失败订单号两者必显示其一
   */
  @WxXmlAlias("SuccOrderId")
  @JacksonXmlProperty(localName = "SuccOrderId")
  private String succOrderId;

  /**
   * 授权失败的订单号，与成功订单号两者必显示其一
   */
  @WxXmlAlias("FailOrderId")
  @JacksonXmlProperty(localName = "FailOrderId")
  private String failOrderId;

  /**
   * 获取授权页链接的AppId
   */
  @WxXmlAlias("AuthorizeAppId")
  @JacksonXmlProperty(localName = "AuthorizeAppId")
  private String authorizeAppId;

  /**
   * 授权来源，web：公众号开票，app：app开票，wxa：小程序开票，wap：h5开票
   */
  @WxXmlAlias("source")
  @JacksonXmlProperty(localName = "source")
  private String source;

  /**
   * 发票请求流水号，唯一识别发票请求的流水号
   */
  @WxXmlAlias("fpqqlsh")
  @JacksonXmlProperty(localName = "fpqqlsh")
  private String fpqqlsh;

  /**
   * 纳税人识别码
   */
  @WxXmlAlias("nsrsbh")
  @JacksonXmlProperty(localName = "nsrsbh")
  private String nsrsbh;


  /**
   * 授权用户资料变更
   */
  @WxXmlAlias("RevokeInfo")
  @JacksonXmlProperty(localName = "RevokeInfo")
  private String revokeInfo;

  /**
   * 加密消息
   */
  @WxXmlAlias("Encrypt")
  @JacksonXmlProperty(localName = "Encrypt")
  private String encrypt;

  @WxXmlAlias("SubscribeMsgPopupEvent")
  @JacksonXmlProperty(localName = "SubscribeMsgPopupEvent")
  private WxMpSubscribeMsgEvent.SubscribeMsgPopupEvent subscribeMsgPopupEvent;

  @WxXmlAlias("SubscribeMsgChangeEvent")
  @JacksonXmlProperty(localName = "SubscribeMsgChangeEvent")
  private WxMpSubscribeMsgEvent.SubscribeMsgChangeEvent subscribeMsgChangeEvent;

  @WxXmlAlias("SubscribeMsgSentEvent")
  @JacksonXmlProperty(localName = "SubscribeMsgSentEvent")
  private WxMpSubscribeMsgEvent.SubscribeMsgSentEvent subscribeMsgSentEvent;


  public static WxMpXmlMessage fromXml(String xml) {
    //修改微信变态的消息内容格式，方便解析
    xml = xml.replace("</PicList><PicList>", "");
    final WxMpXmlMessage xmlMessage = XStreamTransformer.fromXml(WxMpXmlMessage.class, xml);
    xmlMessage.setAllFieldsMap(XmlUtils.xml2Map(xml));
    return xmlMessage;
  }

  public static WxMpXmlMessage fromXml(InputStream is) {
    return XStreamTransformer.fromXml(WxMpXmlMessage.class, is);
  }

  /**
   * 从加密字符串转换.
   *
   * @param encryptedXml      密文
   * @param wxMpConfigStorage 配置存储器对象
   * @param timestamp         时间戳
   * @param nonce             随机串
   * @param msgSignature      签名串
   * @return 解密后的消息对象
   */
  public static WxMpXmlMessage fromEncryptedXml(String encryptedXml, WxMpConfigStorage wxMpConfigStorage,
                                                String timestamp, String nonce, String msgSignature) {
    WxMpCryptUtil cryptUtil = new WxMpCryptUtil(wxMpConfigStorage);
    String plainText = cryptUtil.decryptXml(msgSignature, timestamp, nonce, encryptedXml);
    log.debug("解密后的xml消息长度：{}", plainText == null ? 0 : plainText.length());
    return fromXml(plainText);
  }

  public static WxMpXmlMessage fromEncryptedXml(InputStream is, WxMpConfigStorage wxMpConfigStorage, String timestamp,
                                                String nonce, String msgSignature) {
    try {
      return fromEncryptedXml(IOUtils.toString(is, StandardCharsets.UTF_8), wxMpConfigStorage, timestamp, nonce, msgSignature);
    } catch (IOException e) {
      throw new WxRuntimeException(e);
    }
  }

  public WxMpXmlMessage decryptField(WxMpConfigStorage wxMpConfigStorage,
                                     String timestamp, String nonce, String msgSignature) {
    WxMpCryptUtil cryptUtil = new WxMpCryptUtil(wxMpConfigStorage);
    String plainText = cryptUtil.decryptContent(msgSignature, timestamp, nonce, this.encrypt);
    log.debug("解密后的xml消息长度：{}", plainText == null ? 0 : plainText.length());
    return fromXml(plainText);
  }

  /**
   * <pre>
   * 当接受用户消息时，可能会获得以下值：
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#TEXT}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#IMAGE}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#VOICE}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#VIDEO}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#LOCATION}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#LINK}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#EVENT}
   * </pre>
   *
   * @return 消息类型
   */
  public String getMsgType() {
    return this.msgType;
  }

  /**
   * <pre>
   * 当发送消息的时候使用：
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#TEXT}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#IMAGE}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#VOICE}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#VIDEO}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#NEWS}
   * {@link me.chanjar.weixin.common.api.WxConsts.XmlMsgType#MUSIC}
   * </pre>
   *
   * @param msgType 消息类型
   */
  public void setMsgType(String msgType) {
    this.msgType = msgType;
  }

  @Override
  public String toString() {
    boolean isSensitiveCardOrAuth =
      this.cardId != null || this.userCardCode != null || this.oldUserCardCode != null
        || this.friendUserName != null || this.staffOpenId != null || this.verifyCode != null
        || this.transId != null || this.pageId != null || this.receiptInfo != null
        || this.expiredTime != null || this.failTime != null || this.refillTime != null
        || WxMpEventConstants.Card.GIFTCARD_PAY_DONE.equalsIgnoreCase(this.event)
        || WxMpEventConstants.Card.GIFTCARD_SEND_TO_FRIEND.equalsIgnoreCase(this.event)
        || WxMpEventConstants.Card.GIFTCARD_USER_ACCEPT.equalsIgnoreCase(this.event)
        || WxMpEventConstants.Qualification.QUALIFICATION_VERIFY_SUCCESS.equalsIgnoreCase(this.event)
        || WxMpEventConstants.Qualification.QUALIFICATION_VERIFY_FAIL.equalsIgnoreCase(this.event)
        || WxMpEventConstants.Qualification.NAMING_VERIFY_SUCCESS.equalsIgnoreCase(this.event)
        || WxMpEventConstants.Qualification.NAMING_VERIFY_FAIL.equalsIgnoreCase(this.event)
        || WxMpEventConstants.Qualification.ANNUAL_RENEW.equalsIgnoreCase(this.event)
        || WxMpEventConstants.Qualification.VERIFY_EXPIRED.equalsIgnoreCase(this.event);
    if (!isSensitiveCardOrAuth) {
      return WxMpGsonBuilder.create().toJson(this);
    }
    JsonObject obj = WxMpGsonBuilder.create().toJsonTree(this).getAsJsonObject();
    removeSensitiveKeys(obj);
    if (obj.has("allFieldsMap") && obj.get("allFieldsMap").isJsonObject()) {
      removeSensitiveKeys(obj.getAsJsonObject("allFieldsMap"));
    }
    return obj.toString();
  }

  private static void removeSensitiveKeys(JsonObject target) {
    target.remove("fromUser");
    target.remove("FromUserName");
    target.remove("openId");
    target.remove("OpenID");
    target.remove("unionId");
    target.remove("UnionId");
    target.remove("friendUserName");
    target.remove("FriendUserName");
    target.remove("userCardCode");
    target.remove("UserCardCode");
    target.remove("oldUserCardCode");
    target.remove("OldUserCardCode");
    target.remove("staffOpenId");
    target.remove("StaffOpenId");
    target.remove("verifyCode");
    target.remove("VerifyCode");
    target.remove("transId");
    target.remove("TransId");
    target.remove("orderId");
    target.remove("OrderId");
    target.remove("receiptInfo");
    target.remove("ReceiptInfo");
    target.remove("encrypt");
    target.remove("Encrypt");
  }

}
