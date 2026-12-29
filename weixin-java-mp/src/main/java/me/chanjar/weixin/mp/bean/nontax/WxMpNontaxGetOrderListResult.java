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
import java.util.List;

/**
 * 微信非税缴费-获取缴费订单列表返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxgetorderlist.html">获取缴费订单列表</a>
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
public class WxMpNontaxGetOrderListResult implements Serializable {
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
   * 已下单的订单 id 列表
   */
  @SerializedName("order_id_list")
  private List<String> orderIdList;

  /**
   * 已支付的订单 id
   */
  @SerializedName("paid_order_id")
  private String paidOrderId;

  public static WxMpNontaxGetOrderListResult fromJson(String json) {
    return WxMpGsonBuilder.create().fromJson(json, WxMpNontaxGetOrderListResult.class);
  }
}
