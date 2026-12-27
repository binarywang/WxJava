package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 罗盘商品详情和指标。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopProductDetailV2Response extends CompassShopDimensionResponse<ShopProductDetailV2Response.Row> {
  private static final long serialVersionUID = 1L;

  @JsonProperty("product_info")
  private CompassShopProductInfo productInfo;

  /** 商品详情的一行数据。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class Row extends CompassShopDimensionResponse.Dimension {
    private static final long serialVersionUID = 1L;

    private Metric metric;

    @JsonProperty("account_info")
    private CompassShopAccountInfo accountInfo;

    @JsonProperty("sku_info")
    private SkuInfo skuInfo;
  }

  /** 含品质退款及投诉率的商品指标。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class Metric extends CompassShopProductMetric {
    private static final long serialVersionUID = 1L;

    @JsonProperty("quality_refund_rate")
    private String qualityRefundRate;

    @JsonProperty("complaint_rate")
    private String complaintRate;
  }

  /** 商品 SKU 的成交和退款信息。 */
  @Data
  public static class SkuInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("sku_name")
    private String skuName;

    @JsonProperty("pay_gmv")
    private String payGmv;

    @JsonProperty("pay_order_cnt")
    private String payOrderCnt;

    @JsonProperty("pay_product_cnt")
    private String payProductCnt;

    @JsonProperty("pay_refund_gmv")
    private String payRefundGmv;

    @JsonProperty("pay_refund_order_cnt")
    private String payRefundOrderCnt;

    @JsonProperty("pay_refund_product_cnt")
    private String payRefundProductCnt;
  }
}
