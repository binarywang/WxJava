package cn.binarywang.wx.miniapp.bean.novel;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 授予另一账号小说权限的记录。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaNovelAccountGrant implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 被授权账号的 AppID。 */
  @SerializedName("grantee_appid")
  private String granteeAppid;

  /** 授权到期时间，Unix 秒级时间戳。 */
  @SerializedName("expire_time")
  private Long expireTime;
}
