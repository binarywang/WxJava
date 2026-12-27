package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 境外委托代扣签约或解约事件。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalPapayContractEvent implements Serializable {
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

  @SerializedName("out_contract_code")
  private String outContractCode;

  @SerializedName("contract_id")
  private String contractId;

  @SerializedName("plan_id")
  private Integer planId;

  @SerializedName("openid")
  private String openId;

  /** 解约方式。 */
  @SerializedName("contract_termination_mode")
  private String contractTerminationMode;

  @SerializedName("contract_expire_time")
  private String contractExpireTime;

  @SerializedName("operate_time")
  private String operateTime;
}
