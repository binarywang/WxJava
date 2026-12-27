package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 账号和作品授权关系的游标查询响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelQueryBookAuthV2Response extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 账号授权结果，按到期时间排序。 */
  @SerializedName("appid_results")
  private List<WxMaNovelBookGrantInfo> appidResults;

  /** 符合授权方或小说 ID 筛选条件的作品授权结果。 */
  @SerializedName("book_results")
  private List<WxMaNovelBookGrantInfo> bookResults;

  /** 下一页游标。 */
  @SerializedName("next_cursor")
  private String nextCursor;
}
