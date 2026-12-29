package cn.binarywang.wx.miniapp.bean.cityservice;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 获取城市服务限定页面链接请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_cityserviceservicehomepath.html">获取城市服务限定页面链接</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaCityServiceGetServicePathRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 获取城市服务路径类型：0-服务主页，1-首页，3-专题页，5-服务列表页。 */
  @SerializedName("page_type")
  private Integer pageType;

  /** 跳转来源渠道：0-公众号，1-小程序，2-短信，3-其他，5-厂商。 */
  @SerializedName("src_channel")
  private Integer srcChannel;

  /** 获取 h5 URL 需填写 1（OpenSDK 不需要填写）。 */
  @SerializedName("need_path_type")
  private Integer needPathType;

  /** 获取 h5 URL 需填写 2（OpenSDK 不需要填写）。 */
  @SerializedName("device_type")
  private Integer deviceType;

  /** 城市名称，page_type 为 1、3、5 时必填（以地级市为准）。 */
  @SerializedName("city_name")
  private String cityName;

  /** 专题页名称，page_type 为 3 时必填。 */
  @SerializedName("content_name")
  private String contentName;

  /** 附加参数，包括关键字等其他参数，page_type 为 5 时必填。 */
  @SerializedName("ext_params")
  private List<ExtParam> extParams;

  /** 服务 id，page_type 为 0 时必填。 */
  @SerializedName("service_id")
  private Long serviceId;

  /** 透传参数 JSON 数组字符串，page_type 为 0 时必填。 */
  @SerializedName("params")
  private String params;

  /** 用户所在城市 id，page_type 为 0 时可传。 */
  @SerializedName("city_id")
  private String cityId;

  /** 附加参数键值对。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class ExtParam implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 关键字的 key 名称（如 keyword）。 */
    @SerializedName("key")
    private String key;

    /** 服务列表名称（以城市服务的标签名称为准）。 */
    @SerializedName("value")
    private String value;
  }
}
