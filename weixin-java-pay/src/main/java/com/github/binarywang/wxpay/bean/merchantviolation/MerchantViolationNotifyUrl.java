package com.github.binarywang.wxpay.bean.merchantviolation;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 存量商户平台处置通知的回调配置。 */
@Getter
@Setter
@Accessors(chain = true)
public class MerchantViolationNotifyUrl implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 未返回通知地址时为空。 */
  @SerializedName("notify_url")
  private String notifyUrl;
}
