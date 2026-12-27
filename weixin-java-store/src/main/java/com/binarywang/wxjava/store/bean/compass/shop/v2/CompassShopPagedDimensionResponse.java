package com.binarywang.wxjava.store.bean.compass.shop.v2;

import lombok.Data;
import lombok.EqualsAndHashCode;

/** 支持分页的分维度罗盘数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class CompassShopPagedDimensionResponse<T> extends CompassShopDimensionResponse<T> {
  private static final long serialVersionUID = 1L;

  /** 可分页维度的结果总数。 */
  private Long total;
}
