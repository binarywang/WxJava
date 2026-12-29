package com.github.binarywang.wxpay.bean.ecommerce;

import com.github.binarywang.wxpay.v3.SpecEncrypt;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 平台收付通已注销商户可用余额提现 - 申请提现请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4012488950">已注销商户可用余额提现</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"payeeInfo"})
public class RiskWithdrawApplyRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 二级商户号，必填，长度不超过32
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 二级商户号的出款子账户类型，必填（BASIC_ACCOUNT / OPERATE_ACCOUNT / MARGIN_ACCOUNT）
   */
  @SerializedName("out_account_type")
  private String outAccountType;

  /**
   * 提现金额（单位：分），必填
   */
  @SerializedName("amount")
  private Long amount;

  /**
   * 商户提现申请单号，必填，仅字母数字，长度不超过32
   */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /**
   * 收款对象类型，必填（CONTRIBUTION_MERCHANT / SERVICE_PROVIDER_MERCHANT / OTHER_MERCHANT / INDIVIDUAL）
   */
  @SerializedName("payee_type")
  private String payeeType;

  /**
   * 收款对象对应的商户号，选填（当收款对象不为 INDIVIDUAL 时必填），长度不超过32
   */
  @SerializedName("payee_mchid")
  private String payeeMchid;

  /**
   * 收款账号信息，必填（内含敏感加密字段）
   */
  @SpecEncrypt
  @SerializedName("payee_info")
  private PayeeInfo payeeInfo;

  /**
   * 付款申请证明材料，选填
   */
  @SerializedName("proof_media_list")
  private ProofMediaList proofMediaList;

  /**
   * 补充材料，选填
   */
  @SerializedName("additional_materials")
  private AdditionalMaterials additionalMaterials;

  /**
   * 备注，选填，长度不超过1024
   */
  @SerializedName("remark")
  private String remark;

  /**
   * 收款账号信息.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  @ToString(exclude = {"bankAccountInfo", "identityInfo"})
  public static class PayeeInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 账户类型，必填（ACCOUNT_TYPE_CORPORATE / ACCOUNT_TYPE_PERSONAL）
     */
    @SerializedName("account_type")
    private String accountType;

    /**
     * 银行账户信息，必填
     */
    @SpecEncrypt
    @SerializedName("bank_account_info")
    private BankAccountInfo bankAccountInfo;

    /**
     * 收款人账号对应的证件信息，选填（付款到对私银行卡时必填）
     */
    @SpecEncrypt
    @SerializedName("identity_info")
    private IdentityInfo identityInfo;
  }

  /**
   * 银行账户信息.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  @ToString(exclude = {"accountName", "accountNumber"})
  public static class BankAccountInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 开户名称（需使用微信支付公钥或平台证书加密），必填
     */
    @SpecEncrypt
    @SerializedName("account_name")
    private String accountName;

    /**
     * 开户银行，必填，长度不超过128
     */
    @SerializedName("account_bank")
    private String accountBank;

    /**
     * 开户银行联行号，选填，长度不超过128
     */
    @SerializedName("bank_branch_id")
    private String bankBranchId;

    /**
     * 开户银行全称（含支行），选填，长度不超过128
     */
    @SerializedName("bank_name")
    private String bankName;

    /**
     * 银行账号（需使用微信支付公钥或平台证书加密），必填
     */
    @SpecEncrypt
    @SerializedName("account_number")
    private String accountNumber;
  }

  /**
   * 收款人证件信息.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  @ToString(exclude = {"identificationName", "identificationNo"})
  public static class IdentityInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 证件类型（IDENTIFICATION_TYPE_IDCARD 等）
     */
    @SerializedName("id_doc_type")
    private String idDocType;

    /**
     * 证件姓名（需使用微信支付公钥或平台证书加密）
     */
    @SpecEncrypt
    @SerializedName("identification_name")
    private String identificationName;

    /**
     * 证件号码（需使用微信支付公钥或平台证书加密）
     */
    @SpecEncrypt
    @SerializedName("identification_no")
    private String identificationNo;
  }

  /**
   * 付款申请证明材料包装对象.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class ProofMediaList implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 申请证明材料列表
     */
    @SerializedName("proof_payee_media")
    private List<ProofPayeeMedia> proofPayeeMedia;
  }

  /**
   * 申请证明材料项.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class ProofPayeeMedia implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 申请证明材料类型，必填
     */
    @SerializedName("proof_media_type")
    private String proofMediaType;

    /**
     * 证明材料照片 MediaID，必填，长度不超过1024
     */
    @SerializedName("proof_media")
    private String proofMedia;
  }

  /**
   * 补充材料包装对象.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class AdditionalMaterials implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 补充材料照片 MediaID 列表，最多10张
     */
    @SerializedName("additional_media")
    private List<String> additionalMedia;
  }
}
