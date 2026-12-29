package me.chanjar.weixin.mp.bean.invoice.fiscal;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 财政电子票据-获取授权页链接请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/FiscalReceipt/api_notaxinvoicegetauthurl.html">获取授权页链接</a>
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
public class BillAuthUrlRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 财政局 id，需要找财政局提供（必填）
   */
  @SerializedName("s_pappid")
  private String sPappid;

  /**
   * 订单 id（必填）
   */
  @SerializedName("order_id")
  private String orderId;

  /**
   * 订单金额，以分为单位（必填）
   */
  @SerializedName("money")
  private Long money;

  /**
   * 时间戳，单位秒（必填）
   */
  @SerializedName("timestamp")
  private Long timestamp;

  /**
   * 开票来源（必填），web：公众号开票，app：app 开票
   */
  @SerializedName("source")
  private String source;

  /**
   * 授权成功后跳转页面（选填）
   */
  @SerializedName("redirect_url")
  private String redirectUrl;

  /**
   * Api_ticket；若不传则由 SDK 自动通过卡券 ticket 接口获取
   */
  @SerializedName("ticket")
  private String ticket;

  @Override
  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }
}
