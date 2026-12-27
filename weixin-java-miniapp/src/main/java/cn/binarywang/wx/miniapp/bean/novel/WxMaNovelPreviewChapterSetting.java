package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 单章小说的预览字数。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelPreviewChapterSetting implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 章节索引，从 0 开始。 */
  @SerializedName("chapter_index")
  private Integer chapterIndex;

  /** 章节预览字数。 */
  private Integer words;
}
