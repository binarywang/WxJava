package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 上传章节的内容。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelChapterContent implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 章节标题，1 至 80 字。 */
  @SerializedName("chapter_title")
  private String chapterTitle;

  /** 章节正文，1 至 20000 字。 */
  private String content;

  /** 内容提供方使用的主键。 */
  @SerializedName("original_id")
  private String originalId;

  /** 章节相对顺序，可非连续递增。 */
  private Long seq;

  /** 自定义信息，最多 128 字节。 */
  @SerializedName("custom_info")
  private String customInfo;
}
