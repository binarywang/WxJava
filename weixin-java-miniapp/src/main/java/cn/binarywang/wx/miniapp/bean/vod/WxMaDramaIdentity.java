package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 由提审方小程序与剧目 ID 唯一标识的短剧。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaDramaIdentity implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 短剧提审方小程序 AppID。 */
  @SerializedName("src_appid")
  private String srcAppid;

  /** 剧目 ID，按官方协议以字符串表示。 */
  @SerializedName("drama_id")
  private String dramaId;
}
