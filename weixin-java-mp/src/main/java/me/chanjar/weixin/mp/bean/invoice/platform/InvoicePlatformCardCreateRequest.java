package me.chanjar.weixin.mp.bean.invoice.platform;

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
 * 电子发票开票平台-创建发票卡券模板请求参数.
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
public class InvoicePlatformCardCreateRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 发票模板对象（必填）
   */
  @SerializedName("invoice_info")
  private InvoiceInfo invoiceInfo;

  @Override
  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }

  /**
   * 发票模板对象.
   */
  @Data
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class InvoiceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 发票卡券模板基础信息（必填）
     */
    @SerializedName("base_info")
    private BaseInfo baseInfo;

    /**
     * 收款方（开票方）全称，显示在发票详情内（必填）
     */
    @SerializedName("payee")
    private String payee;

    /**
     * 发票类型（必填），例如：广东省增值税普通发票
     */
    @SerializedName("type")
    private String type;
  }

  /**
   * 发票卡券模板基础信息.
   */
  @Data
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class BaseInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 发票商家 LOGO（必填）
     */
    @SerializedName("logo_url")
    private String logoUrl;

    /**
     * 收款方（显示在列表），上限 9 个汉字（必填）
     */
    @SerializedName("title")
    private String title;

    /**
     * 开票平台自定义入口名称，长度限制在 5 个汉字内（选填）
     */
    @SerializedName("custom_url_name")
    private String customUrlName;

    /**
     * 开票平台自定义入口跳转外链的地址链接（选填）
     */
    @SerializedName("custom_url")
    private String customUrl;

    /**
     * 显示在入口右侧的 tips，长度限制在 6 个汉字内（选填）
     */
    @SerializedName("custom_url_sub_title")
    private String customUrlSubTitle;

    /**
     * 营销场景的自定义入口（选填）
     */
    @SerializedName("promotion_url_name")
    private String promotionUrlName;

    /**
     * 营销入口跳转外链的地址链接（选填）
     */
    @SerializedName("promotion_url")
    private String promotionUrl;

    /**
     * 营销入口右侧 tips，长度限制在 6 个汉字内（选填）
     */
    @SerializedName("promotion_url_sub_title")
    private String promotionUrlSubTitle;
  }
}
