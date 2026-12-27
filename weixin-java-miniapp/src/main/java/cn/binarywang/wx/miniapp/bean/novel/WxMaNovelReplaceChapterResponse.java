package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 替换章节后返回的新章节 ID。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelReplaceChapterResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 替换后新章节的 ID。 */
  @SerializedName("new_chapter_id")
  private String newChapterId;
}
