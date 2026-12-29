package me.chanjar.weixin.mp.bean.invoice.platform;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 电子发票开票平台-上传发票 PDF 返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_invoiceplatformsetpdf.html">上传发票PDF</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class InvoicePdfUploadResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 64 位整数字符串，在插卡时用于关联 PDF 和发票卡券，有效期 3 天
   */
  @SerializedName("s_media_id")
  private String sMediaId;

  public static InvoicePdfUploadResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, InvoicePdfUploadResult.class);
  }
}
