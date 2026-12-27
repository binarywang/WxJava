package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 小店成交分析数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopTransactionAnalysisResponse extends CompassShopDimensionResponse<ShopTransactionAnalysisResponse.Row> {
  private static final long serialVersionUID = 1L;

  /** 成交分析的一行数据。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class Row extends CompassShopDimensionResponse.Dimension {
    private static final long serialVersionUID = 1L;

    private Metric metric;

    private Category category;
  }

  /** 成交指标，保留微信返回的数值字符串。 */
  @Data
  public static class Metric implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("pay_gmv")
    private String payGmv;

    @JsonProperty("pay_order_cnt")
    private String payOrderCnt;

    @JsonProperty("pay_uv")
    private String payUv;

    @JsonProperty("product_click_uv")
    private String productClickUv;

    @JsonProperty("create_gmv")
    private String createGmv;

    @JsonProperty("create_order_cnt")
    private String createOrderCnt;

    @JsonProperty("create_order_uv")
    private String createOrderUv;

    @JsonProperty("pay_gmv_per_uv")
    private String payGmvPerUv;

    @JsonProperty("pay_refund_gmv")
    private String payRefundGmv;

    @JsonProperty("refund_gmv")
    private String refundGmv;

    @JsonProperty("pay_product_id_cnt")
    private String payProductIdCnt;

    @JsonProperty("pay_product_cnt")
    private String payProductCnt;

    @JsonProperty("pay_gmv_per_product_cnt")
    private String payGmvPerProductCnt;
  }

  /** 成交分类，保留微信定义的类目 ID 字段。 */
  @Data
  public static class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("cat_id_1_")
    private String catId1;

    @JsonProperty("cat_id_2_")
    private String catId2;

    @JsonProperty("cat_id_3_")
    private String catId3;

    @JsonProperty("cat_name_1")
    private String catName1;

    @JsonProperty("cat_name_2")
    private String catName2;

    @JsonProperty("cat_name_3")
    private String catName3;
  }
}
