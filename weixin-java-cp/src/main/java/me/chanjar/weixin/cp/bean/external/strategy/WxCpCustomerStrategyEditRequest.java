package me.chanjar.weixin.cp.bean.external.strategy;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 编辑客户联系规则组。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpCustomerStrategyEditRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 规则组ID，必填。 */
  @SerializedName("strategy_id")
  private Long strategyId;

  @SerializedName("strategy_name")
  private String strategyName;

  /** 不传则保留，传入时覆盖，最多20人。 */
  @SerializedName("admin_list")
  private List<String> adminList;

  /** 不传则保留，传入时覆盖，子组继承父组权限。 */
  @SerializedName("privilege")
  private WxCpCustomerStrategyPrivilege privilege;

  /** 增加的成员或部门。 */
  @SerializedName("range_add")
  private List<WxCpStrategyRangeNode> rangeAdd;

  /** 移除的成员或部门。 */
  @SerializedName("range_del")
  private List<WxCpStrategyRangeNode> rangeDel;
}
