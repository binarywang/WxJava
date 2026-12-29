package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/**
 * 查询对外收款账户申请单状态返回结果。
 * <p>
 * 包含签约链接、法人验证链接、二级商户号及汇款账户验证信息等敏感字段，请勿直接打印日志。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayApplymentStatus extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 申请单的具体状态。 */
  @SerializedName("status")
  private Status status;

  /** 申请单当前所处阶段：0-初始状态，1-申请中，2-绑定成功，3-已撤销申请，4-绑定失败，5-未申请，6-待法人验证。 */
  @SerializedName("apply_state")
  private Integer applyState;

  /** 当前签约阶段：0-不可签约，1-未签约，2-已签约。 */
  @SerializedName("real_sign_state")
  private Integer realSignState;

  /** 驳回理由。 */
  @SerializedName("reject_reason")
  private String rejectReason;

  /** 申请单具体状态详情。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Status implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 申请状态枚举：CHECKING（资料校验中）、ACCOUNT_NEED_VERIFY（待账户验证）、AUDITING（审核中）、
     * REJECTED（已驳回）、NEED_SIGN（待签约）、FINISH（完成）、FROZEN（已冻结）、CANCELED（已作废）。
     */
    @SerializedName("applyment_state")
    private String applymentState;

    /** 申请状态描述。 */
    @SerializedName("applyment_state_desc")
    private String applymentStateDesc;

    /** 签约状态：UNSIGNED（未签约）、SIGNED（已签约）、NOT_SIGNABLE（不可签约）。 */
    @SerializedName("sign_state")
    private String signState;

    /** 签约链接（永久有效），超级管理员使用已实名认证的微信扫码打开完成签约。 */
    @SerializedName("sign_url")
    private String signUrl;

    /** 电商平台二级商户号（申请状态为NEED_SIGN或FINISH时返回）。 */
    @SerializedName("sub_mchid")
    private String subMchid;

    /** 驳回原因详情（申请状态为REJECTED或FROZEN时返回）。 */
    @SerializedName("audit_detail")
    private List<AuditDetail> auditDetail;

    /** 汇款账户验证信息（real_sign_state为2且applyment_state为ACCOUNT_NEED_VERIFY时返回）。 */
    @SerializedName("account_validation")
    private AccountValidation accountValidation;

    /** 法人验证链接（real_sign_state为2且applyment_state为ACCOUNT_NEED_VERIFY且法人证件号匹配时返回）。 */
    @SerializedName("legal_validation_url")
    private String legalValidationUrl;
  }

  /** 驳回原因详情条目。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AuditDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 提交申请单的资料项名称。 */
    @SerializedName("param_name")
    private String paramName;

    /** 提交资料项被驳回原因。 */
    @SerializedName("reject_reason")
    private String rejectReason;
  }

  /** 汇款账户验证信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AccountValidation implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 付款户名。 */
    @SerializedName("account_name")
    private String accountName;

    /** 付款卡号（结算账户为对私时返回）。 */
    @SerializedName("account_no")
    private String accountNo;

    /** 需要汇款的金额，单位为分。 */
    @SerializedName("pay_amount")
    private Integer payAmount;

    /** 收款卡号。 */
    @SerializedName("destination_account_number")
    private String destinationAccountNumber;

    /** 收款户名。 */
    @SerializedName("destination_account_name")
    private String destinationAccountName;

    /** 收款账户开户银行名称。 */
    @SerializedName("destination_account_bank")
    private String destinationAccountBank;

    /** 收款账户省市信息。 */
    @SerializedName("city")
    private String city;

    /** 商户汇款时需填写的备注信息。 */
    @SerializedName("remark")
    private String remark;

    /** 汇款截止时间。 */
    @SerializedName("deadline")
    private String deadline;
  }
}
