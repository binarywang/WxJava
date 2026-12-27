package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 授权方查询剧目授权的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodGetAuthorizeObjectsRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 剧目 ID。省略时查询全部剧目。 */
  @SerializedName("drama_id")
  private Long dramaId;

  /** 被授权方小程序 AppID。省略时查询全部被授权方。 */
  @SerializedName("authorized_appid")
  private String authorizedAppid;

  /** 分页偏移，默认 0。 */
  private Integer offset;

  /** 分页大小，默认 100，最大 1000。 */
  private Integer limit;
}
