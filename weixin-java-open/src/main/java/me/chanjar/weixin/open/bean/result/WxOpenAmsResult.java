package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 微信开放平台小程序流量主代运营接口通用返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenAmsResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 业务错误码（0 表示成功）.
   */
  @SerializedName("ret")
  private Integer ret;

  /**
   * 业务错误信息.
   */
  @SerializedName("err_msg")
  private String errMsg;

  /**
   * @return 微信请求成功且业务返回码为 0
   */
  @Override
  public boolean isSuccess() {
    return (errcode == null || super.isSuccess()) && Integer.valueOf(0).equals(ret);
  }
}
