package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;

/**
 * 设置第三方平台业务域名返回对象.
 *
 * @see <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/thirdparty-management/domain-mgnt/api_modifythirdpartyjumpdomain.html">官方文档</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxOpenThirdpartyJumpDomainResult extends WxOpenResult {
  private static final long serialVersionUID = 6409128374619283742L;

  /**
   * 目前生效的“全网发布版”第三方平台“小程序业务域名”.
   */
  @SerializedName("published_wxa_jump_h5_domain")
  private String publishedWxaJumpH5Domain;

  /**
   * 目前生效的“测试版”第三方平台“小程序业务域名”.
   */
  @SerializedName("testing_wxa_jump_h5_domain")
  private String testingWxaJumpH5Domain;

  /**
   * 未通过验证的域名.
   */
  @SerializedName("invalid_wxa_jump_h5_domain")
  private String invalidWxaJumpH5Domain;

  public static WxOpenThirdpartyJumpDomainResult fromJson(String json) {
    return WxOpenGsonBuilder.create().fromJson(json, WxOpenThirdpartyJumpDomainResult.class);
  }
}
