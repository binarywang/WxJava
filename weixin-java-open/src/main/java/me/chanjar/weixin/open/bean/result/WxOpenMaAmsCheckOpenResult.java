package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 微信开放平台代小程序检测是否能开通流量主结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenMaAmsCheckOpenResult extends WxOpenAmsResult {
  private static final long serialVersionUID = 1L;

  /**
   * 能否开通状态：0 否，1 能.
   */
  @SerializedName("status")
  private Integer status;

  /**
   * @return 是否已达到开通流量主门槛
   */
  public boolean canOpen() {
    return isSuccess() && Integer.valueOf(1).equals(status);
  }
}
