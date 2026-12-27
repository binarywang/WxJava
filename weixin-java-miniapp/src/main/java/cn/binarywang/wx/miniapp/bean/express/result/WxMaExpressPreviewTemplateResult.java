package cn.binarywang.wx.miniapp.bean.express.result;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 面单模板预览结果。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaExpressPreviewTemplateResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 运单号。 */
  @SerializedName("waybill_id")
  private String waybillId;
  /** 经 Base64 编码的渲染结果。 */
  @SerializedName("rendered_waybill_template")
  private String renderedWaybillTemplate;
}
