package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 事件通知配置。 */
@Getter
@Setter
@Accessors(chain = true)
public class CouponNotifyConfig implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 事件通知地址。 */
  @SerializedName("notify_url")
  private String notifyUrl;

  @SerializedName("update_time")
  private String updateTime;
}
