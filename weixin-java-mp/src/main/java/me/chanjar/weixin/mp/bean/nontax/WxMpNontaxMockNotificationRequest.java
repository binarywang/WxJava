package me.chanjar.weixin.mp.bean.nontax;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;

/**
 * 微信非税缴费-模拟支付结果通知请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxmocknotification.html">模拟支付结果通知</a>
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
public class WxMpNontaxMockNotificationRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众号 appid；未传时尝试从配置自动填充
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 接收通知的 url（必填）
   */
  @SerializedName("url")
  private String url;

  /**
   * 协议版本号，默认为 1（必填）
   */
  @SerializedName("version")
  @Builder.Default
  private Integer version = 1;

  @Override
  public String toJson() {
    return WxMpGsonBuilder.create().toJson(this);
  }
}
