package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 会议高级功能批量任务的提交结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingVipJob extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 查询任务结果所需的任务ID。 */
  @SerializedName("jobid")
  private String jobId;

  /** 不可见或无法识别的成员ID。 */
  @SerializedName("invalid_userid_list")
  private List<String> invalidUserIdList;
}
