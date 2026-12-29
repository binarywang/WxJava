package com.github.binarywang.wxpay.bean.mobileplus;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 高速手机+免密支付 - 预签约请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039012">手机+预签约</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"openid", "plate"})
public class MobilePlusPreSignRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众账号ID，必填，长度不超过32
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 用户标识，必填，长度不超过128
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 签约方案ID，必填，长度不超过32
   */
  @SerializedName("plan_id")
  private String planId;

  /**
   * 商户侧合同号，必填，长度不超过64
   */
  @SerializedName("out_contract_code")
  private String outContractCode;

  /**
   * 回调通知地址（HTTPS），必填，长度不超过256
   */
  @SerializedName("notify_url")
  private String notifyUrl;

  /**
   * 签约场景，选填（MINIPROGRAM / APP）
   */
  @SerializedName("sign_scene")
  private String signScene;

  /**
   * 签约车牌信息，必填
   */
  @SerializedName("plate")
  private MobilePlusPlateInfo plate;
}
