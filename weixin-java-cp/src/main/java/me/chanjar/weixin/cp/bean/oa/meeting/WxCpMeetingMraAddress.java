package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 会议室连接器的呼叫地址。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingMraAddress implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 信令协议，1表示SIP，2表示H.323。 */
  @SerializedName("protocol")
  private Integer protocol;

  /** 信令地址，H.323使用IP地址或E.164号码，SIP使用IP地址或URI。 */
  @SerializedName("dial_string")
  private String dialString;
}
