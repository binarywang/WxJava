package cn.binarywang.wx.miniapp.bean.live;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 直播获取长期订阅用户响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/livebroadcast/subscribe-management/api_getfollowers.html">获取长期订阅用户</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaLiveFollowersResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 长期订阅用户列表。 */
  @SerializedName("followers")
  private List<Follower> followers;

  /** 翻页标记，获取下一页时带上该值。 */
  @SerializedName("page_break")
  private Long pageBreak;

  /** 长期订阅用户信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Follower implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 长期订阅用户 OpenID。 */
    @SerializedName("openid")
    private String openid;

    /** 长期订阅用户订阅时间（秒级时间戳）。 */
    @SerializedName("subscribe_time")
    private Long subscribeTime;

    /** 用户订阅时所处房间 ID。 */
    @SerializedName("room_id")
    private Integer roomId;

    /** 用户订阅时房间状态。 */
    @SerializedName("room_status")
    private Integer roomStatus;
  }
}
