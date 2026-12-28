package com.github.binarywang.wxpay.bean.deliveryplan;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 服务商投放计划回调配置。 */
@Getter
@Setter
@Accessors(chain = true)
public class DeliveryPlanNotifyUrl implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("notify_url")
  private String notifyUrl;
}
