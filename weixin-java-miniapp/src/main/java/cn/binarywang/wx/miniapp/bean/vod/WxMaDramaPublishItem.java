package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 上架短剧请求中的一部短剧。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaDramaPublishItem implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 短剧提审方小程序 AppID。 */
  @SerializedName("src_appid")
  private String srcAppid;

  /** 剧目 ID，按官方协议以字符串表示。 */
  @SerializedName("drama_id")
  private String dramaId;

  /** 短剧名称。 */
  @SerializedName("drama_name")
  private String dramaName;

  /** 上架时间，Unix 秒级时间戳。 */
  @SerializedName("publish_time")
  private Long publishTime;
}
