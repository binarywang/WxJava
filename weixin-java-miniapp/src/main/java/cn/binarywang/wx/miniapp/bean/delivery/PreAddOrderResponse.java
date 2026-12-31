package cn.binarywang.wx.miniapp.bean.delivery;

import cn.binarywang.wx.miniapp.bean.delivery.base.WxMaDeliveryBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 微信小程序即时配送 预下配送单接口 响应参数.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_preaddorder.html">预下配送单</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"deliveryToken"})
@Accessors(chain = true)
public class PreAddOrderResponse extends WxMaDeliveryBaseResponse implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 实际运费(单位：元)，运费减去优惠券费用.
   */
  @SerializedName("fee")
  private BigDecimal fee;

  /**
   * 运费(单位：元).
   */
  @SerializedName("deliverfee")
  private BigDecimal deliverFee;

  /**
   * 优惠券费用(单位：元).
   */
  @SerializedName(value = "couponFee", alternate = {"couponfee"})
  private BigDecimal couponFee;

  /**
   * 小费(单位：元).
   */
  @SerializedName("tips")
  private BigDecimal tips;

  /**
   * 保价费(单位：元).
   */
  @SerializedName(value = "insurancefee", alternate = {"insurancfee"})
  private BigDecimal insuranceFee;

  /**
   * 配送距离(单位：米).
   */
  @SerializedName("distance")
  private BigDecimal distance;

  /**
   * 配送公司可以返回此字段，当用户下单时候带上这个字段，保证在一段时间内运费不变.
   */
  @SerializedName("delivery_token")
  private String deliveryToken;

  /**
   * 预计骑手接单时间，单位秒，比如5分钟，就填300, 无法预计填0.
   */
  @SerializedName("dispatch_duration")
  private BigDecimal dispatchDuration;
}
