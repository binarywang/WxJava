package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 停车缴费提醒服务 - 查询停车场信息应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4023070758">查询停车场信息</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class ParkingLotQueryResult implements Serializable {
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
   * 微信停车场ID
   */
  @SerializedName("wx_parking_lot_id")
  private String wxParkingLotId;

  /**
   * 商户停车场ID
   */
  @SerializedName("out_parking_lot_id")
  private String outParkingLotId;

  /**
   * 停车场名称
   */
  @SerializedName("parking_lot_name")
  private String parkingLotName;

  /**
   * 停车场地址
   */
  @SerializedName("parking_lot_address")
  private String parkingLotAddress;

  /**
   * 商家支付小程序appid
   */
  @SerializedName("payment_mini_prog_appid")
  private String paymentMiniProgAppid;

  /**
   * 商家支付小程序path
   */
  @SerializedName("payment_mini_prog_path")
  private String paymentMiniProgPath;

  /**
   * 商家停车订单小程序appid
   */
  @SerializedName("parking_order_mini_prog_appid")
  private String parkingOrderMiniProgAppid;

  /**
   * 商家停车订单小程序path
   */
  @SerializedName("parking_order_mini_prog_path")
  private String parkingOrderMiniProgPath;

  /**
   * 停车场开启状态（ENABLED_STATE_UNKNOWN / ENABLED_STATE_NOT_ENABLED / ENABLED_STATE_ENABLED / ENABLED_STATE_OFFLINE）
   */
  @SerializedName("enabled_state")
  private String enabledState;

  /**
   * 状态原因说明
   */
  @SerializedName("reason")
  private String reason;
}
