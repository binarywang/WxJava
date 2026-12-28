package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 创建投票主题结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingPollThemeResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 投票主题ID，后续可据此发起投票。 */
  @SerializedName("poll_theme_id")
  private String pollThemeId;
}
