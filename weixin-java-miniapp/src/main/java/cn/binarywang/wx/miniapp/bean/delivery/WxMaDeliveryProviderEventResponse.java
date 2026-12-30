package cn.binarywang.wx.miniapp.bean.delivery;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import cn.binarywang.wx.miniapp.util.xml.XStreamTransformer;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;

/**
 * 即时配送-运力方回调事件统一回复报文（支持 mock_update_order_status / transport_cancel_order / transport_confirm_return_to_biz / transport_precancel_order / transport_query_order_status）.
 *
 * <p>官方文档：
 * <ul>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Simulate_update_order_status_interface.html">模拟更新订单状态接口</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Cancel_order_operation.html">取消订单操作</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Exceptionally_delivered_merchant_receipt_confirmation.html">异常妥投商户收货确认</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Precancellation_of_orders.html">预取消订单操作</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_provider/Check_order_status.html">查询订单状态</a></li>
 * </ul>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@WxXmlAlias("xml")
public class WxMaDeliveryProviderEventResponse implements Serializable {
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

  /** 事件类型（mock_update_order_status / transport_cancel_order / transport_confirm_return_to_biz / transport_precancel_order / transport_query_order_status）. */
  @SerializedName("Event")
  @WxXmlAlias("Event")
  @WxXmlCData
  private String event;

  /** 错误码（0 表示成功）. */
  @SerializedName("resultcode")
  @WxXmlAlias("resultcode")
  private Integer resultCode;

  /** 错误描述. */
  @SerializedName("resultmsg")
  @WxXmlAlias("resultmsg")
  @WxXmlCData
  private String resultMsg;

  /** 扣除或预计扣除的违约金，单位元（transport_cancel_order / transport_precancel_order 返回）. */
  @SerializedName("deduct_fee")
  @WxXmlAlias("deduct_fee")
  private BigDecimal deductFee;

  /** 扣费说明（transport_cancel_order / transport_precancel_order 返回）. */
  @SerializedName("desc")
  @WxXmlAlias("desc")
  @WxXmlCData
  private String desc;

  /** 当前订单状态（transport_query_order_status 返回）. */
  @SerializedName("order_status")
  @WxXmlAlias("order_status")
  private Integer orderStatus;

  /** 附加信息（transport_query_order_status 返回，选填）. */
  @SerializedName("action_msg")
  @WxXmlAlias("action_msg")
  @WxXmlCData
  private String actionMsg;

  /** 配送单 ID（transport_query_order_status 返回）. */
  @SerializedName("waybill_id")
  @WxXmlAlias("waybill_id")
  @WxXmlCData
  private String waybillId;

  /** 序列化为 XML 字符串. */
  public String toXml() {
    return XStreamTransformer.toXml(WxMaDeliveryProviderEventResponse.class, this);
  }

  /** 序列化为 JSON 字符串. */
  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
