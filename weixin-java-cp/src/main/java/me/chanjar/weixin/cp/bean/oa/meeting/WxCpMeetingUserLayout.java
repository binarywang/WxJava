package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 成员实际使用的会议布局。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingUserLayout extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("selected_layout_id")
  private String selectedLayoutId;

  @SerializedName("layout_name")
  private String layoutName;

  /** 0默认，2会议自定义，3个性布局。 */
  @SerializedName("layout_type")
  private Integer layoutType;

  @SerializedName("page_list")
  private List<WxCpMeetingLayouts.Page> pageList;
}
