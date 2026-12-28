package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 会议基础布局。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingBasicLayout implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("page_list")
  private List<Page> pageList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Page implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("layout_template_id")
    private String layoutTemplateId;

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

    /** 1视频，2共享，3拓展应用。 */
    @SerializedName("grid_type")
    private Integer gridType;

    @SerializedName("userid")
    private String userId;

    @SerializedName("tmp_openid")
    private String tmpOpenId;

    /** 视频画面必填。 */
    @SerializedName("nick_name")
    private String nickName;

    /** 拓展应用ID。 */
    @SerializedName("tool_sdkid")
    private String toolSdkid;
  }
}
