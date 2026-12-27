package cn.binarywang.wx.miniapp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 验证生物认证签名结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaSoterSignatureResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 是否通过微信验证。 */
  @SerializedName("is_ok")
  private Boolean ok;
}
