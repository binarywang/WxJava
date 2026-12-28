package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 成员邮箱功能属性查询结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMailUserOptions extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("option")
  private WxCpMailList<WxCpMailUserOption> option;
}
