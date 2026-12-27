package cn.binarywang.wx.miniapp.bean.express.request;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 预览电子面单模板的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressPreviewTemplateRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 运单号。 */
  @SerializedName("waybill_id")
  private String waybillId;
  /** 经 Base64 编码的面单 HTML 模板。 */
  @SerializedName("waybill_template")
  private String waybillTemplate;
  /** 下单事件中的面单数据。 */
  @SerializedName("waybill_data")
  private String waybillData;
  /** 商户下单数据。 */
  private WxMaExpressAddOrderRequest custom;
  /** 需提供分单策略时使用的商户下单数据。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class CustomOrder extends WxMaExpressAddOrderRequest {
    private static final long serialVersionUID = 1L;

    /** 分单策略，0 为网点签约，1 为总部签约。仅部分运力支持。 */
    @SerializedName("take_mode")
    private Integer takeMode;
  }
}
