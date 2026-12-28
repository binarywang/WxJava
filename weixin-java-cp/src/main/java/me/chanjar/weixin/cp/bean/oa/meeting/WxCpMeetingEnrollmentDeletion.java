package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 报名删除结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingEnrollmentDeletion extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 成功删除的报名数量。 */
  @SerializedName("total_count")
  private Long totalCount;
}
