package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 创建作品的响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelCreateBookResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;
}
