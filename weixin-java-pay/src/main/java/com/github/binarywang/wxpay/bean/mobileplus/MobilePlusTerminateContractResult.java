package com.github.binarywang.wxpay.bean.mobileplus;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 高速手机+免密支付 - 申请解约应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039052">申请解约</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class MobilePlusTerminateContractResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 错误文案（仅失败时返回错误描述，成功不返回或为空）
   */
  @SerializedName("error_message")
  private String errorMessage;
}
