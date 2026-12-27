package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 小店罗盘市场榜单查询条件。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShopMarketRankParam extends CompassShopDateRangeParam {
  private static final long serialVersionUID = 1L;

  /** 一或两级类目 ID，从上级到下级排列。 */
  @JsonProperty("cat_id")
  private List<Long> categoryIds;

  /** 1 热门榜，2 增长榜。 */
  @JsonProperty("rank_type")
  private Integer rankType;

  /** 分页大小，默认及最大值为 10。 */
  private Integer limit;

  /** 分页偏移量，默认 0。 */
  private Long offset;
}
