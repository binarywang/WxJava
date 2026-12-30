package me.chanjar.weixin.cp.bean.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 收银台创建收款订单响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98045">创建收款订单</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "orderUrl")
public class WxCpTpPaytoolOpenOrderResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 收款订单号.
   */
  @SerializedName("order_id")
  private String orderId;

  /**
   * 收款订单链接.
   */
  @SerializedName("order_url")
  private String orderUrl;

  /**
   * 原价，单位分.
   */
  @SerializedName("origin_price")
  private Long originPrice;

  /**
   * 折后价，单位分.
   */
  @SerializedName("paid_price")
  private Long paidPrice;

  public static WxCpTpPaytoolOpenOrderResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpPaytoolOpenOrderResult.class);
  }
}
