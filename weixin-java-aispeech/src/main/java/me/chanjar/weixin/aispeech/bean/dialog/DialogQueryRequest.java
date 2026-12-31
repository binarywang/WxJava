package me.chanjar.weixin.aispeech.bean.dialog;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 机器人智能对话请求参数（/v2/bot/query）.
 * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/dialog/bot/query.html">机器人对话</a></p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"query", "userName", "avatar", "userid"})
public class DialogQueryRequest {
  /** 用户发送的消息. */
  private String query;
  /** 环境：online 线上环境（默认），debug 测试环境. */
  private String env;
  /** 优先限定命中的技能列表. */
  @SerializedName("first_priority_skills")
  private List<String> firstPrioritySkills;
  /** 次优先限定命中的技能列表. */
  @SerializedName("second_priority_skills")
  private List<String> secondPrioritySkills;
  /** 用户昵称. */
  @SerializedName("user_name")
  private String userName;
  /** 用户头像. */
  private String avatar;
  /** 用户 ID. */
  private String userid;
}
