package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 会议高级布局，仅适用于H.323或SIP会议室终端。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingAdvancedLayout implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("layout_name")
  private String layoutName;

  @SerializedName("page_list")
  private List<Page> pageList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Page implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("layout_template_id")
    private String layoutTemplateId;

    /** 修改时必填。 */
    @SerializedName("enable_polling")
    private Boolean enablePolling;

    @SerializedName("polling_setting")
    private Polling pollingSetting;

    /** 新增时必填。 */
    @SerializedName("user_seat_list")
    private List<Seat> userSeatList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Polling implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 1秒，2分钟。 */
    @SerializedName("polling_interval_unit")
    private Integer pollingIntervalUnit;

    /** 1至999999。 */
    @SerializedName("polling_interval")
    private Integer pollingInterval;

    @SerializedName("ignore_user_novideo")
    private Boolean ignoreUserNovideo;

    @SerializedName("ignore_user_absence")
    private Boolean ignoreUserAbsence;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Seat implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("grid_id")
    private String gridId;

    /** 1视频，2共享。 */
    @SerializedName("grid_type")
    private Integer gridType;

    /** 1演讲者，2自动填充，3指定人员。 */
    @SerializedName("video_type")
    private Integer videoType;

    @SerializedName("user_list")
    private List<User> userList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class User implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("userid")
    private String userId;

    @SerializedName("tmp_openid")
    private String tmpOpenId;

    /** 新增指定人员时必填，使用Base64编码。 */
    @SerializedName("nick_name")
    private String nickName;
  }
}
