package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 为小程序增加账号授权的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodAuthorizeAppRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 被授权小程序 AppID。 */
  @SerializedName("authorized_appid")
  private String authorizedAppid;

  /** 授权到期时间戳，省略或为 0 时表示长期有效。 */
  @SerializedName("authz_expire_time")
  private Long authzExpireTime;
}
