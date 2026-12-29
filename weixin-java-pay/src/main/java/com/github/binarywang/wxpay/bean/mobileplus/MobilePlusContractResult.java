package com.github.binarywang.wxpay.bean.mobileplus;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 高速手机+免密支付 - 签约关系详情应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039016">通过签约协议号查询签约</a>
 * </p>
 */
@Data
@NoArgsConstructor
@ToString(exclude = {"openid", "plate"})
public class MobilePlusContractResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 签约协议号
   */
  @SerializedName("contract_no")
  private String contractNo;

  /**
   * 公众账号ID
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 用户标识
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 签约方案ID
   */
  @SerializedName("plan_id")
  private String planId;

  /**
   * 签约状态（NOT_SIGNED / SIGNED / TERMINATED）
   */
  @SerializedName("contract_state")
  private String contractState;

  /**
   * 签约时间（RFC 3339）
   */
  @SerializedName("create_time")
  private String createTime;

  /**
   * 商户侧签约号
   */
  @SerializedName("out_contract_no")
  private String outContractNo;

  /**
   * 解约时间（RFC 3339）
   */
  @SerializedName("cancel_time")
  private String cancelTime;

  /**
   * 签约车牌信息
   */
  @SerializedName("plate")
  private MobilePlusPlateInfo plate;

  /**
   * 车牌绑定时间（RFC 3339）
   */
  @SerializedName("plate_bind_time")
  private String plateBindTime;
}
