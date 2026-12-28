package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议或网络研讨会报名信息。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingEnrollments extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("enroll_list")
  private List<Enrollment> enrollList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Enrollment implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("enroll_id")
    private String enrollId;

    /** 东八区报名时间，非时间戳。 */
    @SerializedName("enroll_time")
    private String enrollTime;

    /** 1手动报名，2批量导入。 */
    @SerializedName("enroll_source_type")
    private Integer enrollSourceType;

    @SerializedName("nick_name")
    private String nickName;

    /** 1待审批，2已拒绝，3已批准。 */
    @SerializedName("status")
    private Integer status;

    @SerializedName("userid")
    private String userId;

    @SerializedName("tmp_openid")
    private String tmpOpenId;

    /** 电话入会报名码。 */
    @SerializedName("enroll_code")
    private String enrollCode;

    @SerializedName("answer_list")
    private List<Answer> answerList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Answer implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("answer_content")
    private List<String> answerContent;

    /** 1否，2是。 */
    @SerializedName("is_required")
    private Integer isRequired;

    @SerializedName("question_num")
    private Integer questionNum;

    @SerializedName("question_title")
    private String questionTitle;

    /** 1单选，2多选，3简答。 */
    @SerializedName("question_type")
    private Integer questionType;

    /** 1普通，2手机号，3邮箱，4姓名，5公司名称。 */
    @SerializedName("special_type")
    private Integer specialType;
  }
}
