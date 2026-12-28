package com.github.binarywang.wxpay.bean.businesscircle;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 商圈会员在场状态。 */
@Getter
@Setter
@Accessors(chain = true)
public class ParkingStatusRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 服务商模式必填。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** 品牌ID。 */
  @SerializedName("brandid")
  private Long brandId;

  @SerializedName("appid")
  private String appId;

  @SerializedName("openid")
  private String openId;

  /** 省份中文简称开头的车牌号。 */
  @SerializedName("plate_number")
  private String plateNumber;

  /** 入场IN或离场OUT。 */
  @SerializedName("state")
  private String state;

  /** 在场状态更新时间，RFC3339格式。 */
  @SerializedName("time")
  private String time;
}
