package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台全量发布微信云托管服务版本返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenReleaseCloudRunVersionResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 是否成功（success 是成功，failed 是失败）.
   */
  @SerializedName("result")
  private String result;

  /**
   * 发布单 ID.
   */
  @SerializedName("release_order_id")
  private Long releaseOrderId;
}
