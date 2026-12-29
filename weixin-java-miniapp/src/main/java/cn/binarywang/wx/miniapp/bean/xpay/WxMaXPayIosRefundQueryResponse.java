package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;

import java.io.Serializable;

/**
 * 虚拟支付 iOS 退款问询通知（{@code xpay_subscribe_ios_refund_query_notify}）应答响应。
 * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/vip.html">会员订阅：iOS</a>
 */
@Getter
@Setter
@Accessors(chain = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@WxXmlAlias("xml")
public class WxMaXPayIosRefundQueryResponse implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 结果码：0 - 放过（建议退款）；1 - 拦截（拒绝退款）。 */
  public static final int RESULT_ALLOW = 0;
  public static final int RESULT_INTERCEPT = 1;

  /** 结果码：0 建议退款，1 拒绝退款。 */
  @SerializedName("result_code")
  @WxXmlAlias("result_code")
  private Integer resultCode;

  /** 结果描述。 */
  @SerializedName("result_info")
  @WxXmlAlias("result_info")
  @WxXmlCData
  private String resultInfo;

  /** 决策凭据（必填），用于退款审计。 */
  @SerializedName("evidence")
  @WxXmlAlias("evidence")
  @WxXmlCData
  private String evidence;

  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
