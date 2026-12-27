package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** We 分析服务商登录配置。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenWeDataLoginConfigResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /** 服务商AppID。 */
  @SerializedName("component_appid")
  private String componentAppId;

  /** 服务商昵称。 */
  @SerializedName("component_nickname")
  private String componentNickname;

  /** 登录态反查地址。 */
  @SerializedName("recheck_url")
  private String recheckUrl;

  /** 关联小程序。 */
  @SerializedName("appinfo")
  private List<AssociatedApp> appInfo;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AssociatedApp implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 小程序AppID。 */
    @SerializedName("appid")
    private String appId;

    /** 小程序昵称。 */
    @SerializedName("nickname")
    private String nickname;
  }

  @Override
  public String toString() {
    return "WxOpenWeDataLoginConfigResult(errcode=" + errcode + ")";
  }
}
