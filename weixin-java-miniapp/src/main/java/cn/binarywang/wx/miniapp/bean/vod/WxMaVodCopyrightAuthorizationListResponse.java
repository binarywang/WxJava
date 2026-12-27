package cn.binarywang.wx.miniapp.bean.vod;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 查询版权授权的响应。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaVodCopyrightAuthorizationListResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 符合条件的授权记录总数。 */
  @SerializedName("total_count")
  private Long totalCount;

  /** 授权记录。 */
  private List<Authorization> list;

  /** 一项版权授权记录。 */
  @Data
  public static class Authorization implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 授权方小程序 AppID。 */
    @SerializedName("authorizer_appid")
    private String authorizerAppid;

    /** 授权对象类型。1 为主体，2 为小程序。 */
    @SerializedName("authorization_type")
    private Integer authorizationType;

    /** 被授权小程序 AppID。 */
    @SerializedName("authorized_appid")
    private String authorizedAppid;

    /** 被授权主体统一社会信用代码。 */
    @SerializedName("authorized_subject_cert_no")
    private String authorizedSubjectCertNo;

    /** 剧目 ID。 */
    @SerializedName("drama_id")
    private Long dramaId;

    /** 授权时间戳。 */
    @SerializedName("authorized_time")
    private Long authorizedTime;

    /** 授权到期时间戳。0 表示长期有效。 */
    @SerializedName("expire_time")
    private Long expireTime;
  }
}
