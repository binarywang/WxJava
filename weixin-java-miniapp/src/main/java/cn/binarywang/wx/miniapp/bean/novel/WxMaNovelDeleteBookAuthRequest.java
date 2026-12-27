package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 删除指定账号的单部作品授权。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelDeleteBookAuthRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 被授权账号的 AppID。 */
  @SerializedName("grantee_appid")
  private String granteeAppid;
}
