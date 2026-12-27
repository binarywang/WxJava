package me.chanjar.weixin.cp.bean.external.strategy;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 新建规则组结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpStrategyCreateResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("strategy_id")
  private Long strategyId;
}
