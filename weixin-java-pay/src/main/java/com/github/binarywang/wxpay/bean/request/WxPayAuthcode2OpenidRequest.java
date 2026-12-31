package com.github.binarywang.wxpay.bean.request;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import lombok.*;

import java.util.Map;

/**
 * <pre>
 * 授权码查询openid接口请求对象类
 * Created by Binary Wang on 2017-3-27.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"authCode"})
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@WxXmlAlias("xml")
public class WxPayAuthcode2OpenidRequest extends BaseWxPayRequest {

  /**
   * <pre>
   *     授权码
   *     auth_code
   *     是
   *     String(128)
   *     扫码支付授权码，设备读取用户微信中的条码或者二维码信息
   * </pre>
   */
  @WxXmlAlias("auth_code")
  private String authCode;

  @Override
  protected void checkConstraints() {
    // nothing to do
  }

  @Override
  protected void storeMap(Map<String, String> map) {
    map.put("auth_code", authCode);
  }

}
