package cn.binarywang.wx.miniapp.bean.kefu.request;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 小程序客服账号操作请求.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"kfPwd"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaKfAccountRequest implements Serializable {
  private static final long serialVersionUID = -4953504451749066635L;

  /**
   * 客服账号.
   */
  @SerializedName("kf_account")
  private String kfAccount;

  /**
   * 客服昵称.
   */
  @SerializedName("kf_nick")
  private String kfNick;

  /**
   * 客服密码.
   */
  @SerializedName("kf_pwd")
  private String kfPwd;

  /**
   * 客服昵称（官方最新字段）.
   */
  @SerializedName("nickname")
  private String nickname;

  /**
   * 客服子商户的 business_id，普通账号无需传.
   */
  @SerializedName("business_id")
  private String businessId;

  /**
   * 保留原有 3 参构造器以维持向后兼容.
   */
  public WxMaKfAccountRequest(String kfAccount, String kfNick, String kfPwd) {
    this(kfAccount, kfNick, kfPwd, null, null);
  }

  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }

  public static WxMaKfAccountRequest fromJson(String json) {
    return WxMaGsonBuilder.create().fromJson(json, WxMaKfAccountRequest.class);
  }
}
