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
 * 电子发票开票平台-创建发票卡券模板返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_invoiceplatformcreatecard.html">创建发票卡券模板</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class InvoicePlatformCardCreateResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 发票卡券模板的编号
   */
  @SerializedName("card_id")
  private String cardId;

  public static InvoicePlatformCardCreateResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, InvoicePlatformCardCreateResult.class);
  }
}
