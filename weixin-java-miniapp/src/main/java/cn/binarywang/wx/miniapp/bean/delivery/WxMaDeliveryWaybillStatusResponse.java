package cn.binarywang.wx.miniapp.bean.delivery;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import cn.binarywang.wx.miniapp.util.xml.XStreamTransformer;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;

/**
 * 即时配送配送单配送状态更新通知回复报文（update_waybill_status）.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_business/Delivery_order_delivery_status_update_notification_interface.html">配送单配送状态更新通知接口</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
@WxXmlAlias("xml")
public class WxMaDeliveryWaybillStatusResponse implements Serializable {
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

  /** 事件类型，固定为 update_waybill_status. */
  @SerializedName("Event")
  @WxXmlAlias("Event")
  @WxXmlCData
  private String event = "update_waybill_status";

  /** 错误码（0 表示成功）. */
  @SerializedName("resultcode")
  @WxXmlAlias("resultcode")
  private Integer resultCode;

  /** 错误描述. */
  @SerializedName("resultmsg")
  @WxXmlAlias("resultmsg")
  @WxXmlCData
  private String resultMsg;

  /** 序列化为 XML 字符串. */
  public String toXml() {
    return XStreamTransformer.toXml(WxMaDeliveryWaybillStatusResponse.class, this);
  }

  /** 序列化为 JSON 字符串. */
  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
