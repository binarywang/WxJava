package cn.binarywang.wx.miniapp.bean.kefu.request;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 更新客服子商户信息的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaKfUpdateBusinessRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 子商户 ID，取自创建接口响应。 */
  @JsonAdapter(WxMaKfBusinessIdAdapter.class)
  @SerializedName("business_id")
  private String businessId;

  /** 新昵称。空值表示保留现有昵称。 */
  private String nickname;

  /** 新头像临时素材 ID。空值表示保留现有头像。 */
  @SerializedName("icon_media_id")
  private String iconMediaId;
}
