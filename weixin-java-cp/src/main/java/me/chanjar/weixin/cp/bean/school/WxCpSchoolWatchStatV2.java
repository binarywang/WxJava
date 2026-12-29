package me.chanjar.weixin.cp.bean.school;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 获取观看直播统计V2。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSchoolWatchStatV2 extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 1继续拉取，0结束。 */
  @SerializedName("has_more")
  private Integer hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("stat_info")
  private StatInfo statInfo;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class StatInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("students")
    private List<Student> students;

    @SerializedName("parents")
    private List<Parent> parents;

    @SerializedName("visitors")
    private List<Visitor> visitors;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("student_userid")
    private String studentUserId;

    /** 班级ID列表。 */
    @SerializedName("partyids")
    private List<Long> partyIds;

    /** 观看秒数。 */
    @SerializedName("watch_time")
    private Long watchTime;

    /** 首次进入时间。 */
    @SerializedName("enter_time")
    private Long enterTime;

    /** 最后离开时间。 */
    @SerializedName("leave_time")
    private Long leaveTime;

    /** 1已评论，0未评论。 */
    @SerializedName("is_comment")
    private Integer isComment;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Parent implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("parent_userid")
    private String parentUserId;

    @SerializedName("student_userid")
    private String studentUserId;

    /** 班级ID列表。 */
    @SerializedName("partyids")
    private List<Long> partyIds;

    /** 观看秒数。 */
    @SerializedName("watch_time")
    private Long watchTime;

    /** 首次进入时间。 */
    @SerializedName("enter_time")
    private Long enterTime;

    /** 最后离开时间。 */
    @SerializedName("leave_time")
    private Long leaveTime;

    /** 1已评论，0未评论。 */
    @SerializedName("is_comment")
    private Integer isComment;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Visitor implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("nickname")
    private String nickname;

    /** 观看秒数。 */
    @SerializedName("watch_time")
    private Long watchTime;

    /** 首次进入时间。 */
    @SerializedName("enter_time")
    private Long enterTime;

    /** 最后离开时间。 */
    @SerializedName("leave_time")
    private Long leaveTime;

    /** 1已评论，0未评论。 */
    @SerializedName("is_comment")
    private Integer isComment;
  }
}
