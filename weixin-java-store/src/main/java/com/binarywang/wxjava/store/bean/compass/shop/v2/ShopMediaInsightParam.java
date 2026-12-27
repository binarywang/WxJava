package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 小店直播或短视频洞察查询条件。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopMediaInsightParam extends CompassShopDateRangeParam {
  private static final long serialVersionUID = 1L;

  /** 按官方请求示例提交单个类目 ID。与类目路径互斥。 */
  @JsonIgnore
  private String categoryId;

  /** 按类目层级由高到低排列，最多三级。与单个类目 ID 互斥。 */
  @JsonIgnore
  private List<Long> categoryIdPath;

  /** 1 自营，2 合作。 */
  @JsonProperty("sale_type")
  private Integer saleType;

  /** 每页数量，默认及最大值为 10。 */
  private Integer limit;

  /** 分页偏移量，默认 0。 */
  private Long offset;
}
