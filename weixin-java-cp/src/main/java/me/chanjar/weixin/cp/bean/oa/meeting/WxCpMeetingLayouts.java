package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议布局及当前选中的布局。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingLayouts extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("selected_layout_id")
  private String selectedLayoutId;

  @SerializedName("layout_list")
  private List<Layout> layoutList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Layout implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("layout_id")
    private String layoutId;

    @SerializedName("layout_name")
    private String layoutName;

    @SerializedName("page_list")
    private List<Page> pageList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Page implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("layout_template_id")
    private String layoutTemplateId;

    @SerializedName("enable_polling")
    private Boolean enablePolling;

    @SerializedName("polling_setting")
    private WxCpMeetingAdvancedLayout.Polling pollingSetting;

    @SerializedName("user_seat_list")
    private List<Seat> userSeatList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Seat implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("grid_id")
    private String gridId;

    @SerializedName("grid_type")
    private Integer gridType;

    @SerializedName("userid")
    private String userId;

    @SerializedName("tmp_openid")
    private String tmpOpenId;

    @SerializedName("nick_name")
    private String nickName;

    @SerializedName("tool_sdkid")
    private String toolSdkid;

    @SerializedName("video_type")
    private Integer videoType;

    @SerializedName("user_list")
    private List<WxCpMeetingAdvancedLayout.User> userList;
  }
}
