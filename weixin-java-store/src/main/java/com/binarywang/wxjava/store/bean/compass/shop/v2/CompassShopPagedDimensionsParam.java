package com.binarywang.wxjava.store.bean.compass.shop.v2;

import lombok.Data;
import lombok.EqualsAndHashCode;

/** 带分页的罗盘维度查询。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CompassShopPagedDimensionsParam extends CompassShopDimensionsParam {
  private static final long serialVersionUID = 1L;

  /** 实体列表的分页大小，默认及最大值为 10。 */
  private Integer limit;

  /** 分页偏移量，默认 0。 */
  private Long offset;
}
