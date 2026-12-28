package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议受邀成员列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingInvitees extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("invitees")
  private List<Invitee> invitees;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Invitee implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 受邀成员ID。 */
    @SerializedName("userid")
    private String userId;
  }
}
