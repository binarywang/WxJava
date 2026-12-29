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

/**
 * 调起 {@code wx.requestSubscribeSign}（安卓/鸿蒙会员订阅纯签约）的签名原文参数。
 * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/vips.html">会员订阅：安卓/鸿蒙</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPayRequestSubscribeSignRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 订阅道具 ID。 */
  @SerializedName("productId")
  private String productId;

  /** 签约协议号，只能是数字、大小写字母，长度不超过 32。 */
  @SerializedName("outContractCode")
  private String outContractCode;

  /** 签约用户名称，用于页面展示，不允许传入 {@code ()'"<>}。 */
  @SerializedName("contractAccountName")
  private String contractAccountName;

  /** 用户 openid。 */
  @SerializedName("openid")
  private String openid;

  /**
   * 生成调起 {@code wx.requestSubscribeSign} 所需的参数及签名。
   *
   * @param sigParams 包含现网 AppKey 与用户 session_key 的签名参数
   * @return 签约参数及签名
   */
  public WxMaXPaySubscribeSignData createSignData(WxMaXPaySigParams sigParams) {
    if (sigParams == null) {
      throw new IllegalArgumentException("签名参数 sigParams 不能为空");
    }
    if (StringUtils.isBlank(productId) || StringUtils.isBlank(openid)) {
      throw new IllegalArgumentException("订阅道具 productId 与用户 openid 不能为空");
    }
    if (StringUtils.isBlank(outContractCode) || !outContractCode.matches("[A-Za-z0-9]{1,32}")) {
      throw new IllegalArgumentException("签约协议号 outContractCode 仅支持 1 到 32 位字母或数字");
    }
    if (StringUtils.isBlank(contractAccountName) || StringUtils.containsAny(contractAccountName, "()'\"<>")) {
      throw new IllegalArgumentException("签约用户名称 contractAccountName 不能为空且不能包含特殊字符 ()'\"<>");
    }
    final String signData = this.toJson();
    return WxMaXPaySubscribeSignData.builder()
      .signData(signData)
      .paySig(sigParams.calcPaySig(WxMaConstants.XPayWxApiSigUri.REQUEST_SUBSCRIBE_SIGN, signData))
      .signature(sigParams.calcSig(signData))
      .build();
  }

  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
