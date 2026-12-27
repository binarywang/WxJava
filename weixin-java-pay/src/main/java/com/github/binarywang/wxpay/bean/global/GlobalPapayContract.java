package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外委托代扣协议详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalPapayContract implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("mchid")
  private String mchId;

  @SerializedName("appid")
  private String appId;

  @SerializedName("sp_mchid")
  private String spMchId;

  @SerializedName("sub_mchid")
  private String subMchId;

  @SerializedName("sp_appid")
  private String spAppId;

  @SerializedName("sub_appid")
  private String subAppId;

  @SerializedName("contract_id")
  private String contractId;

  @SerializedName("plan_id")
  private Integer planId;

  @SerializedName("out_contract_code")
  private String outContractCode;

  @SerializedName("user_display_name")
  private String userDisplayName;

  /** 协议状态，SIGNED表示已签约。 */
  @SerializedName("state")
  private String state;

  @SerializedName("signed_time")
  private String signedTime;

  @SerializedName("terminated_time")
  private String terminatedTime;

  /** USER、MERCHANT或PLATFORM。 */
  @SerializedName("termination_mode")
  private String terminationMode;

  @SerializedName("termination_note")
  private String terminationNote;

  @SerializedName("openid")
  private String openId;
}
