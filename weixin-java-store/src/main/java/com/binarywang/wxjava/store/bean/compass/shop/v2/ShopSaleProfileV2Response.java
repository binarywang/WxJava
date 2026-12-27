package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 店铺各维度的人群数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopSaleProfileV2Response extends CompassShopDataResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("field_list")
  private List<String> fieldList;

  @JsonProperty("data_list")
  private List<DimensionData> dataList;

  /** 单个人群维度。 */
  @Data
  public static class DimensionData implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("dim_key")
    private String dimKey;

    @JsonProperty("dim_value_list")
    private List<DimensionValue> dimValueList;
  }

  /** 单个人群细分的数量及占比。 */
  @Data
  public static class DimensionValue implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("dim_value")
    private String dimValue;

    @JsonProperty("user_cnt")
    private String userCnt;

    private String ratio;
  }
}
