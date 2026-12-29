package cn.binarywang.wx.miniapp.bean.b2b.storeassistant;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * B2b 门店助手消息效果数据查询响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/notify/api_getretailmessagelist.html">消息效果数据查询</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaB2bGetRetailMessageListResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 查询到的数据总数。 */
  @SerializedName("total_num")
  private Long totalNum;

  /** 数据列表。 */
  @SerializedName("data_line")
  private List<MessageDataLine> dataLine;

  /** 单条消息效果数据。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class MessageDataLine implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 微信消息 ID。 */
    @SerializedName("msg_id")
    private Long msgId;

    /** 消息类型。 */
    @SerializedName("msg_type")
    private Integer msgType;

    /** 日期。 */
    @SerializedName("date")
    private String date;

    /** 消息时间。 */
    @SerializedName("msg_time")
    private String msgTime;

    /** 发送人数（UV）。 */
    @SerializedName("send_uv")
    private Long sendUv;

    /** 点击进入人数（UV）。 */
    @SerializedName("entry_uv")
    private Long entryUv;

    /** 商家侧消息 ID。 */
    @SerializedName("business_msg_id")
    private String businessMsgId;
  }
}
