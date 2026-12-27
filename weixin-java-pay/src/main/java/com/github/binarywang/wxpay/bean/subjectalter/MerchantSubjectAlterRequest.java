package com.github.binarywang.wxpay.bean.subjectalter;

import com.github.binarywang.wxpay.v3.SpecEncrypt;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 商户主体资料变更申请，按变更范围和主体类型填写相应资料。 */
@Getter
@Setter
@Accessors(chain = true)
public class MerchantSubjectAlterRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 服务商进件的特约商户号或二级商户号，必填。 */
  @SerializedName("merchant_code")
  private String merchantCode;

  /** 业务申请编号，必填，驳回重试时沿用原编号。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /** 变更范围，默认修改全部主体资料。 */
  @SerializedName("alter_scope")
  private String alterScope;

  /** 主体类型。 */
  @SerializedName("organization_type")
  private String organizationType;

  /** 是否金融机构。 */
  @SerializedName("finance_institution")
  private Boolean financeInstitution;

  /** 营业执照。 */
  @SerializedName("business_license_info")
  private BusinessLicenseInfo businessLicenseInfo;

  /** 登记证书。 */
  @SerializedName("certificate_info")
  private CertificateInfo certificateInfo;

  /** 金融机构许可证信息。 */
  @SerializedName("finance_institution_info")
  private FinanceInstitutionInfo financeInstitutionInfo;

  /** 法人或经办人证件信息。 */
  @SpecEncrypt
  @SerializedName("legal_person_info")
  private LegalPersonInfo legalPersonInfo;

  /** 受益人信息列表。 */
  @SpecEncrypt
  @SerializedName("ubo_info_list")
  private List<UboInfo> uboInfoList;

  /** 补充材料。 */
  @SerializedName("addition")
  private Addition addition;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class BusinessLicenseInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("license_number")
    private String licenseNumber;

    @SerializedName("license_copy")
    private String licenseCopy;

    @SerializedName("merchant_name")
    private String merchantName;

    @SerializedName("legal_person")
    private String legalPerson;

    @SerializedName("company_address")
    private String companyAddress;

    @SerializedName("license_period_begin")
    private String licensePeriodBegin;

    @SerializedName("license_period_end")
    private String licensePeriodEnd;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CertificateInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("cert_type")
    private String certType;

    @SerializedName("cert_number")
    private String certNumber;

    @SerializedName("cert_copy")
    private String certCopy;

    @SerializedName("merchant_name")
    private String merchantName;

    @SerializedName("legal_person")
    private String legalPerson;

    @SerializedName("company_address")
    private String companyAddress;

    @SerializedName("cert_period_begin")
    private String certPeriodBegin;

    @SerializedName("cert_period_end")
    private String certPeriodEnd;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class FinanceInstitutionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("finance_type")
    private String financeType;

    @SerializedName("finance_license_pics")
    private List<String> financeLicensePics;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class LegalPersonInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("id_holder_type")
    private String idHolderType;

    @SerializedName("id_doc_type")
    private String idDocType;

    @SerializedName("authorize_letter_copy")
    private String authorizeLetterCopy;

    @SerializedName("card_front")
    private String cardFront;

    @SerializedName("card_back")
    private String cardBack;

    /** 证件姓名明文。 */
    @SpecEncrypt
    @SerializedName("card_name")
    private String cardName;

    /** 证件号码明文。 */
    @SpecEncrypt
    @SerializedName("card_number")
    private String cardNumber;

    /** 证件居住地址明文。 */
    @SpecEncrypt
    @SerializedName("card_address")
    private String cardAddress;

    @SerializedName("card_period_begin")
    private String cardPeriodBegin;

    @SerializedName("card_period_end")
    private String cardPeriodEnd;

    @SerializedName("as_ubo")
    private Boolean asUbo;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class UboInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("id_doc_type")
    private String idDocType;

    @SerializedName("card_front")
    private String cardFront;

    @SerializedName("card_back")
    private String cardBack;

    /** 证件姓名明文。 */
    @SpecEncrypt
    @SerializedName("card_name")
    private String cardName;

    /** 证件号码明文。 */
    @SpecEncrypt
    @SerializedName("card_number")
    private String cardNumber;

    /** 证件居住地址明文。 */
    @SpecEncrypt
    @SerializedName("card_address")
    private String cardAddress;

    @SerializedName("card_period_begin")
    private String cardPeriodBegin;

    @SerializedName("card_period_end")
    private String cardPeriodEnd;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Addition implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("bank_openaccount_license")
    private List<String> bankOpenaccountLicense;

    @SerializedName("openaccount_approval")
    private List<String> openaccountApproval;

    @SerializedName("legal_other_prove")
    private List<String> legalOtherProve;

    @SerializedName("agency_prove")
    private List<String> agencyProve;

    @SerializedName("ubo_prove")
    private List<String> uboProve;
  }
}
