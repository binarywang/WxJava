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
 * 高速手机+免密支付 - 申请解约请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039052">申请解约</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"openid"})
public class MobilePlusTerminateContractRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 用户标识，必填，长度不超过128
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 签约协议号，必填，长度不超过32
   */
  @SerializedName("contract_no")
  private String contractNo;

  /**
   * 解约场景，选填（MERCHANT_TERMINATE）
   */
  @SerializedName("terminate_scene")
  private String terminateScene;
}
