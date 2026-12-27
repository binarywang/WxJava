package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 罗盘店铺人群分析查询条件。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopSaleProfileV2Param extends CompassShopDateRangeParam {
  private static final long serialVersionUID = 1L;

  /** 人群类型，取值见该接口文档。 */
  @JsonProperty("user_type")
  private String userType;

  /** 人群维度字段，省略时返回全部。 */
  @JsonProperty("field_list")
  private List<String> fieldList;
}
