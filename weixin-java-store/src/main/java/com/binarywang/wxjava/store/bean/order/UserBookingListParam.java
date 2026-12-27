package com.binarywang.wxjava.store.bean.order;

import com.binarywang.wxjava.store.bean.base.TimeRange;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.ToString;

/** 用户预约发货查询条件。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class UserBookingListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 可筛选的订单 ID，以 JSON 数字发送。 */
  @JsonProperty("order_id_list")
  private List<Long> orderIdList;
  /** 1 指定时间发货，2 暂不发货。 */
  @JsonProperty("booking_type")
  private Integer bookingType;
  /** 下单时间范围，间隔不超过 7 天。 */
  @JsonProperty("time_range_order_create")
  private TimeRange timeRangeOrderCreate;
  /** 预约发货时间范围，间隔不超过 7 天。 */
  @JsonProperty("time_range_booking_predict")
  private TimeRange timeRangeBookingPredict;
  /** 分页条件。 */
  @JsonProperty("page_info")
  private Page pageInfo;

  /** 预约发货查询的分页信息。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class Page implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long offset;
    /** 默认 20，最大 100。 */
    private Integer limit;
    /** 上一页返回的分页参数。 */
    @JsonProperty("next_key")
    private String nextKey;
  }
}
