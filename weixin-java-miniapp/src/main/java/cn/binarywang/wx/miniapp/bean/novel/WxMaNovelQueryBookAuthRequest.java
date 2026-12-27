package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 按偏移分页查询作品授权的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelQueryBookAuthRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 授权查询方向。0 或省略为授出，1 为收到。 */
  private Integer type;

  /** 起始偏移，从 0 开始。 */
  private Integer offset;

  /** 获取数量，最多 30 条。 */
  private Integer count;

  /** 查询授出关系时，是否返回总数。 */
  @SerializedName("is_sum")
  private Boolean isSum;

  /** 查询授出关系时，用该作品 ID 筛选。 */
  @SerializedName("book_id")
  private String bookId;
}
