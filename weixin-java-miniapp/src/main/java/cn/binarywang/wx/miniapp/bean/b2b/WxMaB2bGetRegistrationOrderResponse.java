package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 查询商户号开通状态响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bGetRegistrationOrderResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("list")
  private List<Item> list;

  @SerializedName("total")
  private Integer total;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("status")
    private Integer status;

    @SerializedName("inner_resp")
    private InnerResp innerResp;

    @SerializedName("wqf_register_statement")
    private WqfRegisterStatement wqfRegisterStatement;

    @SerializedName("wx_pay_rate")
    private Integer wxPayRate;

    @SerializedName("wqf_certified_rate")
    private Integer wqfCertifiedRate;

    @SerializedName("bind_scene_status")
    private Integer bindSceneStatus;

    @Getter
    @Setter
    @Accessors(chain = true)
    public static class InnerResp implements Serializable {
      private static final long serialVersionUID = 1L;

      @SerializedName("sub_merchant_registration_status")
      private SubMerchantRegistrationStatus subMerchantRegistrationStatus;

      @Getter
      @Setter
      @Accessors(chain = true)
      public static class SubMerchantRegistrationStatus implements Serializable {
        private static final long serialVersionUID = 1L;

        @SerializedName("applyment_state")
        private String applymentState;

        @SerializedName("applyment_state_desc")
        private String applymentStateDesc;

        @SerializedName("sign_state")
        private String signState;

        @SerializedName("sign_url")
        private String signUrl;

        @SerializedName("sub_mchid")
        private String subMchid;

        @SerializedName("account_validation")
        private AccountValidation accountValidation;

        @SerializedName("audit_detail")
        private List<AuditDetail> auditDetail;

        @SerializedName("legal_validation_url")
        private String legalValidationUrl;

        @Getter
        @Setter
        @Accessors(chain = true)
        public static class AccountValidation implements Serializable {
          private static final long serialVersionUID = 1L;

          @SerializedName("account_name")
          private String accountName;

          @SerializedName("account_no")
          private String accountNo;

          /** 单位为分。 */
          @SerializedName("pay_amount")
          private Long payAmount;

          @SerializedName("destination_account_number")
          private String destinationAccountNumber;

          @SerializedName("destination_account_name")
          private String destinationAccountName;

          @SerializedName("destination_account_bank")
          private String destinationAccountBank;

          @SerializedName("city")
          private String city;

          @SerializedName("remark")
          private String remark;

          @SerializedName("deadline")
          private String deadline;
        }

        @Getter
        @Setter
        @Accessors(chain = true)
        public static class AuditDetail implements Serializable {
          private static final long serialVersionUID = 1L;

          @SerializedName("param_name")
          private String paramName;

          @SerializedName("reject_reason")
          private String rejectReason;
        }
      }
    }

    @Getter
    @Setter
    @Accessors(chain = true)
    public static class WqfRegisterStatement implements Serializable {
      private static final long serialVersionUID = 1L;

      @SerializedName("wqf_register_state")
      private Integer wqfRegisterState;

      @SerializedName("wqf_register_state_desc")
      private String wqfRegisterStateDesc;

      @SerializedName("request_no")
      private String requestNo;
    }
  }
}
