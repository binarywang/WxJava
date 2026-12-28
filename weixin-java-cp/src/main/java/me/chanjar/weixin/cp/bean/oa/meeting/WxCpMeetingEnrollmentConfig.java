package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议或网络研讨会报名配置。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingEnrollmentConfig extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 1自动审批，2手动审批。 */
  @SerializedName("approve_type")
  private Integer approveType;

  /** 1不收集问题，2收集问题。 */
  @SerializedName("is_collect_question")
  private Integer isCollectQuestion;

  /** 本企业成员是否无需报名。 */
  @SerializedName("no_registration_needed_for_staff")
  private Boolean noRegistrationNeededForStaff;

  @SerializedName("question_list")
  private List<Question> questionList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Question implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填，1否，2是。 */
    @SerializedName("is_required")
    private Integer isRequired;

    /** 最多40个字符，特殊问题忽略此项。 */
    @SerializedName("question_title")
    private String questionTitle;

    /** 单选或多选时最多8项。 */
    @SerializedName("option_list")
    private List<Option> optionList;

    /** 1单选，2多选，3简答。 */
    @SerializedName("question_type")
    private Integer questionType;

    /** 1普通，2手机号，3邮箱，4姓名，5公司名称，研讨会另支持6组织规模。 */
    @SerializedName("special_type")
    private Integer specialType;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Option implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 选项内容，最多40个汉字。 */
    @SerializedName("content")
    private String content;
  }
}
