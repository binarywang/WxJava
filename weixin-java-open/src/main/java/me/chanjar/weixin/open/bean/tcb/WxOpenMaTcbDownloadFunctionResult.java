package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台代授权小程序获取云函数下载地址返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaTcbDownloadFunctionResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 下载地址.
   */
  @SerializedName("url")
  private String url;

  /**
   * 函数的 SHA256 编码校验和.
   */
  @SerializedName("checksum")
  private String checksum;

  @Override
  public String toString() {
    return "WxOpenMaTcbDownloadFunctionResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", checksum=" + checksum + ")";
  }
}
