package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台创建微信云托管环境返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenCreateCloudRunEnvResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 环境 ID.
   */
  @SerializedName("env_id")
  private String envId;

  /**
   * 后付费订单号.
   */
  @SerializedName("tran_id")
  private String tranId;
}
