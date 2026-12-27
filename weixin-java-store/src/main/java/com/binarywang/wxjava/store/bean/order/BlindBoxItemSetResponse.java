package com.binarywang.wxjava.store.bean.order;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 设置盲盒款式的响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class BlindBoxItemSetResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 设置失败的商品项。 */
  @JsonProperty("fail_item_list")
  @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
  private List<FailedItem> failItemList;

  /** 单件商品的设置失败原因。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  @ToString(onlyExplicitlyIncluded = true)
  public static class FailedItem extends WxStoreBaseResponse {
    private static final long serialVersionUID = 1L;

    @JsonProperty("product_id")
    private String productId;
    @JsonProperty("sku_id")
    private String skuId;
    @JsonProperty("item_unique_id")
    private String itemUniqueId;
  }
}
