package cn.binarywang.wx.miniapp.bean.charge;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 小程序某个付费能力最近三个月平均用量响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/charge/api_getrecentaverageusage.html">获取小程序某个付费能力的最近用量数据</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaChargeRecentAverageResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 最近月平均用量，经模糊化处理，非精确值。
   * 注意：当返回值为 50 时，语义为小程序最近平均用量小于等于 50 次/月，并不是特指精确等于每月 50 次。
   */
  @SerializedName("averageData")
  private Long averageData;
}
