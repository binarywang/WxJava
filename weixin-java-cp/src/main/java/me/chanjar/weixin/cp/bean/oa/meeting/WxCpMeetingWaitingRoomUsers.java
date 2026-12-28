package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 等候室实时名单或进出记录。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingWaitingRoomUsers extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("user_list")
  private List<User> userList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class User implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 企业内成员ID。 */
    @SerializedName("userid")
    private String userId;

    /** 当前会议内的临时ID。 */
    @SerializedName("tmp_openid")
    private String tmpOpenId;

    /** 终端类型。 */
    @SerializedName("instance_id")
    private Integer instanceId;

    /** 实时名单中的专属信息。 */
    @SerializedName("customer_data")
    private String customerData;

    /** 历史记录的加入时间，毫秒。 */
    @SerializedName("join_time")
    private Long joinTime;

    /** 历史记录的离开时间，毫秒。 */
    @SerializedName("quit_time")
    private Long quitTime;
  }
}
