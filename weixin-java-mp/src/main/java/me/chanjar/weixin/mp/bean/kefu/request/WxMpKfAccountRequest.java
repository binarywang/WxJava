package me.chanjar.weixin.mp.bean.kefu.request;

import java.io.Serializable;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"kfAccount", "nickName", "inviteWx"})
@Builder
@AllArgsConstructor
public class WxMpKfAccountRequest implements Serializable {
  private static final long serialVersionUID = -5451863610674856927L;

  /**
   * kf_account.
   * 完整客服账号，格式为：账号前缀@公众号微信号
   */
  @SerializedName("kf_account")
  private String kfAccount;

  /**
   * nickname.
   * 客服昵称，最长6个汉字或12个英文字符
   */
  @SerializedName("nickname")
  private String nickName;

  /**
   * invite_wx.
   * 接收绑定邀请的客服微信号
   */
  @SerializedName("invite_wx")
  private String inviteWx;

  public String toJson() {
    return WxMpGsonBuilder.create().toJson(this);
  }

}
