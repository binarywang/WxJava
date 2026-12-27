package com.binarywang.wxjava.store.bean.league.product;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 批量新增联盟机构推广的结果。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class HeadSupplierBatchAddResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 单个商品的错误码及错误信息。 */
  @JsonProperty("result_info_list")
  private List<ProductResult> resultInfoList;

  /** 单个商品的添加结果。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class ProductResult extends WxStoreBaseResponse {
    private static final long serialVersionUID = 1L;

    @JsonProperty("product_id")
    private Long productId;
  }
}
