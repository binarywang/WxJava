package cn.binarywang.wx.miniapp.bean.express;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import cn.binarywang.wx.miniapp.util.xml.XStreamTransformer;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import me.chanjar.weixin.common.util.xml.WxXmlImplicit;

/**
 * 物流助手-物流公司侧回调事件统一回复报文（支持 cancel_waybill / check_biz / add_waybill / get_quota / waybill_notify_query / query_single_waybill_pay / waybill_complaint / remind_waybill / add_single_waybill / cancel_single_waybill / query_single_waybill_fee / query_single_waybill / waybill_query_expect_time_range / waybill_evaluate_agent）.
 * <p>
 * 官方文档：
 * <ul>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/payment_completion_notification.html">支付完成通知</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/user_complaints.html">用户投诉事件</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/User_reminder.html">用户催单</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/cancel_order.html">取消订单</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/check_standard_shipping.html">通过收发件地址查询标准运费</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/query_waybill.html">查询运单</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/check_reservation.html">查询所在城市的预约时间段</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/rate_my_brother.html">给小哥评价</a></li>
 * </ul>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@WxXmlAlias("xml")
public class WxMaExpressProviderEventResponse implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 原样返回请求中的 FromUserName. */
  @SerializedName("ToUserName")
  @WxXmlAlias("ToUserName")
  @WxXmlCData
  private String toUserName;

  /** 快递公司小程序 UserName. */
  @SerializedName("FromUserName")
  @WxXmlAlias("FromUserName")
  @WxXmlCData
  private String fromUserName;

  /** 事件时间，Unix 时间戳. */
  @SerializedName("CreateTime")
  @WxXmlAlias("CreateTime")
  private Long createTime;

  /** 消息类型，固定为 event. */
  @SerializedName("MsgType")
  @WxXmlAlias("MsgType")
  @WxXmlCData
  private String msgType = "event";

  /** 事件类型（cancel_waybill / check_biz / add_waybill / get_quota / waybill_notify_query / query_single_waybill_pay / waybill_complaint / remind_waybill / add_single_waybill / cancel_single_waybill / query_single_waybill / waybill_query_expect_time_range / waybill_evaluate_agent）. */
  @SerializedName("Event")
  @WxXmlAlias("Event")
  @WxXmlCData
  private String event;

  /** 商户 ID（cancel_waybill / check_biz / add_waybill / get_quota 返回）. */
  @SerializedName("BizID")
  @WxXmlAlias("BizID")
  @WxXmlCData
  private String bizId;

  /** 唯一标识订单的 ID（cancel_waybill / add_waybill 返回）. */
  @SerializedName("OrderID")
  @WxXmlAlias("OrderID")
  @WxXmlCData
  private String orderId;

  /** 运单 ID（cancel_waybill / add_waybill 返回）. */
  @SerializedName("WayBillID")
  @WxXmlAlias("WayBillID")
  @WxXmlCData
  private String wayBillId;

  /** 订单 Token（add_waybill 返回）. */
  @SerializedName("Token")
  @WxXmlAlias("Token")
  @WxXmlCData
  private String token;

  /** 处理结果错误码（0 表示成功）. */
  @SerializedName("ResultCode")
  @WxXmlAlias("ResultCode")
  private Integer resultCode;

  /** 处理结果详情. */
  @SerializedName("ResultMsg")
  @WxXmlAlias("ResultMsg")
  @WxXmlCData
  private String resultMsg;

  /** 商户可用余额（check_biz / get_quota 返回）. */
  @SerializedName("Quota")
  @WxXmlAlias("Quota")
  private Long quota;

  /** 面单信息（add_waybill 返回，格式 ##key##value##）. */
  @SerializedName("WaybillData")
  @WxXmlAlias("WaybillData")
  @WxXmlCData
  private String waybillData;

  /** 运单创建时间，秒级时间戳（waybill_notify_query 返回）. */
  @SerializedName("WaybillCreateTime")
  @WxXmlAlias("WaybillCreateTime")
  private Long waybillCreateTime;

  /** 所有物流轨迹列表（waybill_notify_query 返回）. */
  @SerializedName("Path")
  @WxXmlAlias("Path")
  @WxXmlImplicit
  private List<WaybillPathItem> path;

  /**
   * 预计寄送/送达时间，格式 yyyy-mm-dd（remind_waybill / add_single_waybill 返回）.
   */
  @SerializedName("EstimatedDeliveryTime")
  @WxXmlAlias("EstimatedDeliveryTime")
  @WxXmlCData
  private String estimatedDeliveryTime;

  /**
   * 下单成功后跳转的地址（add_single_waybill 返回）.
   */
  @SerializedName("JumpPath")
  @WxXmlAlias("JumpPath")
  @WxXmlCData
  private String jumpPath;

  /**
   * 取件码（add_single_waybill 返回）.
   */
  @SerializedName("PickCode")
  @WxXmlAlias("PickCode")
  @WxXmlCData
  private String pickCode;

  /**
   * 发件人信息（query_single_waybill_fee / query_single_waybill 返回）.
   */
  @SerializedName("Sender")
  @WxXmlAlias("Sender")
  private WxMaExpressEventContact sender;

  /**
   * 收件人信息（query_single_waybill_fee / query_single_waybill 返回）.
   */
  @SerializedName("Receiver")
  @WxXmlAlias("Receiver")
  private WxMaExpressEventContact receiver;

  /**
   * 物品详情（query_single_waybill_fee / query_single_waybill 返回）.
   */
  @SerializedName("GoodDetail")
  @WxXmlAlias("GoodDetail")
  private WxMaExpressEventGoodDetail goodDetail;

  /**
   * 保价信息（query_single_waybill_fee / query_single_waybill 返回）.
   */
  @SerializedName("Insured")
  @WxXmlAlias("Insured")
  private WxMaExpressEventInsured insured;

  /**
   * 轨迹信息包装节点（query_single_waybill_fee / query_single_waybill 返回）.
   */
  @SerializedName("PathInfo")
  @WxXmlAlias("PathInfo")
  private PathInfo pathInfo;

  /**
   * 运单所需要支付的费用，单位分（query_single_waybill_fee / query_single_waybill 返回）.
   */
  @SerializedName("Fee")
  @WxXmlAlias("Fee")
  private Long fee;

  /**
   * 原价，单位分（query_single_waybill_fee / query_single_waybill 返回）.
   */
  @SerializedName("OriginalFee")
  @WxXmlAlias("OriginalFee")
  private Long originalFee;

  /**
   * 是否支持在线支付：0-不支持，1-支持在线支付（query_single_waybill_fee / query_single_waybill 返回）.
   */
  @SerializedName("OnlinePay")
  @WxXmlAlias("OnlinePay")
  private Integer onlinePay;

  /**
   * 支付结果：0-未支付，1-线上支付完成，2-线下支付完成（query_single_waybill_fee / query_single_waybill 返回）.
   */
  @SerializedName("PayResult")
  @WxXmlAlias("PayResult")
  private Integer payResult;

  /**
   * 预约时间段，单位小时，官方已废弃（waybill_query_expect_time_range 返回）.
   */
  @SerializedName("ExpectTimeRange")
  @WxXmlAlias("ExpectTimeRange")
  private Integer expectTimeRange;

  /**
   * 可预约时间段列表（waybill_query_expect_time_range 返回）.
   */
  @SerializedName("ValidTimeRange")
  @WxXmlAlias("ValidTimeRange")
  @WxXmlImplicit
  private List<TimeRangeItem> validTimeRange;

  /**
   * 是否可下单后 2 小时内上门，无此参数返回表示不支持（waybill_query_expect_time_range 返回）.
   */
  @SerializedName("Asap")
  @WxXmlAlias("Asap")
  private TimeRangeItem asap;

  /** 序列化为 XML 字符串. */
  public String toXml() {
    return XStreamTransformer.toXml(WxMaExpressProviderEventResponse.class, this);
  }

  /** 序列化为 JSON 字符串. */
  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }

  /** 查询订单状态响应中的物流轨迹项. */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  @Accessors(chain = true)
  public static class WaybillPathItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 轨迹变化 Unix 时间戳. */
    @SerializedName("ActionTime")
    @WxXmlAlias("ActionTime")
    private Long actionTime;

    /** 轨迹变化类型. */
    @SerializedName("ActionType")
    @WxXmlAlias("ActionType")
    private Integer actionType;

    /** 轨迹变化具体信息说明. */
    @SerializedName("ActionMsg")
    @WxXmlAlias("ActionMsg")
    @WxXmlCData
    private String actionMsg;

    /** 取件员姓名（可选）. */
    @SerializedName("PickupCourierName")
    @WxXmlAlias("PickupCourierName")
    @WxXmlCData
    private String pickupCourierName;

    /** 取件员电话（可选）. */
    @SerializedName("PickupCourierPhone")
    @WxXmlAlias("PickupCourierPhone")
    @WxXmlCData
    private String pickupCourierPhone;

    /** 派件员姓名（可选）. */
    @SerializedName("DeliveryCourierName")
    @WxXmlAlias("DeliveryCourierName")
    @WxXmlCData
    private String deliveryCourierName;

    /** 派件员电话（可选）. */
    @SerializedName("DeliveryCourierPhone")
    @WxXmlAlias("DeliveryCourierPhone")
    @WxXmlCData
    private String deliveryCourierPhone;
  }

  /**
   * 查询运单/查运费响应中的轨迹信息包装节点（query_single_waybill / query_single_waybill_fee）.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  @Accessors(chain = true)
  public static class PathInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 轨迹内容列表. */
    @SerializedName("path_info")
    @WxXmlAlias("path_info")
    @WxXmlImplicit
    private List<SingleWaybillPathItem> pathInfo;
  }

  /**
   * 查询运单/查运费响应中的轨迹内容项（query_single_waybill / query_single_waybill_fee）.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  @Accessors(chain = true)
  public static class SingleWaybillPathItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 轨迹变化 Unix 时间戳. */
    @SerializedName("action_time")
    @WxXmlAlias("action_time")
    private Long actionTime;

    /** 轨迹变化类型. */
    @SerializedName("action_type")
    @WxXmlAlias("action_type")
    private Integer actionType;

    /** 轨迹变化具体信息说明. */
    @SerializedName("action_msg")
    @WxXmlAlias("action_msg")
    @WxXmlCData
    private String actionMsg;

    /** 取件员姓名（可选）. */
    @SerializedName("pickup_courier_name")
    @WxXmlAlias("pickup_courier_name")
    @WxXmlCData
    private String pickupCourierName;

    /** 取件员电话（可选）. */
    @SerializedName("pickup_courier_phone")
    @WxXmlAlias("pickup_courier_phone")
    @WxXmlCData
    private String pickupCourierPhone;

    /** 派件员姓名（可选）. */
    @SerializedName("delivery_courier_name")
    @WxXmlAlias("delivery_courier_name")
    @WxXmlCData
    private String deliveryCourierName;

    /** 派件员电话（可选）. */
    @SerializedName("delivery_courier_phone")
    @WxXmlAlias("delivery_courier_phone")
    @WxXmlCData
    private String deliveryCourierPhone;
  }

  /**
   * 预约时间段项（waybill_query_expect_time_range）.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  @Accessors(chain = true)
  public static class TimeRangeItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 开始时间，小时数（24 小时制）. */
    @SerializedName("StartTime")
    @WxXmlAlias("StartTime")
    private Integer startTime;

    /** 结束时间，小时数（24 小时制）. */
    @SerializedName("EndTime")
    @WxXmlAlias("EndTime")
    private Integer endTime;

    /** 天数：0-今天，1-明天，2-后天. */
    @SerializedName("DayDelta")
    @WxXmlAlias("DayDelta")
    private Integer dayDelta;

    /** 状态：0-可预约，1-约满. */
    @SerializedName("Status")
    @WxXmlAlias("Status")
    private Integer status;
  }
}
