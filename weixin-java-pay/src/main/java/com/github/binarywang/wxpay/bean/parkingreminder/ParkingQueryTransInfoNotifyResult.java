package com.github.binarywang.wxpay.bean.parkingreminder;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayBaseNotifyV3Result;
import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 停车缴费服务 - 商户查费回调通知结果（PARKING_FEE.QUERY_TRANS_INFO）.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4024070065">商户查费回调</a>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"rawData"})
@NoArgsConstructor
public class ParkingQueryTransInfoNotifyResult
  implements Serializable, WxPayBaseNotifyV3Result<ParkingQueryTransInfoNotifyResult.DecryptNotifyResult> {
  private static final long serialVersionUID = 1L;

  /**
   * 回调通知原始数据（包含密文等，不在 toString() 输出）
   */
  private OriginNotifyResponse rawData;

  /**
   * 解密后的查费请求业务数据
   */
  private DecryptNotifyResult result;

  /**
   * 解密后的查费请求参数详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"plateNumber"})
  @NoArgsConstructor
  public static class DecryptNotifyResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商户停车单号（必填）
     */
    @SerializedName("out_serial_number")
    private String outSerialNumber;

    /**
     * 车牌号（选填，不在 toString() 输出）
     */
    @SerializedName("plate_number")
    private String plateNumber;

    /**
     * 商户停车场 ID（选填）
     */
    @SerializedName("out_parking_id")
    private String outParkingId;
  }
}
