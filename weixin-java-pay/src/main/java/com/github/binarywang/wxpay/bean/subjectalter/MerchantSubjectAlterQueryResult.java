package com.github.binarywang.wxpay.bean.subjectalter;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 主体资料变更申请状态。 */
@Getter
@Setter
@Accessors(chain = true)
public class MerchantSubjectAlterQueryResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("merchant_code")
  private String merchantCode;

  @SerializedName("apply_id")
  private String applyId;

  @SerializedName("out_request_no")
  private String outRequestNo;

  @SerializedName("state")
  private String state;

  @SerializedName("audit_reject_reason")
  private String auditRejectReason;

  @SerializedName("audit_reject_detail")
  private List<RejectDetail> auditRejectDetail;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class RejectDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("param_name")
    private String paramName;

    @SerializedName("reject_reason")
    private String rejectReason;
  }
}
