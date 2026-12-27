package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 小程序各来源的服务器域名和实际生效域名。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenMaEffectiveDomainResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /** 公众平台配置。 */
  @SerializedName("mp_domain")
  private WxOpenMaDomainResult mpDomain;

  /** 第三方平台配置。 */
  @SerializedName("third_domain")
  private WxOpenMaDomainResult thirdDomain;

  /** 直接配置。 */
  @SerializedName("direct_domain")
  private WxOpenMaDomainResult directDomain;

  /** 最近一次提交或发布后生效。 */
  @SerializedName("effective_domain")
  private WxOpenMaDomainResult effectiveDomain;
}
