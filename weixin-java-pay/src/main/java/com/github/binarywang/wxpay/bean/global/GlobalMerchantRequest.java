package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外子商户进件资料，联系人信息传明文，由 SDK 在请求副本中加密。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalMerchantRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 机构应用ID，默认取配置。 */
  @SerializedName("sp_appid")
  private String spAppId;

  /** 机构商户号，默认取配置。 */
  @SerializedName("sp_mchid")
  private String spMchId;

  /** 商户全称。 */
  @SerializedName("name")
  private String name;

  /** 子商户简称。 */
  @SerializedName("shortname")
  private String shortname;

  @SerializedName("office_phone")
  private String officePhone;

  @SerializedName("contact")
  private Contact contact;

  @SerializedName("business_category")
  private Integer businessCategory;

  @SerializedName("channel_id")
  private String channelId;

  /** 注册国家或地区代码，保留前导零。 */
  @SerializedName("merchant_country_code")
  private String merchantCountryCode;

  /** ENTERPRISE或INDIVIDUAL。 */
  @SerializedName("merchant_type")
  private String merchantType;

  @SerializedName("registration_certificate_number")
  private String registrationCertificateNumber;

  /** 过期日期、PERMANENT或N/A。 */
  @SerializedName("registration_certificate_date")
  private String registrationCertificateDate;

  /** 注册文件图片的media_id。 */
  @SerializedName("registration_certificate_copy")
  private String registrationCertificateCopy;

  @SerializedName("settlement_bank_number")
  private String settlementBankNumber;

  @SerializedName("business")
  private Business business;

  /** 企业进件必填。 */
  @SerializedName("director")
  private Person director;

  /** 个体进件必填。 */
  @SerializedName("principal")
  private Person principal;

  @SerializedName("apply_h5_payment")
  private Boolean applyH5Payment;

  @SerializedName("h5_payment_apply_info")
  private H5PaymentApplyInfo h5PaymentApplyInfo;

  /** 进件附加信息。 */
  @SerializedName("attach")
  private String attach;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Contact implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;

    @SerializedName("phone")
    private String phone;

    @SerializedName("email")
    private String email;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Business implements Serializable {
    private static final long serialVersionUID = 1L;

    /** ONLINE、OFFLINE或BOTH。 */
    @SerializedName("business_type")
    private String businessType;

    @SerializedName("app_download")
    private String appDownload;

    @SerializedName("website")
    private String website;

    @SerializedName("office_account")
    private String officeAccount;

    @SerializedName("mini_program")
    private String miniProgram;

    @SerializedName("store_address")
    private String storeAddress;

    /** 门店照片的media_id列表，提供时至少三张。 */
    @SerializedName("store_photos")
    private List<String> storePhotos;

    /** 商户行业编码。 */
    @SerializedName("mcc")
    private String mcc;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;

    @SerializedName("number")
    private String number;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class H5PaymentApplyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 申请H5时必填。 */
    @SerializedName("website_url")
    private String websiteUrl;

    @SerializedName("domains")
    private List<String> domains;
  }

  /** 仅用于修改，驳回后重新提交时须填写主营业务。 */
  @SerializedName("merchant_introduction")
  private String merchantIntroduction;
}
