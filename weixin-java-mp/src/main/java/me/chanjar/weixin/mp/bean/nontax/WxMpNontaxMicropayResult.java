package me.chanjar.weixin.mp.bean.nontax;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;

/**
 * 微信非税缴费-提交刷卡支付返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxmicropay.html">提交刷卡支付</a>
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
public class WxMpNontaxMicropayResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 返回码
   */
  @SerializedName("errcode")
  private Integer errcode;

  /**
   * 返回码描述
   */
  @SerializedName("errmsg")
  private String errmsg;

  /**
   * 订单号
   */
  @SerializedName("order_id")
  private String orderId;

  public static WxMpNontaxMicropayResult fromJson(String json) {
    return WxMpGsonBuilder.create().fromJson(json, WxMpNontaxMicropayResult.class);
  }
}
