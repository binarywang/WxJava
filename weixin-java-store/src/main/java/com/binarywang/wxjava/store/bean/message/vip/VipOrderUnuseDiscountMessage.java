package com.binarywang.wxjava.store.bean.message.vip;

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
 * 用户取消使用会员权益回调消息（channels_ec_order_unuse_vip_discount）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_order_unuse_vip_discount.html">用户取消使用会员权益</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class VipOrderUnuseDiscountMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 订单取消使用会员权益主体
   */
  @JsonProperty("order_info")
  @JacksonXmlProperty(localName = "order_info")
  private OrderUnuseInfo orderInfo;

  @Override
  public String toString() {
    return "VipOrderUnuseDiscountMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }

  /**
   * 订单取消使用权益详情
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class OrderUnuseInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 店铺 AppID
     */
    @JsonProperty("shop_appid")
    @JacksonXmlProperty(localName = "shop_appid")
    private String shopAppid;

    /**
     * 下单页面的会话 ID
     */
    @JsonProperty("order_session_id")
    @JacksonXmlProperty(localName = "order_session_id")
    private String orderSessionId;

    /**
     * 用户某次下单行为的唯一 ID（与 channels_ec_order_use_vip_discount 事件同名字段对应）
     */
    @JsonProperty("unique_id")
    @JacksonXmlProperty(localName = "unique_id")
    private String uniqueId;
  }
}
