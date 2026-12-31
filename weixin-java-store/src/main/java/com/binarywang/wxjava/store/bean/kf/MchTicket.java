package com.binarywang.wxjava.store.bean.kf;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/** 微信小店商家工单，时间均为秒级 Unix 时间戳。 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"description", "orderId", "orderInfo", "userInfo", "merchantOperate", "platformOperate"})
@NoArgsConstructor
public class MchTicket implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("ticket_id")
  private String ticketId;

  @JsonProperty("ticket_class_type")
  private Integer ticketClassType;

  @JsonProperty("ticket_state")
  private Integer ticketState;

  @JsonProperty("ticket_begin_time")
  private Long ticketBeginTime;

  @JsonProperty("ticket_deal_end_time")
  private Long ticketDealEndTime;

  @JsonProperty("merchant_operate_time")
  private Long merchantOperateTime;

  @JsonProperty("platform_operate_time")
  private Long platformOperateTime;

  @JsonProperty("description")
  private String description;

  @JsonProperty("order_id")
  private String orderId;

  @JsonProperty("aftersale_id")
  private String aftersaleId;

  @JsonProperty("platform_review_result")
  private Integer platformReviewResult;

  @JsonProperty("order_info")
  private OrderInfo orderInfo;

  @JsonProperty("user_info")
  private UserInfo userInfo;

  @JsonProperty("merchant_operate")
  private MerchantOperate merchantOperate;

  @JsonProperty("platform_operate")
  private PlatformOperate platformOperate;

  @JsonProperty("create_time")
  private Long createTime;

  @JsonProperty("update_time")
  private Long updateTime;

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "orderId")
  @NoArgsConstructor
  public static class OrderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("order_id")
    private String orderId;

    /** 实付金额（分） */
    @JsonProperty("actual_price")
    private Long actualPrice;

    @JsonProperty("goods_list")
    private List<Goods> goodsList;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class Goods implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("good_name")
    private String goodName;

    @JsonProperty("good_count")
    private Integer goodCount;

    @JsonProperty("product_id")
    private Long productId;

    @JsonProperty("sku_id")
    private Long skuId;

    @JsonProperty("thumb_img")
    private String thumbImg;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "description")
  @NoArgsConstructor
  public static class UserInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("description")
    private String description;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "description")
  @NoArgsConstructor
  public static class MerchantOperate implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("merchant_reply")
    private Integer merchantReply;

    @JsonProperty("description")
    private String description;

    @JsonProperty("confer_time")
    private Long conferTime;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"reason", "replyDescription"})
  @NoArgsConstructor
  public static class PlatformOperate implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("audit_result")
    private Integer auditResult;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("is_agree")
    private Integer isAgree;

    @JsonProperty("reply_description")
    private String replyDescription;

    @JsonProperty("platform_reply_time")
    private Long platformReplyTime;
  }
}
