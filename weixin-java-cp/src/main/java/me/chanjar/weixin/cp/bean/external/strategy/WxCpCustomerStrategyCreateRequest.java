package me.chanjar.weixin.cp.bean.external.strategy;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 创建客户联系规则组。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpCustomerStrategyCreateRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 可选，指定父组时继承其权限。 */
  @SerializedName("parent_id")
  private Long parentId;

  /** 规则组名称，必填。 */
  @SerializedName("strategy_name")
  private String strategyName;

  /** 管理员，必填，最多20人且不可为超级管理员。 */
  @SerializedName("admin_list")
  private List<String> adminList;

  /** 子规则组忽略此项。 */
  @SerializedName("privilege")
  private WxCpCustomerStrategyPrivilege privilege;

  /** 必填，管理组内最多3000个节点。 */
  @SerializedName("range")
  private List<WxCpStrategyRangeNode> range;
}
