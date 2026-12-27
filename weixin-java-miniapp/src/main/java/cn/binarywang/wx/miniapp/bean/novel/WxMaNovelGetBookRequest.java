package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 查询指定小说作品的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelGetBookRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID，与 originalId 二选一，同时传入时优先使用作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 提供方作品主键。 */
  @SerializedName("original_id")
  private String originalId;

  /** 为 true 时查询编辑版，为 false 或省略时查询发布版。 */
  @SerializedName("need_edited_data")
  private Boolean needEditedData;
}
