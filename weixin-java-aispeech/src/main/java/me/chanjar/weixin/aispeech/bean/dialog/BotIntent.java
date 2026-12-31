package me.chanjar.weixin.aispeech.bean.dialog;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 机器人简单问答技能意图配置（/v2/bot/import/json）.
 * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/dialog/bot/import.html">简单问答导入</a></p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
public class BotIntent {
  /** 技能名称，分类. */
  private String skill;
  /** 意图名称（标准问法）. */
  private String intent;
  /** 是否关闭（禁用）. */
  private Boolean disable;
  /** 相似问法列表. */
  private List<String> questions;
  /** 回答列表. */
  private List<String> answers;
  /** 回答模式：0-随机回复（默认），1-全部回复. */
  @SerializedName("answer_mode")
  private Integer answerMode;
  /** 为 true 时禁止推荐. */
  @SerializedName("disable_rec")
  private Boolean disableRec;
}
