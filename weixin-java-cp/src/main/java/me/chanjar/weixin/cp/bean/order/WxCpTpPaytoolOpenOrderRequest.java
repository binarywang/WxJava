package me.chanjar.weixin.cp.bean.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 收银台创建收款订单请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98045">创建收款订单</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"bankReceiptMediaId", "nonceStr", "sig"})
@Accessors(chain = true)
public class WxCpTpPaytoolOpenOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("business_type")
  private Integer businessType;

  @SerializedName("custom_corpid")
  private String customCorpId;

  @SerializedName("pay_type")
  private Integer payType;

  @SerializedName("bank_receipt_media_id")
  private String bankReceiptMediaId;

  @SerializedName("creator")
  private String creator;

  @SerializedName("product_list")
  private ProductList productList;

  @SerializedName("nonce_str")
  private String nonceStr;

  @SerializedName("ts")
  private Long ts;

  @SerializedName("sig")
  private String sig;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 购买商品集合.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class ProductList implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("third_app")
    private ThirdApp thirdApp;

    @SerializedName("customized_app")
    private CustomizedApp customizedApp;

    @SerializedName("promotion_case")
    private PromotionCase promotionCase;
  }

  /**
   * 普通第三方应用购买详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class ThirdApp implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_type")
    private Integer orderType;

    @SerializedName("buy_info_list")
    private List<ThirdAppBuyInfo> buyInfoList;

    @SerializedName("notify_custom_corp")
    private Integer notifyCustomCorp;
  }

  /**
   * 普通第三方应用购买项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class ThirdAppBuyInfo implements Serializable {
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

    @SerializedName("take_effect_date")
    private String takeEffectDate;

    @SerializedName("discount_info")
    private DiscountInfo discountInfo;
  }

  /**
   * 优惠信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class DiscountInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("discount_type")
    private Integer discountType;

    @SerializedName("discount_amount")
    private Integer discountAmount;

    @SerializedName("discount_ratio")
    private Integer discountRatio;

    @SerializedName("discount_remarks")
    private String discountRemarks;
  }

  /**
   * 代开发应用购买详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class CustomizedApp implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_type")
    private Integer orderType;

    @SerializedName("buy_info_list")
    private List<CustomizedAppBuyInfo> buyInfoList;

    @SerializedName("notify_custom_corp")
    private Integer notifyCustomCorp;
  }

  /**
   * 代开发应用购买项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class CustomizedAppBuyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("suiteid")
    private String suiteId;

    @SerializedName("user_count")
    private Integer userCount;

    @SerializedName("duration_days")
    private Integer durationDays;

    @SerializedName("take_effect_date")
    private String takeEffectDate;

    @SerializedName("total_price")
    private Integer totalPrice;
  }

  /**
   * 行业解决方案购买详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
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

    @SerializedName("take_effect_date")
    private String takeEffectDate;

    @SerializedName("buy_info_list")
    private List<PromotionCaseBuyInfo> buyInfoList;

    @SerializedName("notify_custom_corp")
    private Integer notifyCustomCorp;
  }

  /**
   * 行业解决方案购买应用项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class PromotionCaseBuyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("suiteid")
    private String suiteId;

    @SerializedName("appid")
    private Integer appId;

    @SerializedName("user_count")
    private Integer userCount;
  }
}
