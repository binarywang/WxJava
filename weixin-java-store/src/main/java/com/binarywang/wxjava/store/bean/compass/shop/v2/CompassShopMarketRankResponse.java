package com.binarywang.wxjava.store.bean.compass.shop.v2;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 市场榜单结果与分页总数。 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class CompassShopMarketRankResponse<T> extends CompassShopDataResponse {
  private static final long serialVersionUID = 1L;

  private List<T> list;

  private Long total;
}
