package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 商品卡曝光、点击、成交指标，保留微信返回的数值字符串。 */
@Data
public class CompassShopCardMetric implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("product_view_cnt")
  private String productViewCnt;

  @JsonProperty("product_view_uv")
  private String productViewUv;

  @JsonProperty("product_click_cnt")
  private String productClickCnt;

  @JsonProperty("product_click_uv")
  private String productClickUv;

  @JsonProperty("product_view_to_click_cnt_ratio")
  private String productViewToClickCntRatio;

  @JsonProperty("product_view_to_click_uv_ratio")
  private String productViewToClickUvRatio;

  @JsonProperty("pay_order_cnt")
  private String payOrderCnt;

  @JsonProperty("pay_uv")
  private String payUv;

  @JsonProperty("pay_gmv")
  private String payGmv;

  @JsonProperty("pay_product_cnt")
  private String payProductCnt;

  @JsonProperty("product_click_to_pay_uv_ratio")
  private String productClickToPayUvRatio;

  @JsonProperty("product_click_to_pay_cnt_ratio")
  private String productClickToPayCntRatio;

  @JsonProperty("pay_product_id_cnt")
  private String payProductIdCnt;
}
