package cn.binarywang.wx.miniapp.bean.express.request;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 回传商户审核结果的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressUpdateBusinessRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商户审核事件中的小程序 AppID。 */
  @SerializedName("shop_app_id")
  private String shopAppId;
  /** 商户在运力系统中的账号。 */
  @SerializedName("biz_id")
  private String bizId;
  /** 审核结果。0 表示通过，其余值表示不通过。 */
  @SerializedName("result_code")
  private Integer resultCode;
  /** 审核未通过时的原因。 */
  @SerializedName("result_msg")
  private String resultMsg;
}
