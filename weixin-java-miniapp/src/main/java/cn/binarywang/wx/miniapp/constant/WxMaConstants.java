package cn.binarywang.wx.miniapp.constant;

import lombok.experimental.UtilityClass;

/**
 * <pre>
 *  小程序常量.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@UtilityClass
public class WxMaConstants {

  /**
   * 默认的env_version值
   */
  public static final String DEFAULT_ENV_VERSION = "release";

  /**
   * 素材类型.
   */
  @UtilityClass
  public static class MediaType {
    /**
     * 图片.
     */
    public static final String IMAGE = "image";
  }

  /**
   * 消息格式.
   */
  @UtilityClass
  public static class MsgDataFormat {
    public static final String XML = "XML";
    public static final String JSON = "JSON";
  }

  /**
   * 客服消息的消息类型.
   */
  @UtilityClass
  public static class KefuMsgType {
    /**
     * 文本消息.
     */
    public static final String TEXT = "text";
    /**
     * 图片消息.
     */
    public static final String IMAGE = "image";
    /**
     * 图文链接.
     */
    public static final String LINK = "link";
    /**
     * 小程序卡片消息.
     */
    public static final String MA_PAGE = "miniprogrampage";
  }

  /**
   * 内容安全检测的媒体类型
   */
  @UtilityClass
  public static final class SecCheckMediaType {
    /**
     * 音频
     */
    public static final int VOICE = 1;

    /**
     * 图片
     */
    public static final int IMAGE = 2;
  }

  /**
   * 快递账号绑定类型
   */
  @UtilityClass
  public static final class BindAccountType {

    /**
     * 绑定
     */
    public static final String BIND = "bind";

    /**
     * 解绑
     */
    public static final String UNBIND = "unbind";
  }

  /**
   * 快递下单订单来源
   */
  @UtilityClass
  public static final class OrderAddSource {

    /**
     * 小程序
     */
    public static final int MINI_PROGRAM = 0;

    /**
     * APP或H5
     */
    public static final int APP_OR_H5 = 2;
  }

  /**
   * 快递下单保价
   */
  @UtilityClass
  public static final class OrderAddInsured {
    /**
     * 不保价
     */
    public static final int INSURED_PROGRAM = 0;

    /**
     * 保价
     */
    public static final int USE_INSURED = 1;

    /**
     * 默认保价金额
     */
    public static final int DEFAULT_INSURED_VALUE = 0;
  }

  /**
   * 小程序订阅消息跳转小程序类型
   * <p>
   * developer为开发版；trial为体验版；formal为正式版；默认为正式版
   */
  @UtilityClass
  public static final class MiniProgramState {
    /**
     * 开发版
     */
    public static final String DEVELOPER = "developer";

    /**
     * 体验版
     */
    public static final String TRIAL = "trial";

    /**
     * 正式版
     */
    public static final String FORMAL = "formal";
  }


  /**
   * 进入小程序查看的语言类型
   * 支持zh_CN(简体中文)、en_US(英文)、zh_HK(繁体中文)、zh_TW(繁体中文)，默认为zh_CN
   */
  @UtilityClass
  public static final class MiniProgramLang {
    /**
     * 简体中文
     */
    public static final String ZH_CN = "zh_CN";

    /**
     * 英文
     */
    public static final String EN_US = "en_US";

    /**
     * 繁体中文
     */
    public static final String ZH_HK = "zh_HK";

    /**
     * 繁体中文
     */
    public static final String ZH_TW = "zh_TW";
  }

  @UtilityClass
  public static final class AuditStatus {
    public static final int INVALID = 0;
    public static final int ONGOING = 1;
    public static final int REJECTED = 2;
    public static final int APPROVED = 3;
    public static final int RECOMMIT = 4;
  }


  @UtilityClass
  public static final class ExpeditedType {

    /**
     * 非加急
     */
    public static final int NORMAL = 0;

    /**
     * 加急
     */
    public static final int HIGH_PRIORITY = 1;
  }

  @UtilityClass
  public static final class UploadTaskType {
    public static final int PULL_UPLOAD = 1;
  }

  @UtilityClass
  public static final class UploadTaskStatus {
    public static final int WAITING = 1;
    public static final int WORKING = 2;
    public static final int DONE = 3;
    public static final int FAILED = 4;
  }

  @UtilityClass
  public static final class UploadResourceType {
    public static final int MEDIA = 1;
    public static final int COVER = 2;
  }
  @UtilityClass
  public static final class XPayEnv {
    public static final int PRODUCT = 0;
    public static final int SANDBOX = 1;
  }
  @UtilityClass
  public static final class XPayFirstCharge {
    public static final int NO = 0;
    public static final int YES = 1;
  }
  @UtilityClass
  public static final class XPayDeviceType {
    public static final int ANDROID = 1;
    public static final int IOS = 2;
  }
  @UtilityClass
  public static final class XPayBizType {
    public static final int SHORT_DRAMA = 1;
  }
  @UtilityClass
  public static final class XPayOrderType {
    public static final int PAY_ORDER = 0;//0-支付单
    public static final int REFUND_ORDER = 1;//1-退款单
  }
  @UtilityClass
  public static final class XPayOrderStatus {
    public static final int INIT = 0;//0-订单初始化（未创建成功，不可用于支付）
    public static final int CREATED = 1;// 1-订单创建成功
    public static final int PAID = 2;//2-订单已经支付，待发货
    public static final int PROVIDING = 3;// 3-订单发货中
    public static final int PROVIDED = 4;// 4-订单已发货
    public static final int REFUNDED = 5;// 5-订单已经退款
    public static final int CLOSED = 6;// 6-订单已经关闭（不可再使用）
    public static final int REFUND_FAILED = 7;// 7-订单退款失败
    /** 13-会员订阅自动扣款失败. */
    public static final int PAY_FAILED = 13;
  }
  @UtilityClass
  public static final class XPayNotifyEvent {
    public static final String COIN_PAY = "xpay_coin_pay_notify";
    public static final String GOODS_DELIVER = "xpay_goods_deliver_notify";
    public static final String REFUND = "xpay_refund_notify";
    public static final String COMPLAINT = "xpay_complaint_notify";
    /**
     * 虚拟支付安卓/鸿蒙会员订阅签约、解约结果通知.
     * 文档：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/vips.html
     */
    public static final String SUBSCRIBE_SIGNING_RESULT = "xpay_subscribe_signing_result_notify";
    /**
     * 虚拟支付安卓/鸿蒙会员订阅扣款失败结果通知.
     * 文档：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/vips.html
     */
    public static final String SUBSCRIBE_PAY_FAIL = "xpay_subscribe_pay_fail_notify";
    /**
     * 虚拟支付 iOS 会员订阅签约成功通知.
     * 文档：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/vip.html
     */
    public static final String APPLE_SUBSCRIBE_SIGNING_RESULT = "xpay_apple_subscribe_signing_result_notify";
    /**
     * 虚拟支付 iOS 会员订阅解约通知.
     * 文档：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/vip.html
     */
    public static final String APPLE_SUBSCRIBE_UNSIGNING_RESULT = "xpay_apple_subscribe_unsigning_result_notify";
    /**
     * 虚拟支付 iOS 退款查询通知.
     * 文档：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/virtual-payment/ios.html
     */
    public static final String IOS_REFUND_QUERY = "xpay_subscribe_ios_refund_query_notify";

  }
  @UtilityClass
  public static final class XPayPaymentMode {
    public static String COIN = "short_series_coin";
    public static String GOODS = "short_series_goods";

  }

  /**
   * 虚拟支付会员订阅查询模式.
   */
  @UtilityClass
  public static final class XPaySubscribeMode {
    public static final String ANDROID = "android";
    public static final String APPLE = "apple";
  }

  @UtilityClass
  public static final class XPayPlatform {
    public static String ANDROID = "android";
  }

  @UtilityClass
  public static final class XPayCurrencyType {
    public static String CNY = "CNY";

  }

  @UtilityClass
  public static final class XPayWxApiSigUri {
    public static String WXAPI = "requestVirtualPayment";
    public static final String REQUEST_SUBSCRIBE_SIGN = "requestSubscribeSign";
    public static final String REQUEST_APPLE_SUBSCRIBE_SIGN = "requestAppleSubscribeSign";

  }

  @UtilityClass
  public static final class XPayRefundReqFrom {
    public static final String FROM_CS = "1";//人工客服退款
    public static final String FROM_USER = "2";//用户自己发起
    public static final String FROM_MISC = "3";//1-其它
  }

  @UtilityClass
  public static final class XPayPublishStatus {
    public static final int PUBLISH_UPLOADING = 0;//0-上传中
    public static final int PUBLISH_EXISTED = 1;//1-id已经存在
    public static final int PUBLISH_SUCCESSFUL = 2;//  2-发布成功
    public static final int PUBLISH_FAILED = 3;//3-发布失败
  }

  /**
   * 小程序消息推送事件类型常量.
   */
  @UtilityClass
  public static final class EventType {
    /** 授权用户资料变更. */
    public static final String USER_INFO_MODIFIED = "user_info_modified";
    /** 授权用户资料撤回. */
    public static final String USER_AUTHORIZATION_REVOKE = "user_authorization_revoke";
    /** 授权用户完成注销. */
    public static final String USER_AUTHORIZATION_CANCELLATION = "user_authorization_cancellation";
    /** 小程序违规处罚信息通知. */
    public static final String WXA_PUNISH_EVENT = "wxa_punish_event";
    /** 评价管理差评通知事件. */
    public static final String WXA_COMMENT_BAD_SCORE = "wxa_comment_bad_score";
    /** 物流助手-物流公司侧：取消订单事件. */
    public static final String CANCEL_WAYBILL = "cancel_waybill";
    /** 物流助手-物流公司侧：审核商户事件. */
    public static final String CHECK_BIZ = "check_biz";
    /** 物流助手-物流公司侧：请求下单事件. */
    public static final String ADD_WAYBILL = "add_waybill";
    /** 物流助手-物流公司侧：查询商户余额事件. */
    public static final String GET_QUOTA = "get_quota";
    /** 物流助手-物流公司侧：查询订单状态事件. */
    public static final String WAYBILL_NOTIFY_QUERY = "waybill_notify_query";
    /** 物流助手-运单轨迹更新事件. */
    public static final String ADD_EXPRESS_PATH = "add_express_path";
    /**
     * 物流助手-快递服务商：用户催单事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/User_reminder.html">用户催单</a>
     */
    public static final String REMIND_WAYBILL = "remind_waybill";
    /**
     * 物流助手-快递服务商：运力下单事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a>
     */
    public static final String ADD_SINGLE_WAYBILL = "add_single_waybill";
    /**
     * 物流助手-快递服务商：取消订单事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/cancel_order.html">取消订单</a>
     */
    public static final String CANCEL_SINGLE_WAYBILL = "cancel_single_waybill";
    /**
     * 物流助手-快递服务商：通过收发件地址查询标准运费事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/check_standard_shipping.html">通过收发件地址查询标准运费</a>
     */
    public static final String QUERY_SINGLE_WAYBILL_FEE = "query_single_waybill_fee";
    /**
     * 物流助手-快递服务商：查询运单事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/query_waybill.html">查询运单</a>
     */
    public static final String QUERY_SINGLE_WAYBILL = "query_single_waybill";
    /**
     * 物流助手-快递服务商：查询所在城市的预约时间段事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/check_reservation.html">查询所在城市的预约时间段</a>
     */
    public static final String WAYBILL_QUERY_EXPECT_TIME_RANGE = "waybill_query_expect_time_range";
    /**
     * 物流助手-快递服务商：给小哥评价事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/rate_my_brother.html">给小哥评价</a>
     */
    public static final String WAYBILL_EVALUATE_AGENT = "waybill_evaluate_agent";
    /**
     * 物流助手-快递服务商：支付完成通知事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/payment_completion_notification.html">支付完成通知</a>
     */
    public static final String NOTIFY_SINGLE_WAYBILL_PAY = "notify_single_waybill_pay";
    /**
     * 物流助手-快递服务商：支付完成通知同步返回报文事件类型.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/payment_completion_notification.html">支付完成通知</a>
     */
    public static final String QUERY_SINGLE_WAYBILL_PAY = "query_single_waybill_pay";
    /**
     * 物流助手-快递服务商：用户投诉事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/user_complaints.html">用户投诉事件</a>
     */
    public static final String WAYBILL_COMPLAINT = "waybill_complaint";
    /** 物流助手-商家侧：绑定商户审核结果更新事件. */
    public static final String UPDATE_BUSINESS_BIND_RESULT = "update_business_bind_result";
    /** 物流助手-商家侧：无忧退理赔结果推送事件. */
    public static final String WXAINSURANCE_CLAIM_RESULT = "wxainsurance_claim_result";
    /** 即时配送：配送单配送状态更新通知事件. */
    public static final String UPDATE_WAYBILL_STATUS = "update_waybill_status";
    /**
     * 即时配送-运力方：模拟更新订单状态接口事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Simulate_update_order_status_interface.html">模拟更新订单状态接口</a>
     */
    public static final String MOCK_UPDATE_ORDER_STATUS = "mock_update_order_status";
    /**
     * 即时配送-运力方：取消订单操作事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Cancel_order_operation.html">取消订单操作</a>
     */
    public static final String TRANSPORT_CANCEL_ORDER = "transport_cancel_order";
    /**
     * 即时配送-运力方：异常妥投商户收货确认事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Exceptionally_delivered_merchant_receipt_confirmation.html">异常妥投商户收货确认</a>
     */
    public static final String TRANSPORT_CONFIRM_RETURN_TO_BIZ = "transport_confirm_return_to_biz";
    /**
     * 即时配送-运力方：预取消订单操作事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Precancellation_of_orders.html">预取消订单操作</a>
     */
    public static final String TRANSPORT_PRECANCEL_ORDER = "transport_precancel_order";
    /**
     * 即时配送-运力方：查询订单状态事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Check_order_status.html">查询订单状态</a>
     */
    public static final String TRANSPORT_QUERY_ORDER_STATUS = "transport_query_order_status";
    /** 娱乐微短剧：媒资上传完成事件. */
    public static final String SECVOD_UPLOAD_EVENT = "secvod_upload_event";
    /** 娱乐微短剧：审核状态事件. */
    public static final String SECVOD_AUDIT_EVENT = "secvod_audit_event";
    /** 直播长期订阅：长期订阅状态通知. */
    public static final String WXALIVE_FOLLOW_NOTIFY = "wxalive_follow_notify";
    /** 直播长期订阅：长期订阅群发结果通知. */
    public static final String WXALIVE_PUSH_MESSAGE_NOTIFY = "wxalive_push_message_notify";
    /**
     * 付费管理：订单用量告警事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/charge/charge_mp_service_quota_notify.html">付费管理订单用量告警事件</a>
     */
    public static final String CHARGE_MP_SERVICE_QUOTA_NOTIFY = "charge_mp_service_quota_notify";
    /**
     * 付费管理：订单有效期告警事件.
     * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/charge/charge_mp_service_validity_notify.html">付费管理订单有效期告警事件</a>
     */
    public static final String CHARGE_MP_SERVICE_VALIDITY_NOTIFY = "charge_mp_service_validity_notify";
  }

  /**
   * 付费管理订单告警事件类型枚举（event_type）.
   * <p>文档：
   * <ul>
   *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/charge/charge_mp_service_quota_notify.html">付费管理订单用量告警事件</a></li>
   *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/charge/charge_mp_service_validity_notify.html">付费管理订单有效期告警事件</a></li>
   * </ul>
   * </p>
   */
  @UtilityClass
  public static final class ChargeEventType {
    /** 订单用量告警事件（余量 20% / 10% / 5% / 0% 触发）. */
    public static final int QUOTA_NOTIFY = 3;
    /** 订单有效期告警事件（到期前 15天 / 7天 / 3天 / 1天 / 到期时间触发）. */
    public static final int VALIDITY_NOTIFY = 4;
  }

  /**
   * 物流助手-快递服务商用户投诉类型枚举（waybill_complaint）.
   * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/user_complaints.html">用户投诉事件</a>
   */
  @UtilityClass
  public static final class WaybillComplainType {
    /** 快件延误. */
    public static final int DELAY = 1004;
    /** 快件丢失. */
    public static final int LOST = 1005;
    /** 快件破损短少. */
    public static final int DAMAGED_OR_SHORT = 1006;
    /** 服务态度. */
    public static final int SERVICE_ATTITUDE = 1007;
    /** 其他. */
    public static final int OTHER = 1008;
  }

  /**
   * 物流助手-快递服务商运力下单/查运费场景值枚举（add_single_waybill / query_single_waybill_fee）.
   * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a>
   */
  @UtilityClass
  public static final class SingleWaybillScene {
    /** C端散单. */
    public static final int C_SCATTER = 1;
    /** B端退货. */
    public static final int B_RETURN = 2;
    /** B端发货. */
    public static final int B_DELIVERY = 3;
  }

  /**
   * 物流助手-快递服务商取消订单原因 ID 枚举（cancel_single_waybill）.
   * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/cancel_order.html">取消订单</a>
   */
  @UtilityClass
  public static final class SingleWaybillCancelId {
    /** 不想寄了. */
    public static final int NO_LONGER_SEND = 1;
    /** 下错单. */
    public static final int WRONG_ORDER = 2;
    /** 重复下单. */
    public static final int DUPLICATE_ORDER = 3;
    /** 运费太贵. */
    public static final int TOO_EXPENSIVE = 4;
    /** 无人联系. */
    public static final int NO_CONTACT = 5;
    /** 取件太慢. */
    public static final int PICKUP_TOO_SLOW = 6;
    /** 态度差. */
    public static final int BAD_ATTITUDE = 7;
    /** 其他原因. */
    public static final int OTHER = 8;
  }

  /**
   * 即时配送-运力方取消/预取消订单原因 ID 枚举（transport_cancel_order / transport_precancel_order）.
   * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Cancel_order_operation.html">取消订单操作</a>
   */
  @UtilityClass
  public static final class DeliveryCancelReasonId {
    /** 暂时不需要邮寄. */
    public static final int NO_LONGER_NEEDED = 1;
    /** 价格不合适. */
    public static final int PRICE_UNSUITABLE = 2;
    /** 订单信息有误，重新下单. */
    public static final int ORDER_INFO_WRONG = 3;
    /** 骑手取货不及时. */
    public static final int PICKUP_DELAY = 4;
    /** 骑手配送不及时. */
    public static final int DELIVERY_DELAY = 5;
    /** 其他原因（需填写取消原因）. */
    public static final int OTHER = 6;
  }

  /**
   * 即时配送订单状态枚举（mock_update_order_status / transport_query_order_status）.
   * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Check_order_status.html">查询订单状态</a>
   */
  @UtilityClass
  public static final class DeliveryOrderStatus {
    /** 配送公司接单阶段——等待分配骑手，即初始状态. */
    public static final int WAIT_FOR_COURIER = 101;
    /** 配送公司接单阶段——分配骑手成功. */
    public static final int COURIER_ASSIGNED = 102;
    /** 配送公司接单阶段——商家取消订单，订单结束. */
    public static final int MERCHANT_CANCELED_AT_ACCEPT = 103;
    /** 骑手取货阶段——骑手到店开始取货. */
    public static final int ARRIVED_AT_SHOP = 201;
    /** 骑手取货阶段——取货成功. */
    public static final int PICKUP_SUCCESS = 202;
    /** 骑手取货阶段——取货失败，商家取消订单，订单结束. */
    public static final int PICKUP_FAILED_MERCHANT_CANCEL = 203;
    /** 骑手取货阶段——取货失败，骑手因自身原因取消订单，订单结束. */
    public static final int PICKUP_FAILED_COURIER_CANCEL = 204;
    /** 骑手取货阶段——取货失败，骑手因商家原因取消订单，订单结束. */
    public static final int PICKUP_FAILED_MERCHANT_REASON = 205;
    /** 骑手配送阶段——配送中. */
    public static final int DELIVERING = 301;
    /** 骑手配送阶段——配送成功，订单结束. */
    public static final int DELIVERED = 302;
    /** 骑手配送阶段——商家取消订单，配送物品开始返还商家. */
    public static final int RETURNING_MERCHANT_CANCEL = 303;
    /** 骑手配送阶段——无法联系收货人，配送物品开始返还商家. */
    public static final int RETURNING_UNREACHABLE = 304;
    /** 骑手配送阶段——收货人拒收，配送物品开始返还商家. */
    public static final int RETURNING_REJECTED = 305;
    /** 骑手返回配送货品阶段——货品返还商户成功，订单结束. */
    public static final int RETURNED_TO_MERCHANT = 401;
    /** 因运力系统原因取消，订单结束. */
    public static final int CANCELED_BY_SYSTEM = 501;
    /** 因不可抗拒因素取消，订单结束. */
    public static final int CANCELED_BY_FORCE_MAJEURE = 502;
  }
}
