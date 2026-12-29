package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 提交创建对外收款账户申请单请求参数。
 * <p>
 * 包含主体资料、法人及受益人证件信息、超级管理员、结算账户、经营场景等敏感信息，请勿直接打印日志。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayApplyMchRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 业务申请编号，长度限制为1~32个字符。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /** 主体类型：0-企业，1-个体，2-社会团体组织，3-事业单位。 */
  @SerializedName("organization_type")
  private Integer organizationType;

  /** 营业执照/登记证书信息。 */
  @SerializedName("business_license_info")
  private BusinessLicenseInfo businessLicenseInfo;

  /** 金融机构许可证信息，主体是金融机构时必填。 */
  @SerializedName("finance_institution_info")
  private FinanceInstitutionInfo financeInstitutionInfo;

  /** 商户简称，UTF-8格式，最多21个汉字长度。 */
  @SerializedName("merchant_short_name")
  private String merchantShortName;

  /** 经营者/法人证件信息。 */
  @SerializedName("id_card_info")
  private IdCardInfo idCardInfo;

  /** 经营者/法人是否为受益人（主体类型为企业时填写）。 */
  @SerializedName("owner")
  private Boolean owner;

  /** 受益人证件信息，主体类型为企业且经营者/法人不为受益人时填写。 */
  @SerializedName("ubo_info")
  private IdCardInfo uboInfo;

  /** 超级管理员信息。 */
  @SerializedName("contact_info")
  private ContactInfo contactInfo;

  /** 结算账户信息。 */
  @SerializedName("account_info")
  private AccountInfo accountInfo;

  /** 经营场景证明。 */
  @SerializedName("sales_scene_info")
  private SalesSceneInfo salesSceneInfo;

  /** 经营范围，取值1~31。 */
  @SerializedName("business_id")
  private Integer businessId;

  /** 特殊资质图片ID列表，最多5张。 */
  @SerializedName("qualifications")
  private MediaIdList qualifications;

  /** 补充材料图片ID列表，最多5张。 */
  @SerializedName("business_addition_pics")
  private MediaIdList businessAdditionPics;

  /** 提现人员成员UserID，须实名认证且与超级管理员为同一人。 */
  @SerializedName("userid")
  private String userId;

  /** 营业执照/登记证书信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class BusinessLicenseInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 证书类型（主体为社会团体组织时填写）。 */
    @SerializedName("cert_type")
    private Integer certType;

    /** 营业执照/登记证书扫描件图片ID。 */
    @SerializedName("business_license_copy_open_wx_pay_media_id")
    private String businessLicenseCopyOpenWxPayMediaId;

    /** 营业执照注册号/统一社会信用代码。 */
    @SerializedName("business_license_number")
    private String businessLicenseNumber;

    /** 商户名称。 */
    @SerializedName("merchant_name")
    private String merchantName;

    /** 经营者/法定代表人姓名。 */
    @SerializedName("legal_person")
    private String legalPerson;

    /** 注册地址。 */
    @SerializedName("company_address")
    private String companyAddress;

    /** 营业期限开始时间（YYYY-MM-DD）。 */
    @SerializedName("business_time_begin_time")
    private String businessTimeBeginTime;

    /** 营业期限结束时间（YYYY-MM-DD或“长期”）。 */
    @SerializedName("business_time_end_time")
    private String businessTimeEndTime;
  }

  /** 金融机构许可证信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class FinanceInstitutionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 金融机构类型：BANK_AGENT、PAYMENT_AGENT、INSURANCE、TRADE_AND_SETTLE、OTHER。 */
    @SerializedName("finance_type")
    private String financeType;

    /** 金融机构许可证图片ID列表，最多5张。 */
    @SerializedName("finance_license_pics_open_wx_pay_media_id")
    private List<String> financeLicensePicsOpenWxPayMediaId;
  }

  /** 证件信息（适用于法人、受益人及超级管理员）。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class IdCardInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 身份证人像面/证件正面照片图片ID。 */
    @SerializedName("id_card_copy_open_wx_pay_media_id")
    private String idCardCopyOpenWxPayMediaId;

    /** 身份证国徽面/证件反面照片图片ID。 */
    @SerializedName("id_card_national_open_wx_pay_media_id")
    private String idCardNationalOpenWxPayMediaId;

    /** 证件姓名。 */
    @SerializedName("id_card_name")
    private String idCardName;

    /** 证件号码。 */
    @SerializedName("id_card_number")
    private String idCardNumber;

    /** 证件居住地址。 */
    @SerializedName("id_card_address")
    private String idCardAddress;

    /** 证件开始时间（YYYY-MM-DD）。 */
    @SerializedName("id_card_valid_time_begin")
    private String idCardValidTimeBegin;

    /** 证件结束时间（YYYY-MM-DD或“长期”）。 */
    @SerializedName("id_card_valid_time")
    private String idCardValidTime;

    /** 证件类型（0~8）。 */
    @SerializedName("id_doc_type")
    private Integer idDocType;
  }

  /** 超级管理员信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ContactInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 超级管理员类型："65"-经营者/法人，"66"-经办人。 */
    @SerializedName("contact_type")
    private String contactType;

    /** 超级管理员证件信息。 */
    @SerializedName("contact_info")
    private IdCardInfo contactInfo;

    /** 业务办理授权函图片ID（经办人时上传）。 */
    @SerializedName("business_authorization_letter_open_wx_pay_media_id")
    private String businessAuthorizationLetterOpenWxPayMediaId;

    /** 超级管理员手机。 */
    @SerializedName("mobile_phone")
    private String mobilePhone;

    /** 超级管理员邮箱。 */
    @SerializedName("contact_email")
    private String contactEmail;
  }

  /** 结算账户信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AccountInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 账户类型：74-对公账户，75-对私账户（个体时必填）。 */
    @SerializedName("bank_account_type")
    private Integer bankAccountType;

    /** 开户银行。 */
    @SerializedName("account_bank")
    private String accountBank;

    /** 开户名称。 */
    @SerializedName("account_name")
    private String accountName;

    /** 开户银行省市编码。 */
    @SerializedName("bank_address_code")
    private String bankAddressCode;

    /** 开户银行全称（含支行）。 */
    @SerializedName("bank_name")
    private String bankName;

    /** 银行账号。 */
    @SerializedName("account_number")
    private String accountNumber;

    /** 银行卡补充资料（社会组织团体、事业单位时填写）。 */
    @SerializedName("bank_card_supplement")
    private BankCardSupplement bankCardSupplement;
  }

  /** 银行卡补充资料。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class BankCardSupplement implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 结算证明图片ID。 */
    @SerializedName("settlement_certificate_open_wx_pay_media_id")
    private String settlementCertificateOpenWxPayMediaId;

    /** 关系证明图片ID。 */
    @SerializedName("relationship_certificate_open_wx_pay_media_id")
    private String relationshipCertificateOpenWxPayMediaId;

    /** 其他关系证明图片ID列表，最多3张。 */
    @SerializedName("other_certificate_open_wx_pay_media_id")
    private List<String> otherCertificateOpenWxPayMediaId;
  }

  /** 经营场景证明。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class SalesSceneInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 经营场景：1-线下门店，2-线上店铺。 */
    @SerializedName("type")
    private Integer type;

    /** 线上店铺信息-商城地址，最长1024字节。 */
    @SerializedName("store_url")
    private String storeUrl;

    /** 线上店铺信息-商城二维码图片ID。 */
    @SerializedName("store_pic_open_wx_pay_media_id")
    private String storePicOpenWxPayMediaId;

    /** 线下场所省市区编码，6位数字。 */
    @SerializedName("address_code")
    private String addressCode;

    /** 线下场所详细地址。 */
    @SerializedName("offline_address")
    private String offlineAddress;

    /** 线下场所外部照片（门头照片）图片ID。 */
    @SerializedName("entrance_pic_open_wx_pay_media_id")
    private String entrancePicOpenWxPayMediaId;

    /** 线下场所内部照片图片ID。 */
    @SerializedName("indoor_pic_open_wx_pay_media_id")
    private String indoorPicOpenWxPayMediaId;
  }

  /** 图片ID集合包装对象。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class MediaIdList implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 图片ID列表。 */
    @SerializedName("id")
    private List<String> id;
  }
}
