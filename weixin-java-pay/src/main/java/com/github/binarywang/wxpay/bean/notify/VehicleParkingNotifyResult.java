package com.github.binarywang.wxpay.bean.notify;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 微信支付分停车服务 - 停车入场状态变更通知结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012284177">停车入场状态变更通知</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012284175">服务商停车入场状态变更通知</a>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"rawData"})
@NoArgsConstructor
public class VehicleParkingNotifyResult implements Serializable,
  WxPayBaseNotifyV3Result<VehicleParkingNotifyResult.DecryptNotifyResult> {
  private static final long serialVersionUID = 1L;

  /**
   * 源数据
   */
  private OriginNotifyResponse rawData;

  /**
   * 解密后的数据
   */
  private DecryptNotifyResult result;

  /**
   * 解密后的停车入场状态变更数据
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"plateNumber"})
  @NoArgsConstructor
  public static class DecryptNotifyResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 调用接口提交的商户号（必填）
     */
    @SerializedName("sp_mchid")
    private String spMchid;

    /**
     * 调用接口提交的子商户号（服务商模式必填）
     */
    @SerializedName("sub_mchid")
    private String subMchid;

    /**
     * 车主服务为商户分配的入场ID（必填）
     */
    @SerializedName("parking_id")
    private String parkingId;

    /**
     * 商户侧入场标识ID（必填）
     */
    @SerializedName("out_parking_no")
    private String outParkingNo;

    /**
     * 车牌号（必填）
     */
    @SerializedName("plate_number")
    private String plateNumber;

    /**
     * 车牌颜色（必填）
     */
    @SerializedName("plate_color")
    private String plateColor;

    /**
     * 入场时间（必填）
     */
    @SerializedName("start_time")
    private String startTime;

    /**
     * 所在停车位车场的名称（必填）
     */
    @SerializedName("parking_name")
    private String parkingName;

    /**
     * 停车场的免费停车时长，单位为秒（必填）
     */
    @SerializedName("free_duration")
    private Long freeDuration;

    /**
     * 本次入场车牌的服务状态（必填）
     * <p>
     * NORMAL：正常状态；BLOCKED：不可用状态。
     * </p>
     */
    @SerializedName("parking_state")
    private String parkingState;

    /**
     * 不可用服务状态描述（选填）
     * <p>
     * parking_state 为 BLOCKED 时返回，取值如 PAUSE、OVERDUE、REMOVE。
     * </p>
     */
    @SerializedName("blocked_state_description")
    private String blockedStateDescription;

    /**
     * 状态变更的发生时间（必填）
     */
    @SerializedName("state_update_time")
    private String stateUpdateTime;
  }
}
