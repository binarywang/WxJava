package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 已上架短剧。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaDramaPublishedItem implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 短剧提审方小程序 AppID。 */
  @SerializedName("src_appid")
  private String srcAppid;

  /** 剧目 ID，按官方协议以字符串表示。 */
  @SerializedName("drama_id")
  private String dramaId;

  /** 上架时间，Unix 秒级时间戳。 */
  @SerializedName("publish_time")
  private Long publishTime;
}
