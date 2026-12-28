package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 应用邮箱账号和别名。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMailAliases extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 主发信邮箱。 */
  @SerializedName("email")
  private String email;

  /** 可收信的别名邮箱。 */
  @SerializedName("alias_list")
  private List<String> aliasList;
}
