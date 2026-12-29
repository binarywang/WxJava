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
 * 高速手机+免密支付 - 高速通行场景信息.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039068">手机+申请扣款</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"plateNumber"})
public class MobilePlusSceneInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 车牌号（仅包含省份和车牌号码），必填，长度不超过32
   */
  @SerializedName("plate_number")
  private String plateNumber;

  /**
   * 车牌颜色，必填（BLUE / YELLOW / BLACK / WHITE / GREEN / LIMEGREEN）
   */
  @SerializedName("plate_color")
  private String plateColor;

  /**
   * 入站时间（RFC 3339），必填，长度不超过32
   */
  @SerializedName("start_time")
  private String startTime;

  /**
   * 出站时间（RFC 3339），必填，长度不超过32
   */
  @SerializedName("end_time")
  private String endTime;

  /**
   * 通道类型，选填（MOBILE_PLUS）
   */
  @SerializedName("channel_type")
  private String channelType;

  /**
   * 车辆类型，必填（CAR / TRUCK）
   */
  @SerializedName("car_type")
  private String carType;

  /**
   * 入口名称，必填，长度不超过96
   */
  @SerializedName("entrance")
  private String entrance;

  /**
   * 出口名称，必填，长度不超过96
   */
  @SerializedName("exit")
  private String exit;

  /**
   * 承载人数，选填
   */
  @SerializedName("carrying_capacity")
  private Long carryingCapacity;

  /**
   * 荷载范围（格式为数字-数字），选填，长度不超过32
   */
  @SerializedName("carrying_range")
  private String carryingRange;

  /**
   * 场景信息外层包装.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  @ToString(exclude = {"mobilePlusInfo"})
  public static class Wrapper implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 高速手机+场景信息，必填
     */
    @SerializedName("mobile_plus_info")
    private MobilePlusSceneInfo mobilePlusInfo;
  }
}
