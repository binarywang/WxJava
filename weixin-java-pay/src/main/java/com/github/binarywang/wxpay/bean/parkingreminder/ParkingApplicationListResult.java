package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 停车缴费提醒服务 - 批量查询停车场进件申请单应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557811">批量查询停车场进件申请单</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class ParkingApplicationListResult implements Serializable {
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
   * 进件申请单列表
   */
  @SerializedName("application_list")
  private List<ParkingLotApplication> applicationList;

  /**
   * 微信停车场ID
   */
  @SerializedName("wx_parking_lot_id")
  private String wxParkingLotId;
}
