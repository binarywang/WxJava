package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 商品分析指标，保留微信返回的数值字符串。 */
@Data
public class CompassShopProductMetric implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("product_click_uv")
  private String productClickUv;

  @JsonProperty("product_click_cnt")
  private String productClickCnt;

  @JsonProperty("create_gmv")
  private String createGmv;

  @JsonProperty("create_order_cnt")
  private String createOrderCnt;

  @JsonProperty("create_uv")
  private String createUv;

  @JsonProperty("create_product_cnt")
  private String createProductCnt;

  @JsonProperty("pay_gmv")
  private String payGmv;

  @JsonProperty("pay_gmv_after_refund")
  private String payGmvAfterRefund;

  @JsonProperty("pay_order_cnt")
  private String payOrderCnt;

  @JsonProperty("pay_uv")
  private String payUv;

  @JsonProperty("pay_product_cnt")
  private String payProductCnt;

  @JsonProperty("add_shop_cart_pay_uv")
  private String addShopCartPayUv;

  @JsonProperty("add_shop_cart_pay_ratio")
  private String addShopCartPayRatio;

  @JsonProperty("add_shop_cart_pay_gmv")
  private String addShopCartPayGmv;

  @JsonProperty("pay_gmv_per_uv")
  private String payGmvPerUv;

  @JsonProperty("product_click_to_pay_cnt_ratio")
  private String productClickToPayCntRatio;

  @JsonProperty("pay_finder_cnt")
  private String payFinderCnt;

  @JsonProperty("neg_evaluation_ratio")
  private String negEvaluationRatio;

  @JsonProperty("pay_refund_gmv")
  private String payRefundGmv;

  @JsonProperty("pay_refund_uv")
  private String payRefundUv;

  @JsonProperty("pay_refund_order_cnt")
  private String payRefundOrderCnt;

  @JsonProperty("pay_refund_order_ratio")
  private String payRefundOrderRatio;

  @JsonProperty("refund_gmv")
  private String refundGmv;

  @JsonProperty("refund_product_cnt")
  private String refundProductCnt;

  @JsonProperty("refund_order_cnt")
  private String refundOrderCnt;

  @JsonProperty("refund_uv")
  private String refundUv;

  @JsonProperty("platform_actual_commission")
  private String platformActualCommission;

  @JsonProperty("finderuin_actual_commission")
  private String finderuinActualCommission;

  @JsonProperty("captain_actual_commission")
  private String captainActualCommission;

  @JsonProperty("platform_predict_commission")
  private String platformPredictCommission;

  @JsonProperty("finderuin_predict_commission")
  private String finderuinPredictCommission;

  @JsonProperty("captain_predict_commission")
  private String captainPredictCommission;

  @JsonProperty("predict_commission")
  private String predictCommission;

  @JsonProperty("actual_commission")
  private String actualCommission;
}
