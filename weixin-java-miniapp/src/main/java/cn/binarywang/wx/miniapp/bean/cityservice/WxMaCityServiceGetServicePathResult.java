package cn.binarywang.wx.miniapp.bean.cityservice;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 获取城市服务限定页面链接响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_cityserviceservicehomepath.html">获取城市服务限定页面链接</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaCityServiceGetServicePathResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 结果路径。 */
  @SerializedName("path")
  private String path;

  /** 类型。 */
  @SerializedName("business_type")
  private String businessType;

  /** 小程序 id，page_type 为 5 时返回。 */
  @SerializedName("app_id")
  private String appId;

  /** 原始 id，page_type 为 5 时返回。 */
  @SerializedName("username")
  private String username;

  /** path 的参数，page_type 为 0 时返回。 */
  @SerializedName("query_string")
  private String queryString;
}
