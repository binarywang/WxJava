package cn.binarywang.wx.miniapp.bean.search;

import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 小程序搜一搜数据推送请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/wxsearch/api_submitpages.html">搜一搜数据推送</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaSearchSubmitPagesRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 请求提交的小程序页面信息数组（path + query 标识唯一一个页面）。 */
  @SerializedName("pages")
  private List<Page> pages;

  /** 小程序页面信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Page implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 以 pages/ 开头的小程序页面路径。 */
    @SerializedName("path")
    private String path;

    /** 小程序页面请求参数。 */
    @SerializedName("query")
    private String query;

    /** 小程序页面的数据，一个页面可以同时提交多个结构化信息。 */
    @SerializedName("data_list")
    private List<PageData> dataList;
  }

  /** 小程序页面结构化数据。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class PageData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 数据结构类型，用于标识目标业务系统：
     * wxsearch_cpdata（正式数据）/ wxsearch_testcpdata（审核数据）。
     */
    @SerializedName("@type")
    private String type;

    /** 更新字段：1-新增（path+query 相同时覆盖更新），3-删除。 */
    @SerializedName("update")
    private Integer update;

    /** 数据方自定义 ID。 */
    @SerializedName("content_id")
    private String contentId;

    /** 页面类型，固定填 2。 */
    @SerializedName("page_type")
    private Integer pageType;

    /** H5 链接（可选，推荐填写）。 */
    @SerializedName("h5_url")
    private String h5Url;

    /** 标题，长度建议在 20 个字以内。 */
    @SerializedName("title")
    private String title;

    /** 摘要列表（可选），添加摘要有利于召回。 */
    @SerializedName("abstract")
    private List<String> abstractList;

    /** HTTP Referer（可选），图片有防盗链逻辑时用于图片下载。 */
    @SerializedName("referer")
    private String referer;

    /** 封面图 URL（可选），建议有效期 15 天以上。 */
    @SerializedName("cover_img_url")
    private String coverImgUrl;

    /** 正文，不可带有 HTML 标签。 */
    @SerializedName("mainbody")
    private String mainbody;

    /** 作者信息（可选），推荐医疗类填写医生信息。 */
    @SerializedName("author")
    private Author author;

    /** 视频列表（可选）。 */
    @SerializedName("video")
    private List<Video> video;

    /** 发布时间，Unix 时间戳，单位秒。 */
    @SerializedName("time_publish")
    private Long timePublish;

    /** 更新时间，Unix 时间戳，单位秒。 */
    @SerializedName("time_modify")
    private Long timeModify;

    /** 补充字段（可选），通用字段无法满足要求时与微信协商补充。 */
    @SerializedName("extra_info")
    private JsonObject extraInfo;
  }

  /** 作者信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Author implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 作者名字。 */
    @SerializedName("author_name")
    private String authorName;

    /** 作者职务（可选）。 */
    @SerializedName("author_title")
    private String authorTitle;

    /** 作者头像 URL（可选），尺寸不低于 36px*36px，建议有效期 15 天以上。 */
    @SerializedName("author_portrait")
    private String authorPortrait;
  }

  /** 视频信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Video implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 视频标题（可选），不填则视为与页面标题一致。 */
    @SerializedName("video_title")
    private String videoTitle;

    /** 视频时长，单位秒，优先五分钟内短视频。 */
    @SerializedName("video_length")
    private Integer videoLength;

    /** 视频封面图 URL，尺寸不低于 686px*288px，建议有效期 15 天以上。 */
    @SerializedName("video_img")
    private String videoImg;
  }
}
