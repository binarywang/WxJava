package com.binarywang.wxjava.store.bean.message.product;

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
 * 商品定时开售事件消息（product_spu_timing_onsale）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/product_callback/Product_TimingOnSale_Event_Notification.html">商品定时开售</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class SpuTimingOnSaleMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 商品定时开售事件主体
   */
  @JsonProperty("ProductSpuTimingOnSale")
  @JacksonXmlProperty(localName = "ProductSpuTimingOnSale")
  private TimingOnSaleInfo productSpuTimingOnSale;

  /**
   * 商品定时开售事件详情
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class TimingOnSaleInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品 ID
     */
    @JsonProperty("product_id")
    @JacksonXmlProperty(localName = "product_id")
    private String productId;

    /**
     * 操作类型（2：取消开售；3：提前开售；4：到时自动开售）
     */
    @JsonProperty("oper_type")
    @JacksonXmlProperty(localName = "oper_type")
    private Integer operType;

    /**
     * 原定开售时间，秒级 Unix 时间戳，0 表示没有配置开售时间
     */
    @JsonProperty("onsale_time")
    @JacksonXmlProperty(localName = "onsale_time")
    private Long onsaleTime;
  }

  @Override
  public String toString() {
    return "SpuTimingOnSaleMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }
}
