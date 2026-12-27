package com.github.binarywang.wxpay.bean.result.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 境外微信支付方式
 * Overseas WeChat Pay trade types with global endpoints
 *
 * @author Binary Wang
 */
@Getter
@AllArgsConstructor
public enum GlobalTradeTypeEnum {
  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013014223">APP</a>
   */
  APP("/v3/global/transactions/app"),
  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013014150">JSAPI 或 小程序</a>
   */
  JSAPI("/v3/global/transactions/jsapi"),
  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013013953">NATIVE</a>
   */
  NATIVE("/v3/global/transactions/native"),
  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013014399">H5</a>
   */
  H5("/v3/global/transactions/mweb");

  /**
   * 境外下单url
   */
  private final String url;
}
