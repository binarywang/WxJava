package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 商户号进件请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bRegisterMerchantRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("id_doc_type_num")
  private Integer idDocTypeNum;

  @SerializedName("id_card_info")
  private IdCardInfo idCardInfo;

  @SerializedName("id_doc_info")
  private IdDocInfo idDocInfo;

  /** 必填。 */
  @SerializedName("account_info")
  private AccountInfo accountInfo;

  /** 必填。 */
  @SerializedName("contact_info")
  private ContactInfo contactInfo;

  /** 必填。 */
  @SerializedName("business_license")
  private BusinessLicense businessLicense;

  /** 必填。 */
  @SerializedName("merchant_shortname")
  private String merchantShortname;

  /** 必填，0 表示个体户，1 表示企业。 */
  @SerializedName("organization_type")
  private Integer organizationType;

  /** 是否忽略同主体，未设置时不传。 */
  @SerializedName("ignore_same_entity")
  private Boolean ignoreSameEntity;

  /** 是否启动轮询任务，未设置时不传。 */
  @SerializedName("launch_poll_task")
  private Boolean launchPollTask;

  /** 必填。 */
  @SerializedName("qualification")
  private Qualification qualification;

  @SerializedName("business_addition_desc")
  private String businessAdditionDesc;

  @SerializedName("business_addition_pics")
  private String businessAdditionPics;

  /** 必填。 */
  @SerializedName("open_type")
  private Integer openType;

  /** 必填。 */
  @SerializedName("ext_register_info")
  private ExtRegisterInfo extRegisterInfo;

  /** 必填。 */
  @SerializedName("client_ip")
  private String clientIp;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class IdCardInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填。 */
    @SerializedName("id_card_copy")
    private String idCardCopy;

    /** 必填。 */
    @SerializedName("id_card_national")
    private String idCardNational;

    /** 必填。 */
    @SerializedName("id_card_name")
    private String idCardName;

    /** 必填。 */
    @SerializedName("id_card_number")
    private String idCardNumber;

    /** 必填。 */
    @SerializedName("id_card_valid_time")
    private String idCardValidTime;

    /** 必填。 */
    @SerializedName("id_card_address")
    private String idCardAddress;

    /** 必填。 */
    @SerializedName("id_card_valid_time_begin")
    private String idCardValidTimeBegin;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class IdDocInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填。 */
    @SerializedName("id_doc_name")
    private String idDocName;

    /** 必填。 */
    @SerializedName("id_doc_number")
    private String idDocNumber;

    /** 必填。 */
    @SerializedName("id_doc_copy")
    private String idDocCopy;

    /** 必填。 */
    @SerializedName("doc_period_end")
    private String docPeriodEnd;

    /** 必填。 */
    @SerializedName("doc_period_begin")
    private String docPeriodBegin;

    /** 必填。 */
    @SerializedName("id_doc_address")
    private String idDocAddress;

    /** 必填。 */
    @SerializedName("id_doc_copy_back")
    private String idDocCopyBack;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AccountInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填。 */
    @SerializedName("bank_account_type")
    private String bankAccountType;

    /** 必填。 */
    @SerializedName("account_bank")
    private String accountBank;

    @SerializedName("account_name")
    private String accountName;

    /** 必填。 */
    @SerializedName("bank_address_code")
    private String bankAddressCode;

    @SerializedName("bank_branch_id")
    private String bankBranchId;

    /** 必填。 */
    @SerializedName("bank_name")
    private String bankName;

    /** 必填。 */
    @SerializedName("account_number")
    private String accountNumber;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ContactInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填。 */
    @SerializedName("contact_type")
    private String contactType;

    /** 必填。 */
    @SerializedName("contact_name")
    private String contactName;

    /** 必填。 */
    @SerializedName("contact_id_doc_type")
    private String contactIdDocType;

    /** 必填。 */
    @SerializedName("contact_id_card_number")
    private String contactIdCardNumber;

    /** 必填。 */
    @SerializedName("contact_id_doc_copy")
    private String contactIdDocCopy;

    /** 必填。 */
    @SerializedName("contact_id_doc_copy_back")
    private String contactIdDocCopyBack;

    /** 必填。 */
    @SerializedName("contact_id_doc_period_begin")
    private String contactIdDocPeriodBegin;

    /** 必填。 */
    @SerializedName("contact_id_doc_period_end")
    private String contactIdDocPeriodEnd;

    /** 必填。 */
    @SerializedName("business_authorization_letter")
    private String businessAuthorizationLetter;

    /** 必填。 */
    @SerializedName("mobile_phone")
    private String mobilePhone;

    /** 必填。 */
    @SerializedName("contact_email")
    private String contactEmail;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class BusinessLicense implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填。 */
    @SerializedName("business_license_copy")
    private String businessLicenseCopy;

    /** 必填。 */
    @SerializedName("business_license_number")
    private String businessLicenseNumber;

    /** 必填。 */
    @SerializedName("merchant_name")
    private String merchantName;

    /** 必填。 */
    @SerializedName("legal_person")
    private String legalPerson;

    @SerializedName("company_address")
    private String companyAddress;

    @SerializedName("business_time")
    private String businessTime;

    @SerializedName("cert_type")
    private String certType;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Qualification implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填。 */
    @SerializedName("qualification_type")
    private String qualificationType;

    /** 图片 ID 数组的 JSON 字符串。 */
    @SerializedName("qualifications")
    private String qualifications;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ExtRegisterInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填。 */
    @SerializedName("door_head_file_id")
    private String doorHeadFileId;

    /** 必填。 */
    @SerializedName("store_file_id")
    private String storeFileId;

    /** 必填。 */
    @SerializedName("online_pay_file_id")
    private String onlinePayFileId;

    /** 必填。 */
    @SerializedName("merchant_scale")
    private String merchantScale;

    @SerializedName("authorization_letter_file_id")
    private String authorizationLetterFileId;
  }
}
