package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 停车缴费提醒服务 - 停车场进件申请单详情.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557794">查询停车场进件申请单</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class ParkingLotApplication implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 停车场进件审核单号
   */
  @SerializedName("parking_lot_audit_no")
  private String parkingLotAuditNo;

  /**
   * 审核状态（AUDIT_STATUS_UNKNOWN / AUDIT_STATUS_PENDING / AUDIT_STATUS_WITHDRAWN / AUDIT_STATUS_APPROVED / AUDIT_STATUS_REJECTED）
   */
  @SerializedName("audit_status")
  private String auditStatus;

  /**
   * 提交时间戳（秒）
   */
  @SerializedName("submit_time")
  private Long submitTime;

  /**
   * 停车场信息
   */
  @SerializedName("parking_lot")
  private ParkingLotInfo parkingLot;

  /**
   * 审核意见
   */
  @SerializedName("audit_comment")
  private AuditComment auditComment;

  /**
   * 审核意见详情.
   */
  @Data
  @NoArgsConstructor
  public static class AuditComment implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 字段级审核说明列表
     */
    @SerializedName("fields")
    private List<FieldAudit> fields;

    /**
     * 审核建议
     */
    @SerializedName("recommendation")
    private String recommendation;
  }

  /**
   * 字段级审核说明.
   */
  @Data
  @NoArgsConstructor
  public static class FieldAudit implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 字段名称
     */
    @SerializedName("field")
    private String field;

    /**
     * 审核意见
     */
    @SerializedName("comment")
    private String comment;
  }
}
