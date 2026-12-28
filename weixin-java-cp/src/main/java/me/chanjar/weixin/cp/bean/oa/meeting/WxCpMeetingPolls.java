package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 按主题分组的会议投票列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingPolls extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("polls_theme_info")
  private List<Theme> pollsThemeInfo;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Theme implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("poll_theme_id")
    private String pollThemeId;

    @SerializedName("polls_info")
    private List<Poll> pollsInfo;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Poll implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("poll_id")
    private String pollId;

    @SerializedName("poll_topic")
    private String pollTopic;

    /** 0未开始，1投票中，2已结束。 */
    @SerializedName("status")
    private Integer status;

    /** 0未共享，1已共享。 */
    @SerializedName("is_shared")
    private Integer isShared;

    /** 0实名，1匿名。 */
    @SerializedName("is_anony")
    private Integer isAnony;
  }
}
