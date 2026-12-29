package me.chanjar.weixin.open.bean.wmpf;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信开放平台小程序硬件框架（WMPF）推送消息请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenWmpfPushAppMsgRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 推送消息内容，大小不超过 5 KB.
   */
  @SerializedName("msg")
  private String msg;

  /**
   * 从 WMPF 获取的 pushToken.
   */
  @SerializedName("push_token")
  private String pushToken;

  @Override
  public String toString() {
    return "WxOpenWmpfPushAppMsgRequest(msgLength=" + (msg == null ? 0 : msg.length()) + ")";
  }
}
