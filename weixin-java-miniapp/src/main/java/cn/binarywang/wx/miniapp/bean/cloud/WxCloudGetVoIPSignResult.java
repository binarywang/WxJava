package cn.binarywang.wx.miniapp.bean.cloud;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 获取实时语音签名响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cloudbase/others/api_getcloudbasevoipsign.html">获取实时语音签名</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCloudGetVoIPSignResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 实时语音签名。 */
  @SerializedName("signature")
  private String signature;
}
