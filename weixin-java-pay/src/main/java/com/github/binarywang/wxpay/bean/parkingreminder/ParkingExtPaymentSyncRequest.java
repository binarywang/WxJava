package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 停车缴费提醒服务 - 同步外部支付结果通知请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4020338487">同步外部支付结果通知</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class ParkingExtPaymentSyncRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商户支付订单号，必填，长度1~64字符
   */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /**
   * 费用明细列表，必填，至少一条
   */
  @SerializedName("fee_items")
  private List<FeeItem> feeItems;

  /**
   * 支付完成时间戳（秒级），必填
   */
  @SerializedName("pay_time")
  private Long payTime;

  /**
   * 微信停车场ID，选填，长度不超过64
   */
  @SerializedName("wx_parking_lot_id")
  private String wxParkingLotId;

  /**
   * 微信支付订单号，选填，长度不超过64
   */
  @SerializedName("wx_trade_no")
  private String wxTradeNo;

  /**
   * 外部支付费用明细项.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class FeeItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 费用类型，必填（EXT_PARKING_PAYMENT_FEE_TYPE_MONTHLY / EXT_PARKING_PAYMENT_FEE_TYPE_QUARTERLY / EXT_PARKING_PAYMENT_FEE_TYPE_MEMBER）
     */
    @SerializedName("fee_type")
    private String feeType;

    /**
     * 金额（单位：分），必填
     */
    @SerializedName("amount")
    private Long amount;
  }
}
