package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 报名审批结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingEnrollmentApproval extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 成功处理的报名数量。 */
  @SerializedName("handled_count")
  private Long handledCount;
}
