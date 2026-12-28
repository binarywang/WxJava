package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 会议投票主题创建或全量修改参数。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingPollTheme implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 主题，最多50个字符。 */
  @SerializedName("poll_topic")
  private String pollTopic;

  /** 描述，最多100个字符。 */
  @SerializedName("poll_desc")
  private String pollDesc;

  /** 0实名，1匿名。 */
  @SerializedName("is_anony")
  private Integer isAnony;

  /** 最多10题。 */
  @SerializedName("poll_questions")
  private List<Question> pollQuestions;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Question implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 题目，最多50个字符。 */
    @SerializedName("question_desc")
    private String questionDesc;

    /** 0单选，1多选。 */
    @SerializedName("question_type")
    private Integer questionType;

    /** 每题2至10项，每项最多36个字符。 */
    @SerializedName("poll_option")
    private List<String> pollOption;
  }
}
