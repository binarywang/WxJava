package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外子商户详情，联系人字段按微信实际返回值保留，请勿记录原文。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalMerchantDetail implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("sub_mchid")
  private String subMchId;

  @SerializedName("name")
  private String name;

  @SerializedName("shortname")
  private String shortname;

  @SerializedName("office_phone")
  private String officePhone;

  @SerializedName("merchant_country_code")
  private String merchantCountryCode;

  @SerializedName("business_category")
  private Integer businessCategory;

  @SerializedName("contact")
  private Contact contact;

  @SerializedName("merchant_type")
  private String merchantType;

  @SerializedName("registration_certificate_number")
  private String registrationCertificateNumber;

  @SerializedName("registration_certificate_date")
  private String registrationCertificateDate;

  @SerializedName("settlement_bank_number")
  private String settlementBankNumber;

  @SerializedName("business")
  private Business business;

  @SerializedName("director")
  private Person director;

  @SerializedName("principal")
  private Person principal;

  @SerializedName("h5_payment")
  private H5Payment h5Payment;

  @SerializedName("sub_merchant_state")
  private State subMerchantState;

  @SerializedName("attach")
  private String attach;

  @SerializedName("merchant_introduction")
  private String merchantIntroduction;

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
  public static class H5Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("audit_reject_detail")
    private String auditRejectDetail;

    @SerializedName("h5_authorization_state")
    private String h5AuthorizationState;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class State implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("sub_merchant_status")
    private String subMerchantStatus;

    @SerializedName("application_status")
    private String applicationStatus;

    @SerializedName("application_reject_detail")
    private List<Rejection> applicationRejectDetail;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Rejection implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("field")
    private String field;

    @SerializedName("reason")
    private String reason;
  }
}
