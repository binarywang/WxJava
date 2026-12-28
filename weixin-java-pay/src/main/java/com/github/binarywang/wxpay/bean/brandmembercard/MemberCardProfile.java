package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 用户会员卡资料，SDK接口收发使用明文，请勿记录敏感信息。 */
@Getter
@Setter
@Accessors(chain = true)
public class MemberCardProfile implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("card_id")
  private String cardId;

  @SerializedName("openid")
  private String openId;

  @SerializedName("card_color")
  private String cardColor;

  @SerializedName("card_picture_url")
  private String cardPictureUrl;

  /** 手机号。 */
  @SerializedName("phone_number")
  private String phoneNumber;

  @SerializedName("level")
  private String level;

  @SerializedName("valid_date_information")
  private MembershipValidity validDateInformation;

  @SerializedName("user_information")
  private UserInformation userInformation;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class UserInformation implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("common_field_list")
    private List<CommonField> commonFieldList;

    @SerializedName("custom_field_list")
    private List<CustomField> customFieldList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CommonField implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;

    /** 用户填写的个人信息。 */
    @SerializedName("value")
    private String value;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CustomField implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;

    /** 用户选择的选项，单项最多8个字符。 */
    @SerializedName("user_chosen_values")
    private List<String> userChosenValues;
  }
}
