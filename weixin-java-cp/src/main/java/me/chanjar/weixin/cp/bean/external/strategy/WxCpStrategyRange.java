package me.chanjar.weixin.cp.bean.external.strategy;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 规则组的管理范围。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpStrategyRange extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("range")
  private List<WxCpStrategyRangeNode> range;

  /** 无更多数据时不返回。 */
  @SerializedName("next_cursor")
  private String nextCursor;
}
