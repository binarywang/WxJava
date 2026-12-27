package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 作品或账号授权关系。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelBookGrantInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 授权方账号的 AppID。 */
  @SerializedName("grantor_appid")
  private String grantorAppid;

  /** 被授权账号的 AppID。 */
  @SerializedName("grantee_appid")
  private String granteeAppid;

  /** 授权到期时间，Unix 秒级时间戳。 */
  @SerializedName("expire_time")
  private Long expireTime;

  /** 总数，微信在请求总数的场景下可能返回。 */
  private Long sum;
}
