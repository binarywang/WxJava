package me.chanjar.weixin.cp.bean.external.strategy;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 向一级客户联系规则组添加标签。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpStrategyTagAddRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 一级规则组ID，必填。 */
  @SerializedName("strategy_id")
  private Long strategyId;

  /** 已有标签组ID，传此项时忽略组名称和组排序值。 */
  @SerializedName("group_id")
  private String groupId;

  /** 标签组名称，最多30个字符。 */
  @SerializedName("group_name")
  private String groupName;

  /** 排序值，0至4294967295，较大值排在前面。 */
  @SerializedName("order")
  private Long order;

  /** 不可为空。 */
  @SerializedName("tag")
  private List<Tag> tag;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Tag implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 标签名称，必填，最多30个字符。 */
    @SerializedName("name")
    private String name;

    /** 排序值，0至4294967295。 */
    @SerializedName("order")
    private Long order;
  }
}
