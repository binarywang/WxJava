package me.chanjar.weixin.mp.bean.invoice.fiscal;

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
 * 财政电子票据-获取授权页链接返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/FiscalReceipt/api_notaxinvoicegetauthurl.html">获取授权页链接</a>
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
public class BillAuthUrlResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 授权链接
   */
  @SerializedName("auth_url")
  private String authUrl;

  /**
   * 过期时间，单位为秒，授权链接会在一段时间之后过期
   */
  @SerializedName("expire_time")
  private Integer expireTime;

  public static BillAuthUrlResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, BillAuthUrlResult.class);
  }
}
