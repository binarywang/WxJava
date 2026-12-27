package me.chanjar.weixin.mp.bean.storemini;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 门店小程序审核结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpStoreMerchantAuditResult extends WxMpStoreMiniResult {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private Data data;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Data implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("audit_id")
    private Long auditId;

    /** 0未提交，1成功，2审核中，3失败，4管理员拒绝。 */
    @SerializedName("status")
    private Integer status;

    /** 审核未通过的原因。 */
    @SerializedName("reason")
    private String reason;
  }
}
