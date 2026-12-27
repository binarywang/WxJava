package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 设置商品券事件通知地址请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class SetNotifyConfigRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，事件通知地址。 */
  @SerializedName("notify_url")
  private String notifyUrl;
}
