package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 会员卡模板可配置字段。修改时空值不发送，布尔值false会显式提交。 */
@Getter
@Setter
@Accessors(chain = true)
public class MembershipTemplateConfig implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("brand_id")
  private String brandId;

  /** 创建必填，最多10个字符。 */
  @SerializedName("card_title")
  private String cardTitle;

  /** RGB十六进制颜色。 */
  @SerializedName("card_color")
  private String cardColor;

  /** 通过微信支付营销图片上传接口获得。 */
  @SerializedName("card_picture_url")
  private String cardPictureUrl;

  /** 会员码展示类型为JUMP_MINI_PROGRAM时使用。 */
  @SerializedName("code_jump_information")
  private Jump codeJumpInformation;

  /** 主动入会所需的会员权益。 */
  @SerializedName("benefits")
  private String benefits;

  /** 主动入会所需的开卡回调地址。 */
  @SerializedName("notify_url")
  private String notifyUrl;

  @SerializedName("need_pinned")
  private Boolean needPinned;

  @SerializedName("need_display_level")
  private Boolean needDisplayLevel;

  /** 开启等级展示时须配置初始等级。 */
  @SerializedName("init_level")
  private String initLevel;

  @SerializedName("service_phone")
  private String servicePhone;

  /** 主动入会所需的协议正文。 */
  @SerializedName("legal_agreement")
  private String legalAgreement;

  @SerializedName("valid_date_information")
  private MembershipValidity validDateInformation;

  /** 创建必填，指定会员中心的跳转信息。 */
  @SerializedName("member_information")
  private Jump memberInformation;

  @SerializedName("points_information")
  private Jump pointsInformation;

  @SerializedName("balance_information")
  private Jump balanceInformation;

  @SerializedName("purchase_information")
  private Purchase purchaseInformation;

  @SerializedName("user_information")
  private Form userInformation;

  /** 创建时默认true，修改时不传保持原值。 */
  @SerializedName("support_user_active_join")
  private Boolean supportUserActiveJoin;

  /** 付费会员标记，独立于卡类型和价格。 */
  @SerializedName("purchase_membership")
  private Boolean purchaseMembership;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Jump implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("jump_appid")
    private String jumpAppid;

    @SerializedName("jump_path")
    private String jumpPath;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Purchase implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 付费会员价格，单位为分。 */
    @SerializedName("price")
    private Long price;

    @SerializedName("jump_appid")
    private String jumpAppid;

    @SerializedName("jump_path")
    private String jumpPath;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Form implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 平台开卡字段名。 */
    @SerializedName("common_field_list")
    private List<String> commonFieldList;

    /** 最多一项。 */
    @SerializedName("custom_field_list")
    private List<CustomField> customFieldList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CustomField implements Serializable {
    private static final long serialVersionUID = 1L;

    /** CHECK_BOX或RADIO。 */
    @SerializedName("type")
    private String type;

    @SerializedName("name")
    private String name;

    /** 最多10项，每项最多8个字符。 */
    @SerializedName("values")
    private List<String> values;
  }
}
