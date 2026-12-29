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
 * 极速开发票-获取抬头链接返回结果.
 * <p>
 * 适用于：
 * <ul>
 *   <li><a href="https://developers.weixin.qq.com/doc/service/api/invoice/name/api_invoicebizgetusertitleurl.html">录入抬头到用户微信</a></li>
 *   <li><a href="https://developers.weixin.qq.com/doc/service/api/invoice/name/api_invoicebizgetselecttitleurl.html">获取商户专属抬头链接</a></li>
 * </ul>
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
public class InvoiceTitleUrlResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 抬头确认链接或专属抬头链接
   */
  @SerializedName("url")
  private String url;

  public static InvoiceTitleUrlResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, InvoiceTitleUrlResult.class);
  }
}
