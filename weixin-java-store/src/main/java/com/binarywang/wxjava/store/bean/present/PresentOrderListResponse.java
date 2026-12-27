package com.binarywang.wxjava.store.bean.present;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 礼物订单列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class PresentOrderListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  // 参数表声明为数组，官方示例也展示了单条对象形式。
  @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
  @JsonProperty("present_order_list")
  private List<OrderId> presentOrderList;
  /** 用于继续查询的分页上下文。 */
  @JsonProperty("next_key")
  private String nextKey;

  /** 礼物订单 ID。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class OrderId implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("present_order_id")
    private String presentOrderId;
  }
}
