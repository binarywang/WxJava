package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 上下游对接规则编号列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainRuleIdsResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("rule_ids")
  private List<Long> ruleIds;
}
