package me.chanjar.weixin.cp.bean.external.strategy;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 客户联系规则组详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpCustomerStrategyInfo extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("strategy")
  private Strategy strategy;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Strategy implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("strategy_id")
    private Long strategyId;

    /** 无父规则组时为0。 */
    @SerializedName("parent_id")
    private Long parentId;

    @SerializedName("strategy_name")
    private String strategyName;

    @SerializedName("create_time")
    private Long createTime;

    @SerializedName("admin_list")
    private List<String> adminList;

    @SerializedName("privilege")
    private WxCpCustomerStrategyPrivilege privilege;
  }
}
