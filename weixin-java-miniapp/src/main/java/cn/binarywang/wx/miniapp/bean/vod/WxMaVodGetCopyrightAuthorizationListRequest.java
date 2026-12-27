package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 授权方查询版权授权的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodGetCopyrightAuthorizationListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 授权对象类型。0 为全部（默认），1 为主体，2 为小程序。 */
  @SerializedName("authorization_type")
  private Integer authorizationType;

  /** 被授权方小程序 AppID，类型为 2 时必填。 */
  @SerializedName("authorized_appid")
  private String authorizedAppid;

  /** 被授权方统一社会信用代码，类型为 1 时必填。 */
  @SerializedName("authorized_subject_cert_no")
  private String authorizedSubjectCertNo;

  /** 剧目 ID，省略或为 0 时查询全部剧目。 */
  @SerializedName("drama_id")
  private Long dramaId;

  /** 分页偏移，默认 0。 */
  private Integer offset;

  /** 分页大小，默认 100，最大 1000。 */
  private Integer limit;
}
