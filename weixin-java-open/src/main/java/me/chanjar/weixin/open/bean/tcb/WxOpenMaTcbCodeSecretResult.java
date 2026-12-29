package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台代授权小程序获取云函数代码保护密钥返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaTcbCodeSecretResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 代码保护密钥.
   */
  @SerializedName("codesecret")
  private String codeSecret;

  @Override
  public String toString() {
    return "WxOpenMaTcbCodeSecretResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", hasCodeSecret=" + (codeSecret != null) + ")";
  }
}
