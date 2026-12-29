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
 * 极速开发票-获取商户专属抬头链接请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/name/api_invoicebizgetselecttitleurl.html">获取商户专属抬头链接</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceSelectTitleUrlRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 附加字段，用户提交发票时会发给商户（选填）
   */
  @SerializedName("attach")
  private String attach;

  /**
   * 将商户名称显示给用户看（选填）
   */
  @SerializedName("biz_name")
  private String bizName;

  @Override
  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }
}
