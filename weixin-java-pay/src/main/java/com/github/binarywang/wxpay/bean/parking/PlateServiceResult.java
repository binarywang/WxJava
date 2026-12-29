package com.github.binarywang.wxpay.bean.parking;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 微信支付分停车服务 - 查询车牌服务开通信息应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012534043">查询车牌服务开通信息</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class PlateServiceResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 车牌号（必填）
   */
  @SerializedName("plate_number")
  private String plateNumber;

  /**
   * 车牌颜色（必填）
   */
  @SerializedName("plate_color")
  private String plateColor;

  /**
   * 车牌服务开通时间（选填，RFC3339 格式）
   */
  @SerializedName("service_open_time")
  private String serviceOpenTime;

  /**
   * 用户标识（必填）
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 车牌服务开通状态（必填）
   * <p>
   * NORMAL：正常服务；PAUSE：暂停服务；OUT_SERVICE：未开通。
   * </p>
   */
  @SerializedName("service_state")
  private String serviceState;
}
