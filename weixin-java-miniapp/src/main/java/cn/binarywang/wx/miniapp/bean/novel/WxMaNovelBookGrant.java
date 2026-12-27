package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 授予账号单部小说权限的记录。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelBookGrant implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 作品 ID。 */
  @SerializedName("book_id")
  private String bookId;

  /** 被授权账号的 AppID。 */
  @SerializedName("grantee_appid")
  private String granteeAppid;

  /** 授权到期时间，Unix 秒级时间戳，最大为 2147483646。 */
  @SerializedName("expire_time")
  private Long expireTime;
}
