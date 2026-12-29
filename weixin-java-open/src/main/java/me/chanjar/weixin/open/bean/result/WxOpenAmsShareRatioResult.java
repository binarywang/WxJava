package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 微信开放平台广告变现分账比例查询结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenAmsShareRatioResult extends WxOpenAmsResult {
  private static final long serialVersionUID = 1L;

  /**
   * 服务商的分成比例（例如 40 表示服务商占 40%）.
   */
  @SerializedName("share_ratio")
  private Integer shareRatio;
}
