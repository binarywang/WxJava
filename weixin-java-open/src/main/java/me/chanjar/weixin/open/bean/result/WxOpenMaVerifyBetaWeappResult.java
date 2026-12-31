package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;

/**
 * 试用小程序快速转正结果.
 *
 * @see <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/register-management/fast-regist-beta/api_verfifybetaminiprogram.html">官方文档</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"authorizedUrl"})
public class WxOpenMaVerifyBetaWeappResult extends WxOpenResult {
  private static final long serialVersionUID = 7819203847102938475L;

  /**
   * 新版本转正认证链接（new_version=true 时返回）.
   */
  @SerializedName("authorized_url")
  private String authorizedUrl;

  public static WxOpenMaVerifyBetaWeappResult fromJson(String json) {
    return WxOpenGsonBuilder.create().fromJson(json, WxOpenMaVerifyBetaWeappResult.class);
  }
}
