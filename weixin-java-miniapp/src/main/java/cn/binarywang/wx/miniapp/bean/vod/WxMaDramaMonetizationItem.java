package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 短剧变现设置。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaDramaMonetizationItem implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 短剧提审方小程序 AppID。 */
  @SerializedName("src_appid")
  private String srcAppid;

  /** 剧目 ID，按官方协议以字符串表示。 */
  @SerializedName("drama_id")
  private String dramaId;

  /** 变现类型。1 为纯 IAA，2 为纯 IAP，3 为 IAAP。 */
  @SerializedName("iaa_type")
  private Integer iaaType;

  /** 会员功能标识。1 为有，2 为无。 */
  @SerializedName("vip_flag")
  private Integer vipFlag;
}
