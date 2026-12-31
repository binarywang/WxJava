package cn.binarywang.wx.miniapp.bean.urllink.response;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.urllink.CloudBase;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <pre>
 * 查询小程序 URL Link响应对象.
 * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/qrcode-link/url-link/api_queryurllink.html">查询加密URLLink</a>
 * </pre>
 * @author <a href="https://github.com/imyzt">imyzt</a>
 * @since 2023-11-13
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"visitOpenid"})
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class QueryUrlLinkResponse extends WxMaBaseResponse implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 访问Link的用户openid，为空表示未被访问过（toString 脱敏排除）
   */
  @SerializedName("visit_openid")
  private String visitOpenid;

  /**
   * url_link 配置
   */
  @SerializedName("url_link_info")
  private UrlLinkInfo urlLinkInfo;

  /**
   * quota 配置（query_type=1 时返回）
   */
  @SerializedName("quota_info")
  private QuotaInfo quotaInfo;

  /**
   * 保留双参数构造器以确保向后兼容.
   *
   * @param visitOpenid 访问Link的用户openid
   * @param urlLinkInfo url_link 配置
   */
  public QueryUrlLinkResponse(String visitOpenid, UrlLinkInfo urlLinkInfo) {
    this(visitOpenid, urlLinkInfo, null);
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class UrlLinkInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 小程序 appid
     */
    private String appid;

    /**
     * 小程序页面路径
     */
    private String path;

    /**
     * 小程序页面query
     */
    private String query;

    /**
     * 创建时间，为 Unix 时间戳
     */
    @SerializedName("create_time")
    private Long createTime;

    /**
     * 到期失效时间，为 Unix 时间戳，0 表示永久生效
     */
    @SerializedName("expire_time")
    private Long expireTime;

    /**
     * 要打开的小程序版本。正式版为"release"，体验版为"trial"，开发版为"develop"
     */
    @SerializedName("env_version")
    private String envVersion;

    /**
     * 云开发静态网站自定义 H5 配置参数
     */
    @SerializedName("cloud_base")
    private CloudBase cloudBase;

    /**
     * 保留6参数构造器以确保向后兼容.
     */
    public UrlLinkInfo(String appid, String path, String query, Long createTime, Long expireTime, String envVersion) {
      this(appid, path, query, createTime, expireTime, envVersion, null);
    }
  }

  /**
   * URL Link 配额信息（query_type=1 时返回）.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class QuotaInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * URL Scheme（加密+明文）/加密 URL Link 单天剩余访问次数.
     */
    @SerializedName("remain_visit_quota")
    private Long remainVisitQuota;
  }

}
