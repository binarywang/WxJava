package com.github.binarywang.wxpay.bean.parking;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信支付分停车服务 - 扣费受理请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012534352">扣费受理</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class ParkingTransactionRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众账号ID（必填，未传时默认取配置中的 appId）
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 服务描述（必填）
   */
  @SerializedName("description")
  private String description;

  /**
   * 附加数据（选填）
   */
  @SerializedName("attach")
  private String attach;

  /**
   * 商户订单号（必填）
   */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /**
   * 交易场景（必填，目前支持 PARKING）
   */
  @SerializedName("trade_scene")
  private String tradeScene;

  /**
   * 订单优惠标记（选填）
   */
  @SerializedName("goods_tag")
  private String goodsTag;

  /**
   * 回调通知URL（必填，仅接受 HTTPS）
   */
  @SerializedName("notify_url")
  private String notifyUrl;

  /**
   * 分账标识（选填，Y：是；N：否）
   */
  @SerializedName("profit_sharing")
  private String profitSharing;

  /**
   * 订单金额信息（必填）
   */
  @SerializedName("amount")
  private Amount amount;

  /**
   * 停车场景信息（当 trade_scene 为 PARKING 时必填）
   */
  @SerializedName("parking_info")
  private ParkingInfo parkingInfo;

  /**
   * 订单金额
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单总金额，单位为分，只能为整数（必填）
     */
    @SerializedName("total")
    private Long total;

    /**
     * 货币类型（选填，目前仅支持 CNY）
     */
    @SerializedName("currency")
    private String currency;
  }

  /**
   * 停车场景信息
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class ParkingInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 入场ID（必填）
     */
    @SerializedName("parking_id")
    private String parkingId;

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
     * 入场时间（必填，RFC3339 格式）
     */
    @SerializedName("start_time")
    private String startTime;

    /**
     * 出场时间（必填，RFC3339 格式）
     */
    @SerializedName("end_time")
    private String endTime;

    /**
     * 停车场名称（必填）
     */
    @SerializedName("parking_name")
    private String parkingName;

    /**
     * 计费时长，单位为秒（必填）
     */
    @SerializedName("charging_duration")
    private Long chargingDuration;

    /**
     * 停车场设备ID（必填）
     */
    @SerializedName("device_id")
    private String deviceId;
  }
}
