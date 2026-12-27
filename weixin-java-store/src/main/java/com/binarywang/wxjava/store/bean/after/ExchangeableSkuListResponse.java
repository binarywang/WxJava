package com.binarywang.wxjava.store.bean.after;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 订单商品可更换的 SKU 列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class ExchangeableSkuListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 可替换 SKU 的 ID。 */
  @JsonProperty("sku_id_list")
  private List<String> skuIdList;
}
