package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台代授权小程序获取云开发消息推送配置返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaTcbCallbackConfigResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 消息推送配置数据.
   */
  @SerializedName("data")
  private WxOpenMaTcbCallbackConfig data;

  @Override
  public String toString() {
    return "WxOpenMaTcbCallbackConfigResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", hasData=" + (data != null) + ")";
  }
}
