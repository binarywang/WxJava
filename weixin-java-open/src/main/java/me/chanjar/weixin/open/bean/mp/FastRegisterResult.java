package me.chanjar.weixin.open.bean.mp;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 复用公众号资料快速注册小程序结果
 *
 * @author someone
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"authorizationCode"})
public class FastRegisterResult implements Serializable {
  private static final long serialVersionUID = 9046726183433147089L;

  /**
   * 小程序AppId
   */
  @SerializedName("appid")
  private String appId;

  /**
   * 授权码,然后请使用第三方平台的sdk获得授权, 参考: WxOpenService.getWxOpenComponentService().getQueryAuth( this.getAuthorizationCode() );
   */
  @SerializedName("authorization_code")
  private String authorizationCode;

  /**
   * 复用公众号微信认证小程序是否成功
   */
  @SerializedName("is_wx_verify_succ")
  private Boolean isWxVerifySucc;

  /**
   * 小程序是否和公众号关联成功
   */
  @SerializedName("is_link_succ")
  private Boolean isLinkSucc;

  public static FastRegisterResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, FastRegisterResult.class);
  }
}
