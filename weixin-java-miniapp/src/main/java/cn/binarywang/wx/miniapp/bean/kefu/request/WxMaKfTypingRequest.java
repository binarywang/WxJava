package cn.binarywang.wx.miniapp.bean.kefu.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/** 设置小程序客服输入状态的请求。 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"touser"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaKfTypingRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 用户 OpenID。 */
  private String touser;

  /** 输入命令。Typing 为正在输入，CancelTyping 为取消。 */
  private String command;

  /** 客服子商户 ID。普通客服账号省略。 */
  private String businessid;
}
