package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 停车缴费提醒服务 - 提交停车场进件申请应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557780">提交停车场进件申请</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class ParkingApplicationSubmitResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 响应码（仅接口调用失败时返回）
   */
  @SerializedName("code")
  private String code;

  /**
   * 响应消息（仅接口调用失败时返回）
   */
  @SerializedName("message")
  private String message;

  /**
   * 停车场进件审核单号
   */
  @SerializedName("parking_lot_audit_no")
  private String parkingLotAuditNo;
}
