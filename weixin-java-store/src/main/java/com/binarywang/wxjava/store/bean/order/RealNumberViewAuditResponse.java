package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * 查看订单真实号审核状态 响应
 *
 * @author GitHub Copilot
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_getrealnumberviewaudit.html">查看订单真实号审核状态</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"realNumber", "applyReason"})
public class RealNumberViewAuditResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = 1L;

  /**
   * 审核状态：1-审核中，2-审核拒绝，3-审核通过（官方字段名 audit_state）
   */
  @JsonProperty("audit_state")
  private Integer auditState;

  /**
   * 申请时间，毫秒级时间戳
   */
  @JsonProperty("apply_time")
  private Long applyTime;

  /**
   * 申请原因
   */
  @JsonProperty("apply_reason")
  private String applyReason;

  /**
   * 申请任务id
   */
  @JsonProperty("task_id")
  private Long taskId;

  /**
   * 审核状态（兼容历史字段名 audit_status）
   */
  @JsonProperty("audit_status")
  @JsonAlias("audit_state")
  private Integer auditStatus;

  /** 真实号码（历史保留字段） */
  @JsonProperty("real_number")
  private String realNumber;

  public Integer getAuditState() {
    return this.auditState != null ? this.auditState : this.auditStatus;
  }

  public Integer getAuditStatus() {
    return this.auditStatus != null ? this.auditStatus : this.auditState;
  }

}
