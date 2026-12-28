package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 成员邮箱功能属性。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMailUserOption implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 1强制安全登录、2为IMAP/SMTP、3为POP/SMTP、4安全登录。 */
  @SerializedName("type")
  private Integer type;

  /** 字符串1表示启用，0表示关闭。 */
  @SerializedName("value")
  private String value;
}
