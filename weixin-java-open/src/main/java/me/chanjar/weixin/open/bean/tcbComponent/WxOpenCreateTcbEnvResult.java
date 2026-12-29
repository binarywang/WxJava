package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台批量代云开发创建环境返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenCreateTcbEnvResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 后付费订单号.
   */
  @SerializedName("tranid")
  private String tranId;

  /**
   * 环境 ID.
   */
  @SerializedName("env")
  private String env;
}
