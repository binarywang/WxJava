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
 * 微信非税缴费-下载缴费对帐单请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxdownloadbill.html">下载缴费对帐单</a>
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
public class WxMpNontaxDownloadBillRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众号 appid；未传时尝试从配置自动填充
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 商户号（必填）
   */
  @SerializedName("mch_id")
  private String mchId;

  /**
   * 对账单日期，格式：YYYYMMDD，如 20170903（必填）
   */
  @SerializedName("bill_date")
  private String billDate;

  /**
   * 对账单类型（选填）：ALL 返回当日所有订单信息（默认值）；SUCCESS 返回当日成功支付的订单；REFUND 返回当日退款订单
   */
  @SerializedName("bill_type")
  private String billType;

  @Override
  public String toJson() {
    return WxMpGsonBuilder.create().toJson(this);
  }
}
