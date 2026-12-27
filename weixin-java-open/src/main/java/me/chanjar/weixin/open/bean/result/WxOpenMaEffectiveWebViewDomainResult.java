package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/** 小程序各来源的业务域名和实际生效域名。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenMaEffectiveWebViewDomainResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /** 公众平台配置。 */
  @SerializedName("mp_webviewdomain")
  private List<String> mpWebViewDomain;

  /** 第三方平台配置。 */
  @SerializedName("third_webviewdomain")
  private List<String> thirdWebViewDomain;

  /** 直接配置。 */
  @SerializedName("direct_webviewdomain")
  private List<String> directWebViewDomain;

  /** 最近一次提交或发布后生效。 */
  @SerializedName("effective_webviewdomain")
  private List<String> effectiveWebViewDomain;
}
