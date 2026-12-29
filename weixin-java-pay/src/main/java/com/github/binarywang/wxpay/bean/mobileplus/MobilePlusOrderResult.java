package com.github.binarywang.wxpay.bean.mobileplus;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 高速手机+免密支付 - 申请扣款应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039068">手机+申请扣款</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class MobilePlusOrderResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 调用接口提交的公众账号ID
   */
  @SerializedName("appid")
  private String appid;
}
