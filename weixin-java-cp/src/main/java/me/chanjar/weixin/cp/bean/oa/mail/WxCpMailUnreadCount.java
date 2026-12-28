package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 成员邮箱未读数。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMailUnreadCount extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("count")
  private Long count;
}
