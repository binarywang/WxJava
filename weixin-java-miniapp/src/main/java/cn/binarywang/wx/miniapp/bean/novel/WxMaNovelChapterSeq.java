package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 一条章节相对顺序。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelChapterSeq implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 章节 ID。 */
  @SerializedName("chapter_id")
  private String chapterId;

  /** 章节相对顺序，可非连续递增。 */
  private Long seq;
}
