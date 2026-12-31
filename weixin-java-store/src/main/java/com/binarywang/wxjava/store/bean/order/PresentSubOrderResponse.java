package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * 获取礼物单的子单列表 响应
 *
 * @author GitHub Copilot
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_getpresentsuborder.html">获取礼物单的子单列表</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class PresentSubOrderResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = 1L;

  /** 子单订单号列表 */
  @JsonProperty("order_ids")
  @JsonAlias("sub_order_ids")
  private List<String> subOrderIds;

  @JsonIgnore
  public List<String> getOrderIds() {
    return this.subOrderIds;
  }

  @JsonIgnore
  public void setOrderIds(List<String> orderIds) {
    this.subOrderIds = orderIds;
  }

}
