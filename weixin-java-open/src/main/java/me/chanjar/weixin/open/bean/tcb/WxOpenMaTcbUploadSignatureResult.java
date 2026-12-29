package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台代授权小程序获取上传云函数凭证返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaTcbUploadSignatureResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 带签名 headers.
   */
  @SerializedName("headers")
  private String headers;

  @Override
  public String toString() {
    return "WxOpenMaTcbUploadSignatureResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", hasHeaders=" + (headers != null) + ")";
  }
}
