package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 替换章节的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelReplaceChapterRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 章节 ID。 */
  @SerializedName("chapter_id")
  private String chapterId;

  /** 新章节标题，1 至 80 字。 */
  @SerializedName("new_chapter_title")
  private String newChapterTitle;

  /** 新章节正文，1 至 20000 字。 */
  @SerializedName("new_content")
  private String newContent;
}
