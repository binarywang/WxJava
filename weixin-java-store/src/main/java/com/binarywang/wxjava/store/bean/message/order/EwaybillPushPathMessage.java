package com.binarywang.wxjava.store.bean.message.order;

import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 物流轨迹推送通知消息（ewaybill_push_path）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/merchant_callback/ewaybill_push_path.html">物流轨迹推送通知</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class EwaybillPushPathMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 物流轨迹推送主体
   */
  @JsonProperty("waybill_info")
  @JacksonXmlProperty(localName = "waybill_info")
  private WaybillPathInfo waybillInfo;

  @Override
  public String toString() {
    return "EwaybillPushPathMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }

  /**
   * 物流轨迹节点信息
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class WaybillPathInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 电子面单订单 ID
     */
    @JsonProperty("ewaybill_order_id")
    @JacksonXmlProperty(localName = "ewaybill_order_id")
    private Long ewaybillOrderId;

    /**
     * 运单号
     */
    @JsonProperty("waybill_id")
    @JacksonXmlProperty(localName = "waybill_id")
    private String waybillId;

    /**
     * 更新时间（Unix 时间戳，单位：秒）
     */
    @JsonProperty("update_time")
    @JacksonXmlProperty(localName = "update_time")
    private Long updateTime;

    /**
     * 轨迹节点状态（0待揽件、1揽收、2运输中、3派件、4入柜、5签收、6退回、7转寄、8异常、9出柜、99其他未知）
     */
    @JsonProperty("status")
    @JacksonXmlProperty(localName = "status")
    private Integer status;

    /**
     * 轨迹节点描述
     */
    @JsonProperty("desc")
    @JacksonXmlProperty(localName = "desc")
    private String desc;
  }
}
