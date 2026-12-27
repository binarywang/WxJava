package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 新增上下游对接规则结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainRuleIdResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("rule_id")
  private Long ruleId;
}
