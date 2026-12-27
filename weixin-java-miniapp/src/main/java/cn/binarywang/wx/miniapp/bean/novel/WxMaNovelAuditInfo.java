package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 作品或章节的审核记录。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelAuditInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 审核状态。0 为未提审，1 为审核中，2 为不通过，3 为通过。 */
  @SerializedName("audit_status")
  private Integer auditStatus;

  /** 提审时间戳。 */
  @SerializedName("create_time")
  private Long createTime;

  /** 审核时间戳。 */
  @SerializedName("audit_time")
  private Long auditTime;

  /** 审核原因。 */
  private String reason;

  /** 审核不通过时的修改建议。 */
  private String suggestion;
}
