package me.chanjar.weixin.cp.bean.external.strategy;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 规则组 ID 列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpStrategyList extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("strategy")
  private List<Item> strategy;

  /** 无更多数据时不返回。 */
  @SerializedName("next_cursor")
  private String nextCursor;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("strategy_id")
    private Long strategyId;
  }
}
