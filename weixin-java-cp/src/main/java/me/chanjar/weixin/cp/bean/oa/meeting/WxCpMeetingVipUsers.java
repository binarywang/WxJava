package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 会议高级功能账号列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingVipUsers extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 是否还有下一页。 */
  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  /** 可见范围内的成员ID。 */
  @SerializedName("userid_list")
  private List<String> userIdList;
}
