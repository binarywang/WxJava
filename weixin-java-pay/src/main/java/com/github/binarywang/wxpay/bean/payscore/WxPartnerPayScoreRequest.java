package com.github.binarywang.wxpay.bean.payscore;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

/**
 * 微信支付分请求参数（普通服务商）
 *
 * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4013138534">服务商创建支付分订单</a>
 */
@Getter
@Setter
@ToString(callSuper = true, exclude = {"subOpenid", "subMchid"})
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class WxPartnerPayScoreRequest extends WxPayScoreRequest {
  private static final long serialVersionUID = 6269843192878112955L;

  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }

  /**
   * 子商户appid
   */
  @SerializedName("sub_appid")
  private String subAppid;

  /**
   * 子商户mchid
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 子商户公众号下的用户表示sub_openid
   * 微信用户在子商户公众号sub_appid下的唯一标识；
   * need_user_confirm为false时，1. openid与sub_openid必须填写并且只能填写一个 2. 如果填写了sub_openid，那么sub_appid必填
   */
  @SerializedName("sub_openid")
  private String subOpenid;

  /**
   * [收付通子商户申请绑定支付分服务]的商户系统内部服务订单号
   */
  @SerializedName("out_apply_no")
  private String outApplyNo;

  /**
   * [收付通子商户申请绑定支付分服务]的绑定结果通知地址
   */
  @SerializedName("result_notify_url")
  private String resultNotifyUrl;

}
