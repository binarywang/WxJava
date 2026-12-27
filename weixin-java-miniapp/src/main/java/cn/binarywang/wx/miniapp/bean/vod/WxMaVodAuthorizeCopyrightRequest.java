package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 增加版权授权的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodAuthorizeCopyrightRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 授权对象类型。1 为主体，2 为小程序。 */
  @SerializedName("authorization_type")
  private Integer authorizationType;

  /** 被授权方小程序 AppID，类型为 2 时必填。 */
  @SerializedName("authorized_appid")
  private String authorizedAppid;

  /** 被授权方统一社会信用代码，类型为 1 时必填。 */
  @SerializedName("authorized_subject_cert_no")
  private String authorizedSubjectCertNo;

  /** 受版权保护的剧目 ID 列表，最多 100 个。 */
  @SerializedName("drama_ids")
  private List<Long> dramaIds;

  /** 授权到期时间戳。省略或为 0 表示长期有效，指定期限时至少为 7 天。 */
  @SerializedName("expire_time")
  private Long expireTime;
}
