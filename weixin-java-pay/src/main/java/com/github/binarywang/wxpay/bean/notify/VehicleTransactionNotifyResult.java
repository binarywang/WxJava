package com.github.binarywang.wxpay.bean.notify;

import com.github.binarywang.wxpay.bean.parking.ParkingTransactionResult;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 微信支付分停车服务 - 订单支付结果通知结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012284311">订单支付结果通知</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012284313">服务商订单支付结果通知</a>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"rawData"})
@NoArgsConstructor
public class VehicleTransactionNotifyResult implements Serializable,
  WxPayBaseNotifyV3Result<ParkingTransactionResult> {
  private static final long serialVersionUID = 1L;

  /**
   * 源数据
   */
  private OriginNotifyResponse rawData;

  /**
   * 解密后的订单结果数据
   */
  private ParkingTransactionResult result;
}
