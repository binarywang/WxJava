package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 解除剧目播放授权的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodDeauthorizeDramaRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 待解除授权的剧目 ID 列表。 */
  @SerializedName("drama_id")
  private List<Long> dramaIds;

  /** 被授权小程序 AppID。 */
  @SerializedName("authorized_appid")
  private String authorizedAppid;
}
