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
 * 电子发票开票平台-更新发票卡券状态请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_invoicekpupdatainvoicestatus.html">更新发票卡券状态</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class InvoicePlatformUpdateStatusRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 发票卡券模板 card_id（必填）
   */
  @SerializedName("card_id")
  private String cardId;

  /**
   * 发票或财政电子票据 code（必填）
   */
  @SerializedName("code")
  private String code;

  /**
   * 发票报销状态（必填），例如 INVOICE_REIMBURSE_INIT、INVOICE_REIMBURSE_LOCK、
   * INVOICE_REIMBURSE_CLOSURE、INVOICE_REIMBURSE_CANCEL
   */
  @SerializedName("reimburse_status")
  private String reimburseStatus;

  @Override
  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }
}
