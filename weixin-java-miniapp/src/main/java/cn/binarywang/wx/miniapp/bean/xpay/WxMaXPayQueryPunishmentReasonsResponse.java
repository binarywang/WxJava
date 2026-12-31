package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 查询虚拟支付商户被管控原因的返回结果。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaXPayQueryPunishmentReasonsResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  private String appid;
  private String nickname;

  @SerializedName("merchant_code")
  private String merchantCode;

  @SerializedName("limited_functions")
  private List<String> limitedFunctions;

  @SerializedName("other_limited_functions")
  private String otherLimitedFunctions;

  @SerializedName("recovery_specifications")
  private List<RecoverySpecification> recoverySpecifications;

  @Data
  public static class RecoverySpecification implements Serializable {
    private static final long serialVersionUID = 1L;
    @SerializedName("limitation_case_id")
    private String limitationCaseId;

    @SerializedName("limitation_reason_type")
    private String limitationReasonType;

    @SerializedName("limitation_reason")
    private String limitationReason;

    @SerializedName("limitation_reason_describe")
    private String limitationReasonDescribe;

    /** 受影响的能力。官方字段表标记为字符串，官方示例返回数组。 */
    @SerializedName("relate_limitations")
    private JsonElement relateLimitations;

    @SerializedName("other_relate_limitations")
    private String otherRelateLimitations;

    @SerializedName("recover_way")
    private String recoverWay;

    @SerializedName("recover_way_param")
    private String recoverWayParam;

    @SerializedName("recover_help_url")
    private String recoverHelpUrl;

    @SerializedName("limitation_action_type")
    private String limitationActionType;

    @SerializedName("limitation_start_date")
    private String limitationStartDate;

    @SerializedName("limitation_date")
    private String limitationDate;
  }
}
