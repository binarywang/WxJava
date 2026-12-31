package cn.binarywang.wx.miniapp.bean.delivery;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;

/**
 * 即时配送配送单状态更新通知骑手信息（update_waybill_status）.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/deliver/deliver_by_business/Delivery_order_delivery_status_update_notification_interface.html">配送单配送状态更新通知接口</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"name", "phone"})
@NoArgsConstructor
@Accessors(chain = true)
public class WxMaDeliveryAgent implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 骑手姓名. */
  @SerializedName("name")
  @WxXmlAlias("name")
  @WxXmlCData
  private String name;

  /** 骑手电话. */
  @SerializedName("phone")
  @WxXmlAlias("phone")
  @WxXmlCData
  private String phone;

  /** 预计送达时间戳，配送中返回. */
  @SerializedName("reach_time")
  @WxXmlAlias("reach_time")
  private Long reachTime;
}
