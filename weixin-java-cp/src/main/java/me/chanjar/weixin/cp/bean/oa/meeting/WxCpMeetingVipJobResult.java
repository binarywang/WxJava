package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议高级功能批量任务执行结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingVipJobResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 执行详情。 */
  @SerializedName("job_result")
  private Result jobResult;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 处理成功的成员ID。 */
    @SerializedName("succ_userid_list")
    private List<String> succUserIdList;

    /** 处理失败的成员ID。 */
    @SerializedName("fail_userid_list")
    private List<String> failUserIdList;
  }
}
