package com.binarywang.wxjava.store.bean.present;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.ToString;

/** 按礼物子单指定收礼者。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class PresentReceiverSetParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 礼物订单 ID。 */
  @JsonProperty("present_order_id")
  private String presentOrderId;
  /** 要分配的子单。 */
  @JsonProperty("sub_order_list")
  private List<Receiver> subOrderList;
  /** 外部应用收礼时传 1，OpenID 须属于该应用。 */
  @JsonProperty("from_external_app")
  private Integer fromExternalApp;

  /** 礼物子单及其收礼者。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class Receiver implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 礼物子单 ID。 */
    @JsonProperty("order_id")
    private String orderId;
    /** 收礼者 OpenID。 */
    @JsonProperty("openid")
    private String openId;
  }
}
