package me.chanjar.weixin.cp.bean.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 数据与智能专区高级接口下单购买响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/101395">下单购买</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "orderId")
public class WxCpTpAdvancedApiCreateOrderResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 订单号.
   */
  @SerializedName("order_id")
  private String orderId;

  public static WxCpTpAdvancedApiCreateOrderResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpAdvancedApiCreateOrderResult.class);
  }
}
