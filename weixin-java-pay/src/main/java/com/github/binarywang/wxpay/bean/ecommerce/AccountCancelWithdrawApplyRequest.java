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
 * 平台收付通二级商户注销提现 - 提交注销申请请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4013892756">提交注销申请</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"payeeInfo"})
public class AccountCancelWithdrawApplyRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 申请注销的二级商户号，必填，长度不超过32
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 商户注销申请单号，必填，仅包含大小写字母与数字，长度不超过32
   */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /**
   * 是否提取资金，选填（NOT_APPLY_WITHDRAW / APPLY_WITHDRAW）
   */
  @SerializedName("withdraw")
  private String withdraw;

  /**
   * 收款账号信息，选填（涉及提现时传入，内含敏感加密字段）
   */
  @SpecEncrypt
  @SerializedName("payee_info")
  private PayeeInfo payeeInfo;

  /**
   * 付款申请材料列表，选填
   */
  @SerializedName("proof_medias")
  private List<ProofMedia> proofMedias;

  /**
   * 其他补充材料 MediaID 列表，选填，最多10张
   */
  @SerializedName("additional_materials")
  private List<String> additionalMaterials;

  /**
   * 付款申请备注，选填，长度不超过32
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
    @SerializedName("bank_branch_name")
    private String bankBranchName;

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
     * 证件类型（IDENTIFICATION_TYPE_ID_CARD 等）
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
   * 付款申请材料.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class ProofMedia implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 付款申请材料类型，必填（WITHDRAWAL_APPLICATION）
     */
    @SerializedName("proof_media_type")
    private String proofMediaType;

    /**
     * 证明材料照片 MediaID，必填，长度不超过1024
     */
    @SerializedName("proof_media")
    private String proofMedia;
  }
}
