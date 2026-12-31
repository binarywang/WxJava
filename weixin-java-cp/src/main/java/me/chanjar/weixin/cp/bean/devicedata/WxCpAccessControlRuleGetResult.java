package me.chanjar.weixin.cp.bean.devicedata;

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
 * 第三方应用读取门禁通行规则响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96030">读取门禁通行规则</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"passRule", "remotePassRule"})
public class WxCpAccessControlRuleGetResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 门禁规则列表.
   */
  @SerializedName("pass_rule")
  private RuleGroup passRule;

  /**
   * 远程开门规则列表.
   */
  @SerializedName("remote_pass_rule")
  private RuleGroup remotePassRule;

  public static WxCpAccessControlRuleGetResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpAccessControlRuleGetResult.class);
  }

  /**
   * 规则集合.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "items")
  public static class RuleGroup implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("items")
    private List<RuleItem> items;
  }

  /**
   * 单条门禁规则详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"ruleList", "effectOpenUserIdList"})
  public static class RuleItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("rule_id")
    private String ruleId;

    @SerializedName("name")
    private String name;

    @SerializedName("rule_list")
    private List<String> ruleList;

    @SerializedName("effect_time")
    private Long effectTime;

    @SerializedName("effect_open_userid_list")
    private List<EffectOpenUser> effectOpenUserIdList;
  }

  /**
   * 规则生效成员.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "openUserId")
  public static class EffectOpenUser implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("open_userid")
    private String openUserId;

    @SerializedName("user_type")
    private Integer userType;
  }
}
