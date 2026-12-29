package cn.binarywang.wx.miniapp.bean.redpacketcover;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 获取微信红包封面领取链接请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/red-packet-cover/api_getredpacketcoverurl.html">获取微信红包封面</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaRedPacketCoverUrlRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 可领取用户的 openid。 */
  @SerializedName("openid")
  private String openid;

  /** 在红包封面平台获取的发放 ctoken（需要指定可以发放的 appid）。 */
  @SerializedName("ctoken")
  private String ctoken;
}
