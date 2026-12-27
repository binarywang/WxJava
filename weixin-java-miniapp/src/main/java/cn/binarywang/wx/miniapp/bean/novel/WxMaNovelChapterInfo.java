package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 章节信息，正文由章节详情接口返回。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelChapterInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 章节 ID。 */
  @SerializedName("chapter_id")
  private String chapterId;

  /** 章节标题。 */
  @SerializedName("chapter_title")
  private String chapterTitle;

  /** 章节正文。 */
  private String content;

  /** 字数。 */
  @SerializedName("word_cnt")
  private Long wordCnt;

  /** 创建时间戳。 */
  @SerializedName("create_time")
  private Long createTime;

  /** 审核记录。 */
  @SerializedName("audit_info")
  private WxMaNovelAuditInfo auditInfo;

  /** 所属分卷索引。-1 表示未分卷。 */
  @SerializedName("volume_index")
  private Integer volumeIndex;

  /** 内容提供方使用的主键。 */
  @SerializedName("original_id")
  private String originalId;

  /** 章节相对顺序，可非连续递增。 */
  private Long seq;

  /** 自定义信息。 */
  @SerializedName("custom_info")
  private String customInfo;

  /** 管控状态，0 为正常，1 为下架。 */
  @SerializedName("ban_status")
  private Integer banStatus;
}
