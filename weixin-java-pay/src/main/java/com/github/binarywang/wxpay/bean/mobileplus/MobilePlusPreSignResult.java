package com.github.binarywang.wxpay.bean.mobileplus;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 高速手机+免密支付 - 预签约应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039012">手机+预签约</a>
 * </p>
 */
@Data
@NoArgsConstructor
@ToString(exclude = {"preSignToken"})
public class MobilePlusPreSignResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 预签约码，长度不超过64
   */
  @SerializedName("pre_sign_token")
  private String preSignToken;
}
