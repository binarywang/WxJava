package me.chanjar.weixin.cp.bean.user;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 通讯录隐藏规则。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpContactRule implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 规则ID，创建时留空。 */
  @SerializedName("rule_id")
  private Long ruleId;

  /** 1隐藏部门或成员，2限制查看外部门，3限制查看所有人。 */
  @SerializedName("rule_type")
  private Integer ruleType;

  /** 规则目标范围。 */
  @SerializedName("range")
  private Scope range;

  /** 允许查看的白名单。 */
  @SerializedName("whitelist")
  private Scope whitelist;

  /** 不受限制的排除名单。 */
  @SerializedName("exclude")
  private Scope exclude;

  /** 是否允许搜索。 */
  @SerializedName("is_allowed_search")
  private Boolean isAllowedSearch;

  /** 是否允许会话。 */
  @SerializedName("is_allowed_conversation")
  private Boolean isAllowedConversation;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Scope implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 最多1000个成员ID。 */
    @SerializedName("userid")
    private List<String> userIds;

    /** 最多100个部门ID。 */
    @SerializedName("partyid")
    private List<Long> partyIds;

    /** 最多100个标签ID。 */
    @SerializedName("tagid")
    private List<Long> tagIds;
  }
}
