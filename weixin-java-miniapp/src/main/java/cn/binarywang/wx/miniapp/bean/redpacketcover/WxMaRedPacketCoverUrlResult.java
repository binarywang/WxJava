package cn.binarywang.wx.miniapp.bean.redpacketcover;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 获取微信红包封面领取链接响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/red-packet-cover/api_getredpacketcoverurl.html">获取微信红包封面</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaRedPacketCoverUrlResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 指定用户可以领取的链接（带鉴权的链接）包装对象。 */
  @SerializedName("data")
  private CoverData data;

  /** 红包封面领取链接数据。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CoverData implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 指定用户可以领取的链接（带鉴权的链接）。 */
    @SerializedName("url")
    private String url;
  }
}
