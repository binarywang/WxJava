package com.binarywang.wxjava.store.bean.product;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 批量获取库存请求参数.
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SkuStockBatchParam implements Serializable {

  private static final long serialVersionUID = 3706326762056220559L;

  /** 商品ID列表 注意这里是 productId ，序列化参数没有写错 */
  @JsonProperty("product_id")
  private List<String> productIds;

  /** 库存类型，不填默认为 0 */
  @JsonProperty("stock_type")
  private Integer stockType;

  /** 达人的视频号 finder_id（当 stock_type=1 时必填） */
  @JsonProperty("finder_id")
  private String finderId;

  /** 库存类型 ID（当 stock_type 不为 0 且不为 1 时必填） */
  @JsonProperty("stock_type_id")
  private String stockTypeId;

  /**
   * 构造基础商品 ID 列表批量查库存参数（保留原 1 参构造器兼容）.
   */
  public SkuStockBatchParam(List<String> productIds) {
    this(productIds, null, null, null);
  }
}
