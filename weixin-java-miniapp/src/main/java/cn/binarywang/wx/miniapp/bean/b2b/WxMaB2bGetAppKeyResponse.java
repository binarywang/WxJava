package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 获取密钥AppKey响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bGetAppKeyResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 正式环境密钥，请勿记录到日志。 */
  @SerializedName("appkey")
  private String appkey;

  /** 沙箱环境密钥，请勿记录到日志。 */
  @SerializedName("sandbox_appkey")
  private String sandboxAppkey;
}
