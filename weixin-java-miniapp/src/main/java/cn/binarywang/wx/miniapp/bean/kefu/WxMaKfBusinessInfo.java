package cn.binarywang.wx.miniapp.bean.kefu;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 客服子商户资料。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaKfBusinessInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 子商户 ID。 */
  @SerializedName("business_id")
  private String businessId;

  /** 子商户账号名。 */
  @SerializedName("account_name")
  private String accountName;

  /** 会话中显示的昵称。 */
  private String nickname;

  /** 子商户头像素材 ID。 */
  @SerializedName("icon_media_id")
  private String iconMediaId;

  /** 子商户头像 URL。 */
  @SerializedName("icon_url")
  private String iconUrl;
}
