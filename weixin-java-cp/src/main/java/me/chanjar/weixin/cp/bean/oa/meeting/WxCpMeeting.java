package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 会议信息bean.
 *
 * @author <a href="https://github.com/wangmeng3486">wangmeng3486</a> created on  2023-02-02
 */
@Data
@Accessors(chain = true)
public class WxCpMeeting implements Serializable, ToJson {
  private static final long serialVersionUID = 957588409099876012L;

  /**
   * 会议id
   */
  @SerializedName("meetingid")
  private String meetingId;
  /**
   * 会议管理员userid
   */
  @SerializedName("admin_userid")
  private String adminUserId;
  /**
   * 会议的标题，最多支持40个字节或者20个utf8字符
   */
  @SerializedName("title")
  private String title;

  /**
   * 会议开始时间的unix时间戳。需大于当前时间
   */
  @SerializedName("meeting_start")
  private Long meetingStart;

  /**
   * 会议持续时间单位秒，最小300秒
   */
  @SerializedName("meeting_duration")
  private Integer meetingDuration;

  /** 修改基础会议时提前提醒的秒数，相对会议开始时间。 */
  @SerializedName("remind_time")
  private Integer remindTime;

  /**
   * 会议的描述，最多支持500个字节或者utf8字符
   */
  @SerializedName("description")
  private String description;

  /**
   * 会议地点,最多128个字符
   */
  @SerializedName("location")
  private String location;

  /**
   * 授权方安装的应用agentid。仅旧的第三方多应用套件需要填此参数
   */
  @SerializedName("agentid")
  private Integer agentId;

  /**
   * 发起人所在部门
   */
  @SerializedName("main_department")
  private Integer mainDepartment;

  /**
   * 会议的状态。
   * 1：待开始
   * 2：会议中
   * 3：已结束
   * 4：已取消
   * 5：已过期
   */
  @SerializedName("status")
  public Integer status;

  /**
   * 会议类型。
   * 0：一次性会议
   * 1：周期性会议
   * 2：微信专属会议
   * 3：Rooms 投屏会议
   * 5：个人会议号会议
   * 6：网络研讨会
   */
  @SerializedName("meeting_type")
  private Integer meetingType;


  /**
   * 参与会议的成员。会议人数上限，以指定的「管理员」可预约的人数上限来校验，普通企业与会人员最多100；
   * 付费企业根据企业选购的在线会议室容量。任何userid不合法或者不在应用可见范围，直接报错。
   */
  @SerializedName("attendees")
  private Attendees attendees;

  /** 预约时使用其userid列表，优先于兼容字段attendees。 */
  @SerializedName("invitees")
  private Attendees invitees;

  /** 创建时邀请的会议嘉宾。 */
  @SerializedName("guests")
  private List<Guest> guests;


  /**
   * 会议所属日历ID。该日历必须是access_token所对应应用所创建的日历。
   * 注意，若参与人在日历分享范围内，则插入到该日历（同时会插入会议参与人的默认日历），若不在分享范围内，否则仅插入到参与者默认日历；
   * 如果不填，那么插入到参与者的默认日历上。
   * 第三方应用必须指定cal_id
   * 不多于64字节
   */
  @SerializedName("cal_id")
  private String calId;
  /**
   * 会议配置
   */
  @SerializedName("settings")
  private Setting settings;

  /**
   * 重复会议相关配置
   */
  @SerializedName("reminders")
  private Reminder reminders;

  @SerializedName("meeting_code")
  private String meetingCode;

  @SerializedName("meeting_link")
  private String meetingLink;

  /** 是否有投票。 */
  @SerializedName("has_vote")
  private Boolean hasVote;

  /** 是否有更多子会议特例，0否，1是。 */
  @SerializedName("has_more_sub_meeting")
  private Integer hasMoreSubMeeting;

  /** 剩余子会议场数。 */
  @SerializedName("remain_sub_meetings")
  private Long remainSubMeetings;

  /** 当前或即将开始的子会议ID。 */
  @SerializedName("current_sub_meetingid")
  private String currentSubMeetingId;

  /** 子会议列表。 */
  @SerializedName("sub_meetings")
  private List<SubMeeting> subMeetings;

  /** 周期性会议分段信息。 */
  @SerializedName("sub_repeat_list")
  private List<SubRepeat> subRepeatList;

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * The type Attendee.
   */
  @Data
  @Accessors(chain = true)
  public static class Attendees implements Serializable {
    private static final long serialVersionUID = 5419000348428480645L;
    /**
     * 会议参与者ID，
     * 不多于64字节
     */
    @SerializedName("userid")
    private List<String> userId;

    @SerializedName("member")
    private List<Member> member;
    @SerializedName("tmp_external_user")
    private List<TmpExternalUser> tmpExternalUser;

    /**
     * 企业内部成员
     */
    @Data
    @Accessors(chain = true)
    public static class Member implements Serializable {
      private static final long serialVersionUID = 1001531041411551854L;
      /**
       * 企业内部成员的userid
       */
      @SerializedName("userid")
      private String userid;

      /**
       * 与会状态。1为已参与，2为未参与
       */
      @SerializedName("status")
      private Integer status;
      /**
       * 参会人首次加入会议时间的unix时间戳
       */
      @SerializedName("first_join_time")
      private Long firstJoinTime;
      /**
       * 参会人最后一次离开会议时间的unix时间戳
       */
      @SerializedName("last_quit_time")
      private Long lastQuitTime;
      /**
       * 参会人累计参会时长，单位为秒
       */
      @SerializedName("cumulative_time")
      private Long cumulativeTime;

      /** 参会人入会次数。 */
      @SerializedName("total_join_count")
      private Long totalJoinCount;

    }

    /**
     * 会中参会的外部联系人
     */
    @Data
    @Accessors(chain = true)
    public static class TmpExternalUser implements Serializable {
      private static final long serialVersionUID = -1411758297144496040L;
      /**
       * 会中入会的外部用户临时id。同一个用户在不同会议中返回的该id不一致。
       */
      @SerializedName("tmp_external_userid")
      private String tmpExternalUserid;

      /** 与会状态，1已参与，2未参与。 */
      @SerializedName("status")
      private Integer status;
      /**
       * 参会人首次加入会议时间的unix时间戳
       */
      @SerializedName("first_join_time")
      private Long firstJoinTime;
      /**
       * 参会人最后一次离开会议时间的unix时间戳
       */
      @SerializedName("last_quit_time")
      private Long lastQuitTime;

      /**
       * 参会人入会次数
       */
      @SerializedName("total_join_count")
      private Integer totalJoinCount;

      /**
       * 参会人累计参会时长，单位为秒
       */
      @SerializedName("cumulative_time")
      private Integer cumulativeTime;
    }

  }


  /**
   * The type Reminder.
   */
  @Data
  @Accessors(chain = true)
  public static class Reminder implements Serializable {
    private static final long serialVersionUID = -4097232428444045131L;
    /**
     * 是否是周期性会议，1：周期性会议 0：非周期性会议。默认为0
     */
    @SerializedName("is_repeat")
    private Integer isRepeat;
    /**
     * 周期性会议重复类型，0.每天；1.每周；2.每月；7.每个工作日。默认为0。周期性会议该字段才生效
     */
    @SerializedName("repeat_type")
    private Integer repeatType;

    /**
     * 重复结束时刻。周期性会议该字段才生效。若会议结束时间超出最大结束时间或者未设置，则默认设置为最大结束时间。
     * 每天\每个工作日\每周 最多重复200次会议；
     * 每两周\每月最多重复50次会议
     */
    @SerializedName("repeat_until")
    private Long repeatUntil;

    /**
     * 重复间隔
     * 仅当指定为自定义重复时有效
     * 自定义重复时必填，单位由重复类型决定。
     */
    @SerializedName("repeat_interval")
    private Integer repeatInterval;

    /** 是否自定义重复，0否，1是。 */
    @SerializedName("is_custom_repeat")
    private Integer isCustomRepeat;

    /** 自定义周重复，1至7表示周一至周日。 */
    @SerializedName("repeat_day_of_week")
    private List<Integer> repeatDayOfWeek;

    /** 自定义月重复，取值1至31。 */
    @SerializedName("repeat_day_of_month")
    private List<Integer> repeatDayOfMonth;

    /** 结束类型，0按日期，1按次数。 */
    @SerializedName("repeat_until_type")
    private Integer repeatUntilType;

    /** 按次数结束时的会议场数。 */
    @SerializedName("repeat_until_count")
    private Integer repeatUntilCount;

    /**
     * 指定会议开始前多久提醒用户，相对于meeting_start前的秒数，默认不提醒。
     * 目前仅支持0：会议开始时提醒；300:5分钟前提醒；900:15分钟前提醒；3600:一小时前提醒；86400一天前提醒。
     * 若指定了非支持的值，则表现为会议开始时提醒
     */
    @SerializedName("remind_before")
    private List<Integer> remindBefore;
  }


  /**
   * The Settings.
   */
  @Data
  @Accessors(chain = true)
  public static class Setting implements Serializable {
    private static final long serialVersionUID = 5030527150838243356L;

    /**
     * 入会密码，仅可输入4-6位纯数字
     */
    @ToString.Exclude
    @SerializedName("password")
    private String password;
    /**
     * 是否开启等候室。true:开启等候室；false:不开启等候室；默认不开
     */
    @SerializedName("enable_waiting_room")
    private boolean enableWaitingRoom;
    /**
     * 是否允许成员在主持人进会前加入。true:允许；false:不允许。默认允许
     */
    @SerializedName("allow_enter_before_host")
    private boolean allowEnterBeforeHost;
    /**
     * 会议开始时来电提醒方式，1.不提醒 2.仅提醒主持人 3.提醒所有成员入 4.指定部分人响铃。默认仅提醒主持人
     */
    @SerializedName("remind_scope")
    private Integer remindScope;
    /**
     * 成员入会时静音；1:开启；0:关闭；2:超过6人后自动开启静音。默认超过6人自动开启静音
     */
    @SerializedName("enable_enter_mute")
    private Integer enableEnterMute;

    /**
     * true:所有成员可入会；false:仅企业内部成员可入会 。默认所有成员可入会
     */
    @SerializedName("allow_external_user")
    private boolean allowExternalUser;

    /**
     * 是否开启屏幕水印，true:开启；false:不开启。默认不开启
     */
    @SerializedName("enable_screen_watermark")
    private boolean enableScreenWatermark;

    /**
     * 会议主持人人列表，主持人员最多10个。若包含ceaater_userid,会自动过滤。任何userid不合法，直接报错。
     */
    @SerializedName("hosts")
    private Attendees hosts;

    /**
     * 指定响铃的用户列表。如果remid_scope为4，但是ring_users为空，则全部成员均不响铃。
     */
    @SerializedName("ring_users")
    private Attendees ringUsers;

    /** 是否允许参会者自行解除静音。 */
    @SerializedName("allow_unmute_self")
    private Boolean allowUnmuteSelf;

    /** 全体静音，禁止自行解除静音时须为true。 */
    @SerializedName("mute_all")
    private Boolean muteAll;

    /** 屏幕水印样式，0单排，1多排。 */
    @SerializedName("watermark_type")
    private Integer watermarkType;

    /** 自动录制类型，none禁用，local本地，cloud云端。 */
    @SerializedName("auto_record_type")
    private String autoRecordType;

    /** 云录制是否在有成员入会时开启。 */
    @SerializedName("attendee_join_auto_record")
    private Boolean attendeeJoinAutoRecord;

    /** 云录制是否允许主持人暂停或停止。 */
    @SerializedName("enable_host_pause_auto_record")
    private Boolean enableHostPauseAutoRecord;

    /** 创建时是否开启同声传译。 */
    @SerializedName("enable_interpreter")
    private Boolean enableInterpreter;

    /** 是否开启报名。 */
    @SerializedName("enable_enroll")
    private Boolean enableEnroll;

    /** 是否开启主持人密钥。 */
    @SerializedName("enable_host_key")
    private Boolean enableHostKey;

    /** 六位数字主持人密钥。 */
    @ToString.Exclude
    @SerializedName("host_key")
    private String hostKey;

    /** 是否需要入会密码。 */
    @SerializedName("need_password")
    private Boolean needPassword;

    /** 入会静音类型。 */
    @SerializedName("enable_enter_mute_type")
    private Integer enableEnterMuteType;

    /** 是否允许成员上传文档。 */
    @SerializedName("enable_doc_upload_permission")
    private Boolean enableDocUploadPermission;

    /** 当前主持人。 */
    @SerializedName("current_hosts")
    private Attendees currentHosts;

    /** 联席主持人。 */
    @SerializedName("co_hosts")
    private Attendees coHosts;
  }

  /** 会议嘉宾。 */
  @Data
  @Accessors(chain = true)
  public static class Guest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 国家或地区代码，如86。 */
    @SerializedName("area")
    private String area;

    /** 手机号。 */
    @ToString.Exclude
    @SerializedName("phone_number")
    private String phoneNumber;

    /** 嘉宾姓名，最多16个字符。 */
    @ToString.Exclude
    @SerializedName("guest_name")
    private String guestName;
  }

  /** 周期性会议的单场信息。 */
  @Data
  @Accessors(chain = true)
  public static class SubMeeting implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 子会议ID。 */
    @SerializedName("sub_meetingid")
    private String subMeetingId;

    /** 0正常，1已删除。 */
    @SerializedName("status")
    private Integer status;

    /** 开始Unix秒。 */
    @SerializedName("start_time")
    private Long startTime;

    /** 结束Unix秒。 */
    @SerializedName("end_time")
    private Long endTime;

    /** 子会议标题。 */
    @SerializedName("title")
    private String title;

    /** 所属分段ID。 */
    @SerializedName("repeat_id")
    private String repeatId;
  }

  /** 周期性会议的分段规则，通过分段ID关联子会议。 */
  @Data
  @Accessors(chain = true)
  public static class SubRepeat implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 分段ID。 */
    @SerializedName("repeat_id")
    private String repeatId;

    /** 重复类型。 */
    @SerializedName("repeat_type")
    private Integer repeatType;

    /** 是否自定义重复。 */
    @SerializedName("is_custom_repeat")
    private Integer isCustomRepeat;

    /** 重复间隔。 */
    @SerializedName("repeat_interval")
    private Integer repeatInterval;

    /** 每周的重复日。 */
    @SerializedName("repeat_day_of_week")
    private List<Integer> repeatDayOfWeek;

    /** 每月的重复日。 */
    @SerializedName("repeat_day_of_month")
    private List<Integer> repeatDayOfMonth;

    /** 0按日期结束，1按次数结束。 */
    @SerializedName("repeat_until_type")
    private Integer repeatUntilType;

    /** 计划场数。 */
    @SerializedName("repeat_until_count")
    private Integer repeatUntilCount;

    /** 结束Unix秒。 */
    @SerializedName("repeat_until")
    private Long repeatUntil;
  }
}
