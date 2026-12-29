package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台代授权小程序获取云函数配置返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaTcbFuncConfigResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 配置的 JSON 字符串.
   */
  @SerializedName("config")
  private String config;

  @Override
  public String toString() {
    return "WxOpenMaTcbFuncConfigResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", hasConfig=" + (config != null) + ")";
  }
}
