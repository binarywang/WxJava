package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 分页查询作品章节的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelListChapterRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 为 true 时查询编辑版，为 false 或省略时查询发布版。 */
  @SerializedName("need_edited_data")
  private Boolean needEditedData;

  /** 分页大小，默认 10，最大 100。 */
  private Integer limit;

  /** 起始偏移，默认 0。 */
  private Integer offset;

  /** 分卷索引。填入时仅返回指定分卷的章节。 */
  @SerializedName("volume_index")
  private Integer volumeIndex;
}
