package com.binarywang.wxjava.store.bean.category;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 店铺类目审核单信息.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class BizCatFlowItem implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 类目 id
   */
  @JsonProperty("cat_id")
  private Long catId;

  /**
   * 审核单状态：1 审核中，2 审核驳回，3 审核成功，4 取消审核单
   */
  @JsonProperty("status")
  private Integer status;

  /**
   * 审核单 id
   */
  @JsonProperty("audit_id")
  private Long auditId;

  /**
   * 资质 id
   */
  @JsonProperty("qua_id")
  private Long quaId;

  /**
   * 创建时间
   */
  @JsonProperty("create_time")
  private Long createTime;

  /**
   * 更新时间
   */
  @JsonProperty("update_time")
  private Long updateTime;

  /**
   * 审核材料
   */
  @JsonProperty("audit_info")
  private BizCatFlowAuditInfo auditInfo;

  /**
   * 审核时间
   */
  @JsonProperty("audit_time")
  private Long auditTime;

  /**
   * 驳回原因
   */
  @JsonProperty("audit_reason")
  private String auditReason;
}
