package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 调整追加排序模式下章节顺序的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelReorderChapterRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 章节 ID。 */
  @SerializedName("chapter_id")
  private String chapterId;

  /** 目标章节 ID。 */
  @SerializedName("target_chapter_id")
  private String targetChapterId;

  /** 排序操作。1 为交换，2 为插入到目标之前，3 为插入到目标之后。 */
  private Integer operation;
}
