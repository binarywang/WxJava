package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 停车缴费服务 - 商户查费回调同步应答对象.
 * <p>
 * 商户处理查费请求后，需在 HTTP 200 响应包体中返回此 JSON，并在响应头 Authorization 中携带商户签名。
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4024070065">商户查费回调</a>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
@Accessors(chain = true)
public class ParkingQueryTransInfoReply implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 返回码（必填，SUCCESS / FAIL）
   */
  @SerializedName("code")
  private String code;

  /**
   * 返回信息（必填）
   */
  @SerializedName("message")
  private String message;

  /**
   * 当前入场单的总费用，单位：分（查费成功时必填）
   */
  @SerializedName("total_amount")
  private Long totalAmount;

  /**
   * 已停时长，单位：秒（查费成功时必填）
   */
  @SerializedName("parking_timestamp")
  private Long parkingTimestamp;

  /**
   * 停车状态（查费成功时必填，PARKING_STATUS_PARKING / PARKING_STATUS_NOT_PARKING）
   */
  @SerializedName("parking_state")
  private String parkingState;

  /**
   * 支付状态（查费成功时必填，PAY_STATUS_UNPAID / PAY_STATUS_PAID）
   */
  @SerializedName("pay_state")
  private String payState;

  /**
   * 免费待出场时间，秒级（选填）
   */
  @SerializedName("allowed_exit_timestamp")
  private Long allowedExitTimestamp;

  /**
   * 下一次跳价的价格，单位：分（选填）
   */
  @SerializedName("next_raise_price")
  private Long nextRaisePrice;

  /**
   * 下一次跳价的时间，秒级（选填）
   */
  @SerializedName("next_raise_timestamp")
  private Long nextRaiseTimestamp;

  /**
   * 当前应付费用，单位：分（查费成功时必填）
   */
  @SerializedName("payable_amount")
  private Long payableAmount;

  /**
   * 已支付费用，单位：分（查费成功时必填）
   */
  @SerializedName("paid_amount")
  private Long paidAmount;

  /**
   * 序列化为 JSON 字符串，供商户同步应答使用.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }
}
