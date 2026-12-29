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
 * 电子发票开票平台-查询已上传的 PDF 文件返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_invoiceplatformgetpdf.html">查询已上传的PDF文件</a>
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
public class InvoicePdfQueryResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * PDF 下载地址，两个小时有效期
   */
  @SerializedName("pdf_url")
  private String pdfUrl;

  /**
   * pdf_url 过期时间，单位为秒（默认 7200 秒）
   */
  @SerializedName("pdf_url_expire_time")
  private Integer pdfUrlExpireTime;

  public static InvoicePdfQueryResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, InvoicePdfQueryResult.class);
  }
}
