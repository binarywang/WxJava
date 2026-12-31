package cn.binarywang.wx.miniapp.bean.urllink.request;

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
 * 查询小程序 URL Link参数对象.
 * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/qrcode-link/url-link/api_queryurllink.html">查询加密URLLink</a>
 * </pre>
 * @author <a href="https://github.com/imyzt">imyzt</a>
 * @since 2023-11-13
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class QueryUrlLinkRequest implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 小程序 url_link
   * <pre>
   * 是否必填： 否（query_type为0时必填）
   * </pre>
   */
  @SerializedName("url_link")
  private String urlLink;

  /**
   * 查询类型。默认值0，查询 url_link 信息：0，查询每天剩余访问次数：1
   * <pre>
   * 是否必填： 否
   * </pre>
   */
  @SerializedName("query_type")
  private Integer queryType;

  /**
   * 保留单参数构造器以确保向后兼容.
   *
   * @param urlLink 小程序 url_link
   */
  public QueryUrlLinkRequest(String urlLink) {
    this(urlLink, null);
  }

}
