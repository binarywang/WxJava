package com.github.binarywang.wxpay.bean.marketing;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 查询代金券消息通知地址返回结果对象.
 * <pre>
 *   文档地址：https://pay.weixin.qq.com/doc/v3/merchant/4012464070
 * </pre>
 */
@NoArgsConstructor
@Data
public class FavorCallbacksGetResult implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 商户号.
   */
  @SerializedName("mchid")
  private String mchid;

  /**
   * 通知地址.
   */
  @SerializedName("notify_url")
  private String notifyUrl;

  /**
   * 公众账号ID（选填）.
   */
  @SerializedName("appid")
  private String appid;
}
