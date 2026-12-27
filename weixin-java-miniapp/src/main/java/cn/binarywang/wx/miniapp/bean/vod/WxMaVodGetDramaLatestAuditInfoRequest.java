package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 查询剧目最新审核记录的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodGetDramaLatestAuditInfoRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 剧目 ID。 */
  @SerializedName("drama_id")
  private Long dramaId;

  /** 审核类型。0 为首次提审，1 为再次提审，2 为替换剧集，3 为修改基本信息。 */
  @SerializedName("audit_type")
  private Integer auditType;
}
