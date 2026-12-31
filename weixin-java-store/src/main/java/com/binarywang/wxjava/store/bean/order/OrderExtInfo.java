package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 订单备注信息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"customerNotes", "merchantNotes", "vipOrderSessionId"})
@NoArgsConstructor
public class OrderExtInfo implements Serializable {

  private static final long serialVersionUID = 4568097877621455429L;
  /**
   * 用户备注
   */
  @JsonProperty("customer_notes")
  private String customerNotes;

  /**
   * 商家备注
   */
  @JsonProperty("merchant_notes")
  private String merchantNotes;

  /**
   * 确认收货时间，包括用户主动确认收货和超时自动确认收货
   */
  @JsonProperty("confirm_receipt_time")
  private Long confirmReceiptTime;

  /**
   * 视频号id
   */
  @JsonProperty("finder_id")
  private String finderId;

  /**
   * 直播id
   */
  @JsonProperty("live_id")
  private String liveId;

  /**
   * 下单场景，枚举值见 {@link com.binarywang.wxjava.store.enums.OrderScene}
   */
  @JsonProperty("order_scene")
  private Integer orderScene;

  /**
   * 会员权益 session_id
   */
  @JsonProperty("vip_order_session_id")
  private String vipOrderSessionId;

  /**
   * 用于判断分佣单是否已生成【0：未生成 1:已生成】
   */
  @JsonProperty("commission_handling_progress")
  private Integer commissionHandlingProgress;

  /**
   * 商家备注颜色
   */
  @JsonProperty("merchant_notes_tag_color")
  private Integer merchantNotesTagColor;
}
