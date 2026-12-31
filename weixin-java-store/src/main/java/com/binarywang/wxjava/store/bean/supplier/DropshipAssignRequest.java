package com.binarywang.wxjava.store.bean.supplier;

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
 * 代发单分配请求。
 *
 * @author <a href="https://github.com/github-copilot">GitHub Copilot</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"orderId", "supplierId", "supplierAppid", "dropshipProductList"})
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DropshipAssignRequest implements Serializable {
  private static final long serialVersionUID = 6945436332042017565L;

  @JsonProperty("order_id")
  private String orderId;

  @JsonProperty("supplier_id")
  private String supplierId;

  @JsonProperty("supplier_appid")
  private String supplierAppid;

  @JsonProperty("dropship_product_list")
  private List<DropshipProduct> dropshipProductList;

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  @AllArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class DropshipProduct implements Serializable {
    private static final long serialVersionUID = 4120987654321098765L;

    @JsonProperty("spu_id")
    private String spuId;

    @JsonProperty("sku_id")
    private String skuId;

    @JsonProperty("product_cnt")
    private Integer productCnt;
  }
}
