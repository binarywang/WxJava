package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** We 分析 PC 端登录结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenWeDataLoginResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /** 业务结果。 */
  @SerializedName("base_resp")
  private BaseResponse baseResp;

  /** 登录链接。 */
  @SerializedName("redirect_url")
  private String redirectUrl;

  /** 过期时间，Unix秒。 */
  @SerializedName("expire_at")
  private Long expireAt;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class BaseResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 业务返回码。 */
    @SerializedName("ret")
    private Integer ret;

    /** 业务返回信息。 */
    @SerializedName("err_msg")
    private String errMsg;
  }

  /** @return 微信请求成功且业务返回码为 0 */
  @Override
  public boolean isSuccess() {
    return (errcode == null || super.isSuccess()) && baseResp != null && Integer.valueOf(0).equals(baseResp.getRet());
  }

  @Override
  public String toString() {
    return "WxOpenWeDataLoginResult(success=" + isSuccess() + ")";
  }
}
