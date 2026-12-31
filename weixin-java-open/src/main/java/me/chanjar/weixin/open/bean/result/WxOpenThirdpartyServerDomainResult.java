package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;

/**
 * 设置第三方平台服务器域名返回对象.
 *
 * @see <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/thirdparty-management/domain-mgnt/api_modifythirdpartyserverdomain.html">官方文档</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxOpenThirdpartyServerDomainResult extends WxOpenResult {
  private static final long serialVersionUID = 6409128374619283741L;

  /**
   * 目前生效的“全网发布版”第三方平台“小程序服务器域名”.
   */
  @SerializedName("published_wxa_server_domain")
  private String publishedWxaServerDomain;

  /**
   * 目前生效的“测试版”第三方平台“小程序服务器域名”.
   */
  @SerializedName("testing_wxa_server_domain")
  private String testingWxaServerDomain;

  /**
   * 未通过验证的域名.
   */
  @SerializedName("invalid_wxa_server_domain")
  private String invalidWxaServerDomain;

  public static WxOpenThirdpartyServerDomainResult fromJson(String json) {
    return WxOpenGsonBuilder.create().fromJson(json, WxOpenThirdpartyServerDomainResult.class);
  }
}
