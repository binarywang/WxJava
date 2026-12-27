package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 短剧合作推广活动。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaDramaFinderEvent implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 短剧提审方小程序 AppID。 */
  @SerializedName("src_appid")
  private String srcAppid;

  /** 剧目 ID，按官方协议以字符串表示。 */
  @SerializedName("drama_id")
  private String dramaId;

  /** 加密活动 ID。 */
  @SerializedName("encrypted_event_id")
  private String encryptedEventId;

  /** 活动名称。 */
  @SerializedName("event_name")
  private String eventName;

  /** 活动链接。 */
  @SerializedName("event_url")
  private String eventUrl;
}
