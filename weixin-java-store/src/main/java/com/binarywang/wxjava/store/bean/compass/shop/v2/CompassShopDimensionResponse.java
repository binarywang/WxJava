package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 按请求维度划分的罗盘数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class CompassShopDimensionResponse<T> extends CompassShopDataResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("dimension_list")
  private List<T> dimensionList;

  /** 数据维度行的轴值。 */
  @Data
  public static abstract class Dimension implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Axis> axis;
  }

  /** 数据行对应的一个维度及取值。 */
  @Data
  public static class Axis implements Serializable {
    private static final long serialVersionUID = 1L;

    private String dim;

    @JsonProperty("dim_value")
    private String dimValue;
  }
}
