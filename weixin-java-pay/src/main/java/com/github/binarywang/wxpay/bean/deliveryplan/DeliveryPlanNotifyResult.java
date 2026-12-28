package com.github.binarywang.wxpay.bean.deliveryplan;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayBaseNotifyV3Result;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/** 投放计划状态变更通知的原始通知和解密结果。 */
@Getter
@Setter
public class DeliveryPlanNotifyResult implements WxPayBaseNotifyV3Result<DeliveryPlanEvent>, Serializable {
  private static final long serialVersionUID = 1L;

  private OriginNotifyResponse rawData;
  private DeliveryPlanEvent result;
}
