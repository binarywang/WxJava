package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/** 设置推荐短剧。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaDramaRecommendRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 推荐位置。1 为剧结束，2 为选集推荐，3 为剧集简介页相关推荐。 */
  @SerializedName("entry_type")
  private Integer entryType;

  /** 当前短剧的提审方 AppID。与 dramaId 一起省略时，应用到小程序默认配置。 */
  @SerializedName("src_appid")
  private String srcAppid;

  /** 当前短剧的 ID。 */
  @SerializedName("drama_id")
  private String dramaId;

  /** 完整推荐列表。省略或传空列表将清空配置，最多 200 部。 */
  private List<WxMaDramaIdentity> list;
}
