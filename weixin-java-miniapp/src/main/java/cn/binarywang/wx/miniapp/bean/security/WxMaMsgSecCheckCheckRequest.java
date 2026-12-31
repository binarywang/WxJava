package cn.binarywang.wx.miniapp.bean.security;

import com.google.gson.annotations.SerializedName;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 文本内容安全识别请求（/wxa/msg_sec_check）.
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/sec-center/sec-check/api_msgseccheck.html">文本内容安全识别</a></p>
 *
 * @author liming1019
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"openid", "content", "nickname", "signature"})
@Builder
public class WxMaMsgSecCheckCheckRequest implements Serializable {
  private static final long serialVersionUID = 3233176903681625506L;

  @SerializedName("version")
  private String version;

  @SerializedName("openid")
  private String openid;

  @SerializedName("scene")
  private Integer scene;

  @SerializedName("content")
  private String content;

  @SerializedName("nickname")
  private String nickname;

  @SerializedName("title")
  private String title;

  @SerializedName("signature")
  private String signature;
}
