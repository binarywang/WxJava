package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/** 作品资料。类型名称和分卷详情由作品详情接口返回。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelBookInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 作品名。 */
  private String title;

  /** 作品简介。 */
  private String intro;

  /** 封面图 URL。 */
  @SerializedName("cover_url")
  private String coverUrl;

  /** 作者。 */
  private String author;

  /** 一级类型 ID。 */
  @SerializedName("first_category_id")
  private Integer firstCategoryId;

  /** 二级类型 ID。 */
  @SerializedName("second_category_id")
  private Integer secondCategoryId;

  /** 三级类型 ID。 */
  @SerializedName("third_category_id")
  private Integer thirdCategoryId;

  /** 一级类型名。 */
  @SerializedName("first_category_name")
  private String firstCategoryName;

  /** 二级类型名。 */
  @SerializedName("second_category_name")
  private String secondCategoryName;

  /** 三级类型名。 */
  @SerializedName("third_category_name")
  private String thirdCategoryName;

  /** 完结状态。1 为连载，2 为完结。 */
  @SerializedName("complete_status")
  private Integer completeStatus;

  /** 上传场景。1 为本地上传，2 为 API 上传。 */
  @SerializedName("upload_scene")
  private Integer uploadScene;

  /** 章节数。 */
  @SerializedName("chapter_cnt")
  private Long chapterCnt;

  /** 分卷数。 */
  @SerializedName("volume_cnt")
  private Long volumeCnt;

  /** 分卷详情。 */
  @SerializedName("volume_list")
  private List<WxMaNovelVolume> volumeList;

  /** 总字数。 */
  @SerializedName("total_word_cnt")
  private Long totalWordCnt;

  /** 审核记录，未提审时可能省略。 */
  @SerializedName("audit_info")
  private WxMaNovelAuditInfo auditInfo;

  /** 创建时间戳。 */
  @SerializedName("create_time")
  private Long createTime;

  /** 内容提供方使用的主键。 */
  @SerializedName("original_id")
  private String originalId;

  /** 章节排序方式。0 为追加，1 为按 seq 递增。 */
  @SerializedName("chapter_order_method")
  private Integer chapterOrderMethod;

  /** 自定义信息，最多 128 字节。 */
  @SerializedName("custom_info")
  private String customInfo;

  /** 管控状态。0 为正常，1 为下架。 */
  @SerializedName("ban_status")
  private Integer banStatus;
}
