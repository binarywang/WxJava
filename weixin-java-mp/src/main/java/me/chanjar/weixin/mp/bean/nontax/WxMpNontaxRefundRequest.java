package me.chanjar.weixin.mp.bean.nontax;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;

/**
 * 微信非税缴费-缴费订单退款请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxrefund.html">缴费订单退款</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class WxMpNontaxRefundRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众号 appid；未传时尝试从配置自动填充
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 订单号（必填）
   */
  @SerializedName("order_id")
  private String orderId;

  /**
   * 退款原因（必填）
   */
  @SerializedName("reason")
  private String reason;

  /**
   * 退款金额（单位为分），部分退款时必填
   */
  @SerializedName("refund_fee")
  private Long refundFee;

  /**
   * 退款单号（每笔部分退款唯一），部分退款时必填
   */
  @SerializedName("refund_out_id")
  private String refundOutId;

  @Override
  public String toJson() {
    return WxMpGsonBuilder.create().toJson(this);
  }
}
