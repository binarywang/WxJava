package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 上下游对接规则详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainRuleInfoResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("rule_info")
  private WxCpChainRule ruleInfo;
}
