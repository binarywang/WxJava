package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 被授权方查询版权授权的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodGetCopyrightAuthorizedListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 授权方小程序 AppID。省略时查询全部授权方。 */
  @SerializedName("authorizer_appid")
  private String authorizerAppid;

  /** 分页偏移，默认 0。 */
  private Integer offset;

  /** 分页大小，默认 100，最大 1000。 */
  private Integer limit;
}
