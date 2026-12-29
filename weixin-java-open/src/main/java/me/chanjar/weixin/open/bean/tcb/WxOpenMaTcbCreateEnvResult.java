package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台代授权小程序创建云环境返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaTcbCreateEnvResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 环境 ID.
   */
  @SerializedName("envid")
  private String envId;
}
