package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 罗盘查询区间，起止日期成对填写，格式为 yyyyMMdd。 */
@Data
public class CompassShopDateRangeParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 区间开始日期。 */
  @JsonProperty("begin_date")
  private String beginDate;

  /** 区间结束日期，含当天。 */
  @JsonProperty("end_date")
  private String endDate;
}
