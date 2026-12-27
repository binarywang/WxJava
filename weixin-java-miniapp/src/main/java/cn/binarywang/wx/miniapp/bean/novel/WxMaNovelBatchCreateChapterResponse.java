package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 批量上传章节的响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelBatchCreateChapterResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 章节 ID 列表。微信文档也将该字段记为 chapter_id。 */
  @SerializedName(value = "chapter_id_list", alternate = "chapter_id")
  private List<String> chapterIdList;

  /** 冲突的提供方章节主键。 */
  @SerializedName("conflict_original_id_list")
  private List<String> conflictOriginalIdList;
}
