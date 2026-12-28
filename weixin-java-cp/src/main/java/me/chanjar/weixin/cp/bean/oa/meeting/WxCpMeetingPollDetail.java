package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议投票主题及详情，仅投票实例详情包含结果字段。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingPollDetail extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("poll_topic")
  private String pollTopic;

  @SerializedName("poll_desc")
  private String pollDesc;

  /** 0实名，1匿名。 */
  @SerializedName("is_anony")
  private Integer isAnony;

  @SerializedName("poll_question_data")
  private List<Question> pollQuestionData;

  @SerializedName("poll_theme_id")
  private String pollThemeId;

  /** 1进行中，2已结束。 */
  @SerializedName("status")
  private Integer status;

  @SerializedName("is_shared")
  private Integer isShared;

  /** 投票人数。 */
  @SerializedName("vote_total_num")
  private Integer voteTotalNum;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Question implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("question_desc")
    private String questionDesc;

    /** 0单选，1多选。 */
    @SerializedName("question_type")
    private Integer questionType;

    @SerializedName("question_id")
    private String questionId;

    @SerializedName("option_info")
    private List<Option> optionInfo;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Option implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("option_id")
    private Integer optionId;

    @SerializedName("option_desc")
    private String optionDesc;

    /** 投票数。 */
    @SerializedName("option_num")
    private Integer optionNum;

    /** 投票比率。 */
    @SerializedName("rate")
    private Integer rate;

    @SerializedName("option_user")
    private List<Voter> optionUser;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Voter implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 非匿名且同企业才返回。 */
    @SerializedName("userid")
    private String userId;

    /** 仅非匿名投票返回。 */
    @SerializedName("tmp_openid")
    private String tmpOpenId;
  }
}
