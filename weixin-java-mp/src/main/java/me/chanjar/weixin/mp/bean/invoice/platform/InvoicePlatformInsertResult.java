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
 * 电子发票开票平台-将电子发票卡券插入用户卡包返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_insertinvoice.html">将电子发票卡券插入用户卡包</a>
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
public class InvoicePlatformInsertResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 发票 code
   */
  @SerializedName("code")
  private String code;

  /**
   * 获得发票用户的 openid
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 只有在用户将公众号绑定到微信开放平台账号后才会出现该字段
   */
  @SerializedName("unionid")
  private String unionid;

  public static InvoicePlatformInsertResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, InvoicePlatformInsertResult.class);
  }
}
