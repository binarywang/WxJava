package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;

/**
 * 调起 {@code wx.requestAppleSubscribeSign}（iOS 苹果订阅签约）的签名原文参数。
 * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/vip.html">会员订阅：iOS</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPayRequestAppleSubscribeSignRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 支付侧申请的应用 ID。 */
  @SerializedName("offerId")
  private String offerId;

  /** 订阅道具 ID。 */
  @SerializedName("productId")
  private String productId;

  /** 道具单价（单位：分）。 */
  @SerializedName("goodsPrice")
  private Integer goodsPrice;

  /** 首开优惠价格（分）：不填为原价签约，大于 0 为优惠价签约，填 0 为免费试用签约。 */
  @SerializedName("activitySellingPrice")
  private Integer activitySellingPrice;

  /** 透传数据，签约成功通知/发货通知时透传给开发者，长度不超过 200。 */
  @SerializedName("attach")
  private String attach;

  /**
   * 生成调起 {@code wx.requestAppleSubscribeSign} 所需的参数及签名。
   *
   * @param sigParams 包含现网 AppKey 与用户 session_key 的签名参数
   * @return 苹果订阅签约参数及签名
   */
  public WxMaXPaySubscribeSignData createSignData(WxMaXPaySigParams sigParams) {
    if (sigParams == null) {
      throw new IllegalArgumentException("签名参数 sigParams 不能为空");
    }
    if (StringUtils.isBlank(offerId) || StringUtils.isBlank(productId)) {
      throw new IllegalArgumentException("支付应用 offerId 与订阅道具 productId 不能为空");
    }
    if (goodsPrice == null || goodsPrice <= 0) {
      throw new IllegalArgumentException("道具单价 goodsPrice 必须为大于 0 的整数分");
    }
    if (activitySellingPrice != null && activitySellingPrice < 0) {
      throw new IllegalArgumentException("首开优惠价格 activitySellingPrice 不能小于 0");
    }
    if (StringUtils.isBlank(attach) || attach.getBytes(StandardCharsets.UTF_8).length > 200) {
      throw new IllegalArgumentException("透传数据 attach 不能为空且 UTF-8 长度不能超过 200 字节");
    }
    final String signData = this.toJson();
    return WxMaXPaySubscribeSignData.builder()
      .signData(signData)
      .paySig(sigParams.calcPaySig(WxMaConstants.XPayWxApiSigUri.REQUEST_APPLE_SUBSCRIBE_SIGN, signData))
      .signature(sigParams.calcSig(signData))
      .build();
  }

  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
