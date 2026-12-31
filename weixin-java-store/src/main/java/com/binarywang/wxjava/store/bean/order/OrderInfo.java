package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 微信小店订单
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_getorder.html">获取订单详情</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"openid", "unionid", "presentNote", "presentGiverOpenid", "presentGiverUnionid",
  "orderPresentInfo", "userInfo", "orderDetail"})
@NoArgsConstructor
public class OrderInfo implements Serializable {

  private static final long serialVersionUID = -4562618835611282016L;
  /** 订单号 */
  @JsonProperty("order_id")
  protected String orderId;

  /** 订单状态，枚举值见 {@link com.binarywang.wxjava.store.enums.WxOrderStatus} */
  @JsonProperty("status")
  protected Integer status;

  /** 买家身份标识 */
  @JsonProperty("openid")
  protected String openid;

  /** union id */
  @JsonProperty("unionid")
  protected String unionid;

  /** 订单详细数据信息 */
  @JsonProperty("order_detail")
  protected OrderDetailInfo orderDetail;

  /** 售后信息 */
  @JsonProperty("aftersale_detail")
  protected AfterSaleDetail afterSaleDetail;

  /** 是否为礼物订单 */
  @JsonProperty("is_present")
  private Boolean present;

  /** 礼物订单ID */
  @JsonProperty("present_order_id_str")
  private String presentOrderId;

  /** 礼物订单留言 */
  @JsonProperty("present_note")
  private String presentNote;

  /** 礼物订单赠送者openid */
  @JsonProperty("present_giver_openid")
  private String presentGiverOpenid;

  /** 礼物订单赠送者unionid */
  @JsonProperty("present_giver_unionid")
  private String presentGiverUnionid;

  /** 礼物单类型 */
  @JsonProperty("present_send_type")
  private Integer presentSendType;

  /** 订单对应礼物单信息 */
  @JsonProperty("order_present_info")
  private OrderPresentInfo orderPresentInfo;

  /** 是否闪购订单 */
  @JsonProperty("is_flash_sale_order")
  private Boolean flashSaleOrder;

  /** 同城单信息 */
  @JsonProperty("intra_city_order_info")
  private IntraCityOrderInfo intraCityOrderInfo;

  /** 本地生活订单预约状态 */
  @JsonProperty("voucher_order_status")
  private Integer voucherOrderStatus;

  /** 潮玩订单用户信息 */
  @JsonProperty("user_info")
  private UserInfo userInfo;

  /** 订单风控信息 */
  @JsonProperty("risk_info")
  private RiskInfo riskInfo;

  /** 是否为心智品订单 */
  @JsonProperty("is_mind_product_order")
  private Boolean mindProductOrder;

  /** 创建时间 秒级时间戳 */
  @JsonProperty("create_time")
  protected Integer createTime;

  /** 更新时间 秒级时间戳 */
  @JsonProperty("update_time")
  protected Integer updateTime;

  /**
   * 订单对应礼物单信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"presentNote", "presentGiverOpenid", "presentGiverUnionid"})
  @NoArgsConstructor
  public static class OrderPresentInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 礼物订单留言 */
    @JsonProperty("present_note")
    private String presentNote;

    /** 礼物订单赠送者openid */
    @JsonProperty("present_giver_openid")
    private String presentGiverOpenid;

    /** 礼物订单赠送者unionid */
    @JsonProperty("present_giver_unionid")
    private String presentGiverUnionid;

    /** 礼物订单ID */
    @JsonProperty("present_order_id_str")
    private String presentOrderIdStr;

    /** 礼物单类型 */
    @JsonProperty("present_send_type")
    private Integer presentSendType;

    /** 礼物单是否无需付款 */
    @JsonProperty("is_b2c_free_present")
    private Boolean b2cFreePresent;

    /** 收礼人补付的运费，单位为分 */
    @JsonProperty("extra_freight")
    private Integer extraFreight;
  }

  /**
   * 同城单信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class IntraCityOrderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 门店id */
    @JsonProperty("shop_id")
    private String shopId;

    /** 预计送达开始时间 */
    @JsonProperty("predict_arrive_start_time")
    private Long predictArriveStartTime;

    /** 预计送达结束时间 */
    @JsonProperty("predict_arrive_end_time")
    private Long predictArriveEndTime;

    /** 配送类型 */
    @JsonProperty("predict_arrive_time_type")
    private Integer predictArriveTimeType;
  }

  /**
   * 潮玩订单用户信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"headImgUrl", "nickname"})
  @NoArgsConstructor
  public static class UserInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 头像图片链接 */
    @JsonProperty("head_img_url")
    private String headImgUrl;

    /** 用户昵称 */
    @JsonProperty("nickname")
    private String nickname;
  }

  /**
   * 订单风控信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class RiskInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 订单风控信息列表 */
    @JsonProperty("risk_items")
    private List<RiskItem> riskItems;
  }

  /**
   * 订单风控条目.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class RiskItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 风险类型 */
    @JsonProperty("risk_type")
    private Integer riskType;

    /** 风险状态 */
    @JsonProperty("risk_status")
    private Integer riskStatus;

    /** 风险描述 */
    @JsonProperty("risk_desc")
    private String riskDesc;
  }
}
