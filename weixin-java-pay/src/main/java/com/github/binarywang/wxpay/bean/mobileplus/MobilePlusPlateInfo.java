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
 * 高速手机+免密支付 - 车牌信息.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039012">手机+预签约</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"plateNo"})
public class MobilePlusPlateInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 车牌号（仅包含省份简称和车牌号码），必填，长度不超过32
   */
  @SerializedName("plate_no")
  private String plateNo;

  /**
   * 车牌颜色，必填（BLUE / YELLOW / BLACK / WHITE / GREEN / LIMEGREEN）
   */
  @SerializedName("plate_color")
  private String plateColor;

  /**
   * 车辆类型，必填（CAR / TRUCK）
   */
  @SerializedName("car_type")
  private String carType;
}
