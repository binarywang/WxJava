package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 解除小程序账号授权的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodDeauthorizeAppRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 被授权小程序 AppID。 */
  @SerializedName("authorized_appid")
  private String authorizedAppid;
}
