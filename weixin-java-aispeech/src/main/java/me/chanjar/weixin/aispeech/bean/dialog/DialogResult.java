package me.chanjar.weixin.aispeech.bean.dialog;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 机器人智能对话响应结果（/v2/bot/query）.
 * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/dialog/bot/query.html">机器人对话</a></p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"answer", "rawAnswer", "slots"})
public class DialogResult {
  private String answer;
  @SerializedName("answer_type")
  private String answerType;
  @SerializedName("skill_name")
  private String skillName;
  @SerializedName("intent_name")
  private String intentName;
  @SerializedName("msg_id")
  private String msgId;
  private List<Option> options;
  private String status;
  private List<SlotDetail> slots;
  private JsonElement rawAnswer;

  public String getAnswer() {
    return answer;
  }

  public void setRawAnswer(JsonElement rawAnswer) {
    this.rawAnswer = rawAnswer;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"answer"})
  public static class Option {
    @SerializedName("ans_node_name")
    private String ansNodeName;
    private String title;
    private String answer;
    private Float confidence;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"value", "norm"})
  public static class SlotDetail {
    private String name;
    private String value;
    private String norm;
  }
}
