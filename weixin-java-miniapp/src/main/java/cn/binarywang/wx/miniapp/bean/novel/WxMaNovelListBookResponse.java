package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 作品列表响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelListBookResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 作品信息列表。 */
  @SerializedName("book_list")
  private List<WxMaNovelBookInfo> bookList;

  /** 作品总数。 */
  @SerializedName("total_cnt")
  private Long totalCnt;

  /** 下一页使用的数字游标。采用游标分页且有数据时返回。 */
  @SerializedName("last_id")
  private Long lastId;
}
