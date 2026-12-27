package com.binarywang.wxjava.store.bean.present;

import com.binarywang.wxjava.store.bean.base.StreamPageParam;
import com.binarywang.wxjava.store.bean.base.TimeRange;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 礼物订单列表查询参数。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class PresentOrderListParam extends StreamPageParam {
  private static final long serialVersionUID = 1L;

  /** 创建时间范围，最长 7 天。 */
  @JsonProperty("create_time_range")
  private TimeRange createTimeRange;
  /** 更新时间范围，最长 7 天。两种范围至少填写一种。 */
  @JsonProperty("update_time_range")
  private TimeRange updateTimeRange;
  /** 小店 AppID。 */
  @JsonProperty("shop_appid")
  private String shopAppId;
}
