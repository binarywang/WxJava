package cn.binarywang.wx.miniapp.bean.live;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;

/**
 * 直播长期订阅状态通知 FollowNotify 节点（wxalive_follow_notify）.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/liveplayer/status_synchronization.html">长期订阅状态通知</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class WxMaLiveFollowNotify implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 房间号. */
  @SerializedName("room_id")
  @WxXmlAlias("room_id")
  private Long roomId;

  /** 订阅者的 openid. */
  @SerializedName("user_openid")
  @WxXmlAlias("user_openid")
  @WxXmlCData
  private String userOpenid;

  /** 订阅的时间戳. */
  @SerializedName("time")
  @WxXmlAlias("time")
  private Long time;

  /** 直播间状态：101-直播中，102-未开始，103-已结束. */
  @SerializedName("live_status")
  @WxXmlAlias("live_status")
  private Integer liveStatus;

  /** 订阅行为：add_follow-订阅，del_follow-取消订阅. */
  @SerializedName("action")
  @WxXmlAlias("action")
  @WxXmlCData
  private String action;
}
