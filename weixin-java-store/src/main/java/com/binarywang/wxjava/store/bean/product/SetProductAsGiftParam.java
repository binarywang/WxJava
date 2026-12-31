package com.binarywang.wxjava.store.bean.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 在售商品转赠品请求参数（含划拨赠品 SKU 库存）.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SetProductAsGiftParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 设置为原始商品 ID */
  @JsonProperty("product_id")
  private String productId;

  /** 赠品 SKU 列表 */
  @JsonProperty("skus")
  private List<GiftSku> skus;

  /**
   * 赠品 SKU 划拨信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class GiftSku implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 设置为原始商品 skuID */
    @JsonProperty("sku_id")
    private String skuId;

    /** 划拨给赠品的库存数量 */
    @JsonProperty("stock_num")
    private Integer stockNum;
  }
}
