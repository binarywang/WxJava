package cn.binarywang.wx.miniapp.bean.kefu.request;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 创建客服子商户的请求。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaKfRegisterBusinessRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商户账号名，6 至 30 位英文、数字或下划线，区分大小写。 */
  @SerializedName("account_name")
  private String accountName;

  /** 会话中显示的昵称，4 至 30 字符，中文按两个字符计。 */
  private String nickname;

  /** 商户头像的临时素材 ID。 */
  @SerializedName("icon_media_id")
  private String iconMediaId;

  /** 是否向通用客服转发消息。 */
  @SerializedName("transfer_to_commkf")
  private Boolean transferToCommkf;
}
