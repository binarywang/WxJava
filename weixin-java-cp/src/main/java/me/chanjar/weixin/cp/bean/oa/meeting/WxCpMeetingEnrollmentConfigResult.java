package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 修改会议报名配置的结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingEnrollmentConfigResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 报名问题数量，未收集问题时为0。 */
  @SerializedName("question_count")
  private Long questionCount;
}
