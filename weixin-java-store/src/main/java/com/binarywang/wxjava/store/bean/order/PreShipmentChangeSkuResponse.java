package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * 获取待发货前更换SKU待处理请求 响应
 *
 * @author GitHub Copilot
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_getpreshipmentchangeskuwaithandlelist.html">获取所有待发货前更换sku待处理请求</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class PreShipmentChangeSkuResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = 1L;

  /** 等待商家处理的换款请求订单id列表 */
  @JsonProperty("order_ids")
  private List<String> orderIds;

  /** 更换SKU信息（保留兼容） */
  @JsonProperty("change_sku_info")
  private ChangeSkuInfo changeSkuInfo;

}
