package me.chanjar.weixin.cp.bean.school.health;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获取用户填写答案.
 * 官方文档：https://developer.work.weixin.qq.com/document/path/93679
 *
 * @author <a href="https://github.com/0katekate0">Wang_Wong</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"creator", "answers"})
public class WxCpGetReportAnswer extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = -5028321625142879581L;

  /**
   * 发起人的 userid.
   */
  @SerializedName("creator")
  private String creator;

  @SerializedName("answers")
  private List<Answer> answers;

  /**
   * The type Answer.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"userId", "studentUserId", "parentUserId", "reportValues"})
  public static class Answer implements Serializable {
    private static final long serialVersionUID = -5696099236344075582L;

    @SerializedName("userid")
    private String userId;

    @SerializedName("id_type")
    private Integer idType;

    @SerializedName("report_time")
    private Long reportTime;

    @SerializedName("student_userid")
    private String studentUserId;

    @SerializedName("parent_userid")
    private String parentUserId;

    @SerializedName("report_values")
    private List<ReportValue> reportValues;

    /**
     * From json answer.
     *
     * @param json the json
     * @return the answer
     */
    public static Answer fromJson(String json) {
      return WxCpGsonBuilder.create().fromJson(json, Answer.class);
    }

    /**
     * To json string.
     *
     * @return the string
     */
    public String toJson() {
      return WxCpGsonBuilder.create().toJson(this);
    }

  }

  /**
   * The type Report value.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"text", "url", "highRiskArea"})
  public static class ReportValue implements Serializable {
    private static final long serialVersionUID = -5696099236344075582L;

    @SerializedName("question_id")
    private Integer questionId;

    @SerializedName("single_choice")
    private Integer singleChoice;

    @SerializedName("multi_choice")
    private List<Integer> multiChoice;

    @SerializedName("text")
    private String text;

    @SerializedName("fileid")
    private List<String> fileId;

    /**
     * 签名的 url，仅签名类型的问题返回.
     */
    @SerializedName("url")
    private String url;

    /**
     * 行程卡类型，0-识别失败 1-绿码 2-红码 3-黄码 4-橙码 5-未识别出行程卡.
     */
    @SerializedName("itinerary_card_type")
    private Integer itineraryCardType;

    /**
     * 高风险行程信息，仅行程卡类型的问题返回.
     */
    @SerializedName("high_risk_area")
    private String highRiskArea;

    /**
     * From json report value.
     *
     * @param json the json
     * @return the report value
     */
    public static ReportValue fromJson(String json) {
      return WxCpGsonBuilder.create().fromJson(json, ReportValue.class);
    }

    /**
     * To json string.
     *
     * @return the string
     */
    public String toJson() {
      return WxCpGsonBuilder.create().toJson(this);
    }

  }

  /**
   * From json wx cp get report answer.
   *
   * @param json the json
   * @return the wx cp get report answer
   */
  public static WxCpGetReportAnswer fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpGetReportAnswer.class);
  }

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

}
