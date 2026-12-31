package com.binarywang.wxjava.store.bean.order;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 添加待认证手机号响应.
 *
 * @author WxJava
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_privatenumberaddphone.html">添加待认证的手机号</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"qrcodeUrl"})
public class PrivateNumberAddPhoneResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = 1L;

  /** 实名认证链接 */
  @JsonProperty("qrcode_url")
  private String qrcodeUrl;

  /** 认证状态：1=认证成功，2=认证失败，3=运营商审核中 */
  @JsonProperty("status")
  private Integer status;
}
