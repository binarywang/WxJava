package com.github.binarywang.wxpay.bean.brandcard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 交易连接商家名片规则，收银类平台小程序须同时指定AppID和收款商户号。 */
@Getter
@Setter
@Accessors(chain = true)
public class BrandCardLink implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("brand_id")
  private String brandId;

  /** MINI_PROGRAM、APP、PAYMENT_CODE或PAYMENT_SCORE。 */
  @SerializedName("payment_scene")
  private String paymentScene;

  /** 小程序和APP支付必填。 */
  @SerializedName("appid")
  private String appid;

  /** 付款码或收银类小程序支付必填。 */
  @SerializedName("card_link_mchid")
  private String cardLinkMchid;

  /** 支付分服务ID，32位数字。 */
  @SerializedName("service_id")
  private String serviceId;
}
