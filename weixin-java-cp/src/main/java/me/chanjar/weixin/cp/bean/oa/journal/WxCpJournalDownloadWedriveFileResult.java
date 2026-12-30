package me.chanjar.weixin.cp.bean.oa.journal;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 汇报下载微盘文件响应（/cgi-bin/oa/journal/download_wedrive_file）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/98021">下载微盘文件</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString(exclude = {"downloadUrl", "cookieName", "cookieValue"})
@EqualsAndHashCode(callSuper = true)
public class WxCpJournalDownloadWedriveFileResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 下载请求 URL（有效期 2 小时）.
   */
  @SerializedName("download_url")
  private String downloadUrl;

  /**
   * 下载请求带 Cookie 的 key.
   */
  @SerializedName("cookie_name")
  private String cookieName;

  /**
   * 下载请求带 Cookie 的 value.
   */
  @SerializedName("cookie_value")
  private String cookieValue;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpJournalDownloadWedriveFileResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpJournalDownloadWedriveFileResult.class);
  }
}
