package me.chanjar.weixin.cp.bean.devicedata;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 第三方应用写入或修改门禁通行规则请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96031">写入门禁通行规则</a>、
 * <a href="https://developer.work.weixin.qq.com/document/path/96221">修改门禁通行规则</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"deviceSnList", "passRule", "remotePassRule"})
@Accessors(chain = true)
public class WxCpAccessControlRuleRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 门禁规则标识 ID，修改门禁通行规则时必填.
   */
  @SerializedName("rule_id")
  private String ruleId;

  /**
   * 设备 SN 列表.
   */
  @SerializedName("device_sn_list")
  private List<String> deviceSnList;

  /**
   * 门禁规则名称.
   */
  @SerializedName("rule_name")
  private String ruleName;

  /**
   * 门禁规则.
   */
  @SerializedName("pass_rule")
  private PassRule passRule;

  /**
   * 远程开门规则.
   */
  @SerializedName("remote_pass_rule")
  private PassRule remotePassRule;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 门禁放行规则.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"ruleList", "effectOpenUserIdList"})
  @Accessors(chain = true)
  public static class PassRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("rule_list")
    private List<String> ruleList;

    @SerializedName("effect_open_userid_list")
    private List<EffectOpenUser> effectOpenUserIdList;
  }

  /**
   * 生效成员信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "openUserId")
  @Accessors(chain = true)
  public static class EffectOpenUser implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("open_userid")
    private String openUserId;

    @SerializedName("user_type")
    private Integer userType;
  }
}
