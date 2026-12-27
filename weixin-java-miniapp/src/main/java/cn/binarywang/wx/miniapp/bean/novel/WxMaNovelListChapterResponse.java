package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 分页章节列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelListChapterResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 章节列表。 */
  @SerializedName("chapter_list")
  private List<WxMaNovelChapterInfo> chapterList;

  /** 章节总数。 */
  @SerializedName("total_cnt")
  private Long totalCnt;
}
