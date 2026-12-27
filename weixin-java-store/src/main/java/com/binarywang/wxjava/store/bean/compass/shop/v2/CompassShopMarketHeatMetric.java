package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 市场榜单的曝光、成交、增长热度区间。 */
@Data
public class CompassShopMarketHeatMetric implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("exposure_heat_index")
  private String exposureHeatIndex;

  @JsonProperty("pay_heat_index")
  private String payHeatIndex;

  @JsonProperty("pay_growth_index")
  private String payGrowthIndex;
}
