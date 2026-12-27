package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/** 作品的默认及分章节预览字数。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelPreviewSetting implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 默认预览字数。 */
  @SerializedName("default_words")
  private Integer defaultWords;

  /** 个别章节的预览设置，未设置的章节使用默认值。 */
  @SerializedName("chapter_setting")
  private List<WxMaNovelPreviewChapterSetting> chapterSetting;
}
