package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 新增智能表格成员额外权限规则的结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocSmartSheetRuleResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 后续更新权限、调整成员和删除时使用。 */
  @SerializedName("rule_id")
  private Long ruleId;
}
