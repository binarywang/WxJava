package cn.binarywang.wx.miniapp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 服务市场同步响应或异步任务结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaServiceMarketResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 服务商返回的原始字符串。 */
  @SerializedName("data")
  private String data;

  /** 异步任务标识。 */
  @SerializedName("request_id")
  private String requestId;
}
