package cn.binarywang.wx.miniapp.bean.vod;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 查询剧目最新审核记录的响应。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaVodGetDramaLatestAuditInfoResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 最新审核记录。 */
  @SerializedName("audit_detail")
  private AuditDetail auditDetail;

  /** 剧目审核记录。 */
  @Data
  public static class AuditDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 审核状态。0 为无效，1 为审核中，2 为最终失败，3 为通过，4 为驳回重填。 */
    private Integer status;

    /** 审核类型，微信可能仅在事件通知中返回。 */
    @SerializedName("audit_type")
    private Integer auditType;

    /** 提审时间戳。 */
    @SerializedName("create_time")
    private Long createTime;

    /** 审核时间戳。 */
    @SerializedName("audit_time")
    private Long auditTime;
  }
}
