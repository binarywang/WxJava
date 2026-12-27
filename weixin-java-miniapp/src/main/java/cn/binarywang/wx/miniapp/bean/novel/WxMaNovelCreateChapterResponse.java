package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 上传章节的响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelCreateChapterResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 章节 ID。 */
  @SerializedName("chapter_id")
  private String chapterId;
}
