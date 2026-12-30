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
 * 物流助手-物流公司侧回调事件统一回复报文（支持 cancel_waybill / check_biz / add_waybill / get_quota / waybill_notify_query / query_single_waybill_pay / waybill_complaint）.
 * <p>
 * 官方文档：
 * <ul>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/payment_completion_notification.html">支付完成通知</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/user_complaints.html">用户投诉事件</a></li>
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

  /** 事件类型（cancel_waybill / check_biz / add_waybill / get_quota / waybill_notify_query / query_single_waybill_pay / waybill_complaint）. */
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
}
