package me.chanjar.weixin.cp.bean.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获取收款订单详情响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98054">获取收款订单详情</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpPaytoolOrderDetailResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("pay_order")
  private PayOrderDetail payOrder;

  public static WxCpTpPaytoolOrderDetailResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpPaytoolOrderDetailResult.class);
  }

  /**
   * 订单详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "channelOrderId")
  public static class PayOrderDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("create_time")
    private Long createTime;

    @SerializedName("custom_corpid")
    private String customCorpId;

    @SerializedName("buy_content")
    private String buyContent;

    @SerializedName("origin_price")
    private Long originPrice;

    @SerializedName("paid_price")
    private Long paidPrice;

    @SerializedName("order_status")
    private Integer orderStatus;

    @SerializedName("pay_from")
    private Integer payFrom;

    @SerializedName("order_from")
    private Integer orderFrom;

    @SerializedName("creator")
    private String creator;

    @SerializedName("pay_type")
    private Integer payType;

    @SerializedName("custom_corp_name")
    private String customCorpName;

    @SerializedName("pay_channel")
    private Integer payChannel;

    @SerializedName("channel_order_id")
    private String channelOrderId;

    @SerializedName("paid_time")
    private Long paidTime;

    @SerializedName("business_type")
    private Integer businessType;

    @SerializedName("income_type")
    private Integer incomeType;

    @SerializedName("income_time")
    private Long incomeTime;

    @SerializedName("income_amount")
    private Long incomeAmount;

    @SerializedName("product_list")
    private ProductList productList;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class ProductList implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("third_app")
    private ThirdApp thirdApp;

    @SerializedName("customized_app")
    private CustomizedApp customizedApp;

    @SerializedName("promotion_case")
    private PromotionCase promotionCase;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class ThirdApp implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_type")
    private Integer orderType;

    @SerializedName("buy_info_list")
    private List<BuyInfo> buyInfoList;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class CustomizedApp implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_type")
    private Integer orderType;

    @SerializedName("buy_info_list")
    private List<BuyInfo> buyInfoList;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class PromotionCase implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_type")
    private Integer orderType;

    @SerializedName("case_id")
    private String caseId;

    @SerializedName("promotion_edition_name")
    private String promotionEditionName;

    @SerializedName("duration_days")
    private Integer durationDays;

    @SerializedName("buy_info_list")
    private List<BuyInfo> buyInfoList;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class BuyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("suiteid")
    private String suiteId;

    @SerializedName("appid")
    private Integer appId;

    @SerializedName("edition_id")
    private String editionId;

    @SerializedName("user_count")
    private Integer userCount;

    @SerializedName("duration_days")
    private Integer durationDays;

    @SerializedName("origin_price")
    private Long originPrice;

    @SerializedName("paid_price")
    private Long paidPrice;

    @SerializedName("take_effect_date")
    private String takeEffectDate;
  }
}
