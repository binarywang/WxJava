package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 正式替换剧集的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodReplaceDramaMediaRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 剧目 ID。 */
  @SerializedName("drama_id")
  private Long dramaId;

  /** 当前剧集的媒体 ID。 */
  @SerializedName("old_media_id")
  private Long oldMediaId;

  /** 已通过替换审核的媒体 ID。 */
  @SerializedName("new_media_id")
  private Long newMediaId;
}
