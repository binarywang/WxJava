package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;


@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"mp4Url", "hlsUrl"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxMaVodMediaPlaybackInfo implements Serializable {
  private static final long serialVersionUID = -7663757440028175135L;

  private String name;
  private String description;
  @SerializedName("media_id")
  private Integer mediaId;
  @SerializedName("duration")
  private Long duration;

  @SerializedName("cover_url")
  private String coverUrl;
  @SerializedName("mp4_url")
  private String mp4Url;
  @SerializedName("hls_url")
  private String hlsUrl;

}
