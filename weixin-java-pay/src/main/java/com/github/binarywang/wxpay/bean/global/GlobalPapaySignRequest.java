package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外委托代扣预签约，按签约渠道发送适用的字段。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalPapaySignRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 直连商户应用ID，默认取配置。 */
  @SerializedName("appid")
  private String appId;

  /** 机构应用ID，机构模式默认取配置。 */
  @SerializedName("sp_appid")
  private String spAppId;

  /** 机构模式必填，指定后采用机构模式。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** 机构模式可选，子商户应用ID。 */
  @SerializedName("sub_appid")
  private String subAppId;

  /** 协议模板ID，必填。 */
  @SerializedName("plan_id")
  private Integer planId;

  /** 商户侧唯一的签约协议号，必填。 */
  @SerializedName("out_contract_code")
  private String outContractCode;

  /** 展示名称，不做URL编码，不支持四字节字符。 */
  @SerializedName("user_display_name")
  private String userDisplayName;

  /** 签约成功通知HTTPS地址，必填。 */
  @SerializedName("success_notify_url")
  private String successNotifyUrl;

  /** 可选的RFC3339过期时间。 */
  @SerializedName("expired_time")
  private String expiredTime;

  /** 小程序、JSAPI必填，APP可选，机构模式传子商户下的标识。 */
  @SerializedName("openid")
  private String openId;

  /** H5必填，小程序、APP可选。 */
  @SerializedName("user_client_ip")
  private String userClientIp;

  /** 仅H5可指定返回的应用。 */
  @SerializedName("return_appid")
  private String returnAppId;

  /** H5、JSAPI、WEB可指定的签约后跳转地址。 */
  @SerializedName("return_url")
  private String returnUrl;
}
