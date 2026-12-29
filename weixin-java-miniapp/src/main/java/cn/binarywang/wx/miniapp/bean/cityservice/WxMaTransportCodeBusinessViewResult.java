package cn.binarywang.wx.miniapp.bean.cityservice;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 乘车码仿原生跳转响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_transportcode_getbusinessview.html">仿原生跳转</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaTransportCodeBusinessViewResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 业务类型（如 wxCity）。 */
  @SerializedName("business_type")
  private String businessType;

  /** 调用仿原生小程序时使用的参数（包含 business_view_token）。 */
  @SerializedName("query_string")
  private String queryString;

  /** query_string 的到期时间（Unix 时间戳，秒）。 */
  @SerializedName("expire_at")
  private Long expireAt;
}
