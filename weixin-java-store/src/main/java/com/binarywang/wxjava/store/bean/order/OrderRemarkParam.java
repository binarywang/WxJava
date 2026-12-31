package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 订单备注
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_changemerchantnotes.html">修改订单备注</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"merchantNotes"})
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(Include.NON_NULL)
public class OrderRemarkParam implements Serializable {

  private static final long serialVersionUID = 2285714780419948468L;
  /** 订单id */
  @JsonProperty("order_id")
  private String orderId;

  /** 备注内容 */
  @JsonProperty("merchant_notes")
  private String merchantNotes;

  /** 备注标签颜色（0灰、1红、2橙、3绿、4蓝） */
  @JsonProperty("merchant_notes_tag_color")
  private Integer merchantNotesTagColor;

  public OrderRemarkParam(String orderId, String merchantNotes) {
    this.orderId = orderId;
    this.merchantNotes = merchantNotes;
  }

}
