package me.chanjar.weixin.cp.bean.external.acquisition;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;

/** 获客助手成员多次收消息详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpCustomerAcquisitionChatInfo extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("userid")
  private String userId;

  @SerializedName("external_userid")
  private String externalUserId;

  @SerializedName("chat_info")
  private ChatInfo chatInfo;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ChatInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 成员收到该客户消息的次数。 */
    @SerializedName("recv_msg_cnt")
    private Long recvMsgCnt;

    /** 获客链接ID。 */
    @SerializedName("link_id")
    private String linkId;

    /** 添加客户时的渠道参数。 */
    @SerializedName("state")
    private String state;
  }
}
