package me.chanjar.weixin.cp.bean.external.interceptrule;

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
 * 防骚扰规则详情
 * 官方文档：https://developer.work.weixin.qq.com/document/path/95097
 *
 * @author shenliuming
 * @since 2024-03-07 17:02
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "rule")
public class WxCpInterceptRuleInfo extends WxCpBaseResp implements Serializable {

  private static final long serialVersionUID = -425957862453041229L;

  @SerializedName("rule")
  private Rule rule;

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"wordList", "applicableRange"})
  public static class Rule implements Serializable {
    private static final long serialVersionUID = 1L;
    @SerializedName("rule_id")
    private String ruleId;

    @SerializedName("rule_name")
    private String ruleName;

    @SerializedName("word_list")
    private List<String> wordList;

    @SerializedName("semantics_list")
    private List<Integer> semanticsList;

    @SerializedName("extra_rule")
    private WxCpInterceptRule.ExtraRule extraRule;

    @SerializedName("intercept_type")
    private Integer interceptType;

    @SerializedName("applicable_range")
    private ApplicableRange applicableRange;

    @SerializedName("create_time")
    private long createTime;

  }


  public static WxCpInterceptRuleInfo fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpInterceptRuleInfo.class);
  }

}
