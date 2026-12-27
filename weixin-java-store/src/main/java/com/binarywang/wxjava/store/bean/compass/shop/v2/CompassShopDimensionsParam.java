package com.binarywang.wxjava.store.bean.compass.shop.v2;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 按日期与维度拆分罗盘数据。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CompassShopDimensionsParam extends CompassShopDateRangeParam {
  private static final long serialVersionUID = 1L;

  /** 取值见对应接口文档。不传时返回汇总。 */
  private List<String> dimensions;
}
