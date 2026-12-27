package com.binarywang.wxjava.store.bean.order;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 用户预约发货记录和下一页参数。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class UserBookingListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("record_list")
  private List<Booking> recordList;
  @JsonProperty("next_page")
  private UserBookingListParam.Page nextPage;
  private Long total;

  /** 单条用户预约发货记录，时间字段均为秒级时间戳。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("order_id")
    private String orderId;
    /** 1 指定时间发货，2 暂不发货。 */
    @JsonProperty("booking_type")
    private Integer bookingType;
    @JsonProperty("booking_predict_time")
    private Long bookingPredictTime;
    @JsonProperty("original_delivery_time")
    private Long originalDeliveryTime;
    @JsonProperty("order_create_time")
    private Long orderCreateTime;
    @JsonProperty("create_time")
    private Long createTime;
    @JsonProperty("update_time")
    private Long updateTime;
  }
}
