package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 提交剧集替换审核的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodSubmitReplaceMediasRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 剧目 ID。 */
  @SerializedName("drama_id")
  private Long dramaId;

  /** 待审核的剧集替换列表。 */
  @SerializedName("replace_media_list")
  private List<MediaReplacement> replaceMediaList;

  /** 旧剧集与新剧集的对应关系。 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class MediaReplacement implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 旧剧集的媒体 ID。 */
    @SerializedName("old")
    private Long oldMedia;

    /** 新剧集的媒体 ID。 */
    @SerializedName("new")
    private Long newMedia;
  }
}
