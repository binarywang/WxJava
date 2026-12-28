package com.github.binarywang.wxpay.bean.paygift;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 支付有礼活动高级设置。 */
@Getter
@Setter
@Accessors(chain = true)
public class PayGiftAdvancedSetting implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("delivery_user_category")
  private String deliveryUserCategory;

  @SerializedName("merchant_member_appid")
  private String merchantMemberAppid;

  @SerializedName("payment_mode")
  private PaymentMode paymentMode;

  @SerializedName("payment_method_information")
  private PaymentMethodInformation paymentMethodInformation;

  @SerializedName("goods_tags")
  private List<String> goodsTags;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class PaymentMode implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("payment_scene_list")
    private List<String> paymentSceneList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class PaymentMethodInformation implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("payment_method")
    private String paymentMethod;

    @SerializedName("bank_abbreviation")
    private String bankAbbreviation;
  }
}
