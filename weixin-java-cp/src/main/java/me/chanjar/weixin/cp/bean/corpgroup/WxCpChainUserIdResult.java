package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 上下游成员自定义标识。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChainUserIdResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("user_custom_id")
  private String userCustomId;
}
