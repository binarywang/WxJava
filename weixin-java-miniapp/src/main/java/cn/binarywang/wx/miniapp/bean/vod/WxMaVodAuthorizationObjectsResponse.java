package cn.binarywang.wx.miniapp.bean.vod;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 查询剧目和账号授权信息的响应。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaVodAuthorizationObjectsResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 记录总数，仅剧目授权查询返回。 */
  @SerializedName("total_count")
  private Long totalCount;

  /** 授权信息。 */
  private List<AuthorizationInfo> objects;

  /** 剧目或账号授权记录。 */
  @Data
  public static class AuthorizationInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 剧目 ID，仅剧目授权查询返回。 */
    @SerializedName("drama_id")
    private Long dramaId;

    /** 被授权方小程序 AppID，仅授权方查询返回。 */
    @SerializedName("authorized_appid")
    private String authorizedAppid;

    /** 授权方小程序 AppID，仅被授权方查询返回。 */
    @SerializedName("authorizer_appid")
    private String authorizerAppid;

    /** 授权时间戳。 */
    @SerializedName("authorized_time")
    private Long authorizedTime;

    /** 授权到期时间戳。0 表示长期有效。 */
    @SerializedName("authz_expire_time")
    private Long authzExpireTime;
  }
}
