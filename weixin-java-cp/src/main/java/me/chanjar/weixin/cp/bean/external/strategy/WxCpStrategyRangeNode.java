package me.chanjar.weixin.cp.bean.external.strategy;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 规则组管理范围中的成员或部门。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpStrategyRangeNode implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 1为成员，2为部门。 */
  @SerializedName("type")
  private Integer type;

  /** 仅成员填写。 */
  @SerializedName("userid")
  private String userId;

  /** 仅部门填写。 */
  @SerializedName("partyid")
  private Long partyId;
}
