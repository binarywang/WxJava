package me.chanjar.weixin.mp.bean.invoice.fiscal;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 财政电子票据-创建模板请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/FiscalReceipt/api_notaxinvoicecreatecard.html">创建财政电子票据模板</a>
 * 注：官方文档字段表省略了外层 {@code invoice_info} 包装对象，此处按官方请求示例及同源开票平台创建模板结构发送 {@code invoice_info}。
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class BillCardCreateRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 财政电子票据模板信息（必填）
   */
  @SerializedName("invoice_info")
  private InvoiceInfo invoiceInfo;

  /**
   * 快速构建创建模板请求.
   *
   * @param payee   收款方（开票方）全称
   * @param logoUrl 财政局 LOGO URL
   * @return 请求对象
   */
  public static BillCardCreateRequest of(String payee, String logoUrl) {
    return BillCardCreateRequest.builder()
      .invoiceInfo(InvoiceInfo.builder()
        .payee(payee)
        .baseInfo(BaseInfo.builder().logoUrl(logoUrl).build())
        .build())
      .build();
  }

  @Override
  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }

  /**
   * 财政电子票据模板主体信息.
   */
  @Data
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class InvoiceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 收款方（开票方）全称，显示在财政电子票据详情内（必填）
     */
    @SerializedName("payee")
    private String payee;

    /**
     * 财政电子票据基础信息（必填）
     */
    @SerializedName("base_info")
    private BaseInfo baseInfo;
  }

  /**
   * 财政电子票据基础信息.
   */
  @Data
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class BaseInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 财政局 LOGO URL（必填）
     */
    @SerializedName("logo_url")
    private String logoUrl;
  }
}
