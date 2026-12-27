package cn.binarywang.wx.miniapp.bean.shop.response;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/** 品牌申请及审核进度。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaFamousBrandStatusResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 品牌申请进度。 */
  private Progress progress;

  /** 申请信息和审核状态。 */
  private Application application;

  @Data
  public static class Progress implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 审核状态。1 为审核中，2 为驳回，3 为通过。 */
    private Integer status;
  }

  @Data
  public static class Application implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 申请类型。1 为知名品牌，2 为已接入小店商品组件。 */
    @SerializedName("apply_for")
    private Integer applyFor;

    @SerializedName("audit_info")
    private AuditInfo auditInfo;

    /** 审核状态。1 为审核中，2 为驳回，3 为通过。 */
    private Integer status;
  }

  @Data
  public static class AuditInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 审核驳回时返回的原因。 */
    @SerializedName("audit_reason")
    private String auditReason;
  }
}
