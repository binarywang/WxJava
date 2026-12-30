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
 * 直播长期订阅群发结果通知 PushMessageApiNotify 节点（wxalive_push_message_notify）.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/liveplayer/longterm_subscription.html">长期订阅群发结果通知</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class WxMaLivePushMessageNotify implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 群发消息的标识 ID. */
  @SerializedName("message_id")
  @WxXmlAlias("message_id")
  @WxXmlCData
  private String messageId;

  /** 房间号. */
  @SerializedName("room_id")
  @WxXmlAlias("room_id")
  private Long roomId;

  /** 群发消息 user_openid 的总数. */
  @SerializedName("total_count")
  @WxXmlAlias("total_count")
  private Long totalCount;

  /** 群发消息成功数量. */
  @SerializedName("success_count")
  @WxXmlAlias("success_count")
  private Long successCount;

  /** openid 错误数量. */
  @SerializedName("openid_error_count")
  @WxXmlAlias("openid_error_count")
  private Long openidErrorCount;

  /** 用户未关注此小程序导致出错数量. */
  @SerializedName("relation_error_count")
  @WxXmlAlias("relation_error_count")
  private Long relationErrorCount;

  /** 用户接收消息超出限制导致出错数量. */
  @SerializedName("user_recv_limit_count")
  @WxXmlAlias("user_recv_limit_count")
  private Long userRecvLimitCount;

  /** 其他错误数量. */
  @SerializedName("internal_error_count")
  @WxXmlAlias("internal_error_count")
  private Long internalErrorCount;
}
