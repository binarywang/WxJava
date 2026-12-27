package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 获取章节信息的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelGetChapterRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 章节 ID。 */
  @SerializedName("chapter_id")
  private String chapterId;

  /** 为 true 时查询编辑版，为 false 或省略时查询发布版。 */
  @SerializedName("need_edited_data")
  private Boolean needEditedData;
}
