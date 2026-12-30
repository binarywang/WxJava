package com.binarywang.wxjava.store.bean.message.after;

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
 * 保障单更新通知消息（channels_ec_guarantee_update）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/aftersale_callback/channels_ec_guarantee_update.html">保障单更新通知</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class GuaranteeMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 保障单状态更新事件主体
   */
  @JsonProperty("finder_shop_guarantee_status_update")
  @JacksonXmlProperty(localName = "finder_shop_guarantee_status_update")
  private GuaranteeStatusInfo finderShopGuaranteeStatusUpdate;

  @Override
  public String toString() {
    return "GuaranteeMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }

  /**
   * 保障单状态更新详情
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class GuaranteeStatusInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 保障单状态（如 STATUS_WAIT_MERCHANT_HANDLE、STATUS_PAY_SUCC 等）
     */
    @JsonProperty("status")
    @JacksonXmlProperty(localName = "status")
    private String status;

    /**
     * 小店保障单号
     */
    @JsonProperty("guarantee_order_id")
    @JacksonXmlProperty(localName = "guarantee_order_id")
    private String guaranteeOrderId;

    /**
     * 小店订单号
     */
    @JsonProperty("order_id")
    @JacksonXmlProperty(localName = "order_id")
    private String orderId;
  }
}
