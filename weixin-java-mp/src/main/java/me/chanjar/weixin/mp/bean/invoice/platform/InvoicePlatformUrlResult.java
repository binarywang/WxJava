package me.chanjar.weixin.mp.bean.invoice.platform;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 电子发票开票平台-获取开票平台识别码返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_setinvoiceurl.html">获取开票平台识别码</a>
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
public class InvoicePlatformUrlResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 该开票平台专用的授权链接，包含 s_pappid 参数
   */
  @SerializedName("invoice_url")
  private String invoiceUrl;

  public static InvoicePlatformUrlResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, InvoicePlatformUrlResult.class);
  }
}
