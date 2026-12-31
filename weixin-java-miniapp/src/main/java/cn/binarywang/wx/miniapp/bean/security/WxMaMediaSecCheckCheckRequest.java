package cn.binarywang.wx.miniapp.bean.security;

import com.google.gson.annotations.SerializedName;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 多媒体内容安全识别请求（/wxa/media_check_async）.
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/sec-center/sec-check/api_mediacheckasync.html">多媒体内容安全识别</a></p>
 *
 * @author dingxw
 * created on  2021/11/18 20:27
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"openid", "mediaUrl"})
@Builder
public class WxMaMediaSecCheckCheckRequest implements Serializable {

  private static final long serialVersionUID = -3947838615379224577L;

  @SerializedName("media_url")
  private String mediaUrl;

  @SerializedName("media_type")
  private Integer mediaType;

  @SerializedName("version")
  private Integer version;

  @SerializedName("openid")
  private String openid;

  @SerializedName("scene")
  private Integer scene;

}
