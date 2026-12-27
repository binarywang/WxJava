package cn.binarywang.wx.miniapp.bean.scheme;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 查询小程序 Scheme 的返回结果。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaQuerySchemeResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("scheme_info")
  private SchemeInfo schemeInfo;

  @SerializedName("quota_info")
  private QuotaInfo quotaInfo;

  @Data
  public static class SchemeInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String appid;
    private String path;
    private String query;

    /** 创建时间，Unix 秒级时间戳。 */
    @SerializedName("create_time")
    private Long createTime;

    /** 失效时间，Unix 秒级时间戳，0 表示永久生效。 */
    @SerializedName("expire_time")
    private Long expireTime;

    /** 小程序版本，取值为 release、trial 或 develop。 */
    @SerializedName("env_version")
    private String envVersion;
  }

  @Data
  public static class QuotaInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** URL Scheme 和加密 URL Link 当天剩余访问次数。 */
    @SerializedName("remain_visit_quota")
    private Long remainVisitQuota;
  }
}
