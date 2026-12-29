package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.util.List;

/**
 * 小程序云开发微信令牌（cloudbase_access_token）权限配置查询与设置结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaTcbUseCloudAccessTokenResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 是否开启 cloudbase_access_token 使用权限.
   */
  @SerializedName("open")
  private Boolean open;

  /**
   * API 白名单列表（查询时返回）.
   */
  @SerializedName("api_whitelist")
  private List<String> apiWhitelist;

  /**
   * 配置版本号（查询时返回）.
   */
  @SerializedName("version")
  private Long version;
}
