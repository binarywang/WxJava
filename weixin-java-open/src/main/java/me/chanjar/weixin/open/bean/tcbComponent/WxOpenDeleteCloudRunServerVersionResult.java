package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台删除微信云托管服务版本返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenDeleteCloudRunServerVersionResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 返回结果（succ 为成功）.
   */
  @SerializedName("result")
  private String result;
}
