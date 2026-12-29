package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信云托管创建或滚动更新服务版本返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenCloudRunServerVersionResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 结果（如 creating/succ）.
   */
  @SerializedName("result")
  private String result;

  /**
   * 版本名称（仅创建版本且 result 为 succ 时返回）.
   */
  @SerializedName("version_name")
  private String versionName;

  /**
   * 操作记录 ID.
   */
  @SerializedName("run_id")
  private String runId;
}
