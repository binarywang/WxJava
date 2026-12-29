package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 增加剧目播放授权的请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/minidrama/authorizedrama/api_authorizedrama.html">增加剧目授权</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodAuthorizeDramaRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 授权的剧目 ID 列表。 */
  @SerializedName("drama_id")
  private List<Long> dramaIds;

  /** 被授权方小程序 AppID。 */
  @SerializedName("authorized_appid")
  private String authorizedAppid;

  /** 授权到期时间（秒级时间戳）；不传或传 0 表示永久有效，指定时长不能小于 7 天。 */
  @SerializedName("authz_expire_time")
  private Long authzExpireTime;
}
