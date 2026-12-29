package cn.binarywang.wx.miniapp.bean.live;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 直播发送直播开始事件响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/livebroadcast/subscribe-management/api_pushmessage.html">发送直播开始事件</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaLivePushMessageResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 此次群发消息的标识 ID，用于对应【长期订阅群发结果回调】的 message_id。 */
  @SerializedName("message_id")
  private String messageId;
}
