package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台批量代云开发获取上传静态网站文件链接返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbStaticUploadFileResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 签名上传链接.
   */
  @SerializedName("signed_url")
  private String signedUrl;

  /**
   * COS 安全 Token（对应请求头 x-cos-security-token）.
   */
  @SerializedName("token")
  private String token;

  @Override
  public String toString() {
    return "WxOpenTcbStaticUploadFileResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg() + ")";
  }
}
