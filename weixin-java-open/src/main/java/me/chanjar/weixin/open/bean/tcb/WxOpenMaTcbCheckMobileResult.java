package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台代授权小程序查询是否绑定手机号返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaTcbCheckMobileResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 是否绑定了手机号.
   */
  @SerializedName("has_mobile")
  private Boolean hasMobile;
}
