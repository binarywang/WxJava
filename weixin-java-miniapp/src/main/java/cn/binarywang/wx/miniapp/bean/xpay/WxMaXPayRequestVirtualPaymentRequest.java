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
 * 个人主体虚拟支付或支付中签约调起 wx.requestVirtualPayment 的签名原文参数。
 * 会员订阅文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/vips.html">会员订阅：安卓/鸿蒙</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPayRequestVirtualPaymentRequest implements Serializable {
  private static final long serialVersionUID = 7495157056049312108L;

  /**
   * 支付应用 ID。
   */
  @SerializedName("offerId")
  private String offerId;

  /**
   * 购买数量。
   */
  @SerializedName("buyQuantity")
  private Integer buyQuantity;

  /**
   * 环境，个人主体虚拟支付及会员订阅支付中签约只能为 0（现网环境；未传 null 时默认正式环境）。
   */
  @SerializedName("env")
  private Integer env;

  /**
   * 币种，目前仅支持 CNY。
   */
  @SerializedName("currencyType")
  private String currencyType;

  /**
   * 道具 ID。
   */
  @SerializedName("productId")
  private String productId;

  /**
   * 道具单价，单位为分。
   */
  @SerializedName("goodsPrice")
  private Integer goodsPrice;

  /**
   * 道具优惠价格（分），非必填，需与 goodsPrice 一起传入。
   */
  @SerializedName("activitySellingPrice")
  private Integer activitySellingPrice;

  /**
   * 商户订单号，8 到 32 位且不能以下划线开头。
   */
  @SerializedName("outTradeNo")
  private String outTradeNo;

  /**
   * 商户透传数据。
   */
  @SerializedName("attach")
  private String attach;

  /**
   * 支付中签约信息，不传则走普通支付流程。
   */
  @SerializedName("signContractInfo")
  private SignContractInfo signContractInfo;

  /**
   * 保留原有八参构造器以保持源码与二进制向后兼容。
   */
  public WxMaXPayRequestVirtualPaymentRequest(String offerId, Integer buyQuantity, Integer env,
                                              String currencyType, String productId, Integer goodsPrice,
                                              String outTradeNo, String attach) {
    this(offerId, buyQuantity, env, currencyType, productId, goodsPrice, null, outTradeNo, attach, null);
  }

  /**
   * 生成调起 wx.requestVirtualPayment 所需的支付参数（默认使用道具直购模式 short_series_goods）。
   *
   * @param sigParams 包含 AppKey 与 session_key 的签名参数
   * @return 支付参数
   */
  public WxMaXPayRequestVirtualPaymentData createPayData(WxMaXPaySigParams sigParams) {
    return createPayData(sigParams, WxMaConstants.XPayPaymentMode.GOODS);
  }

  /**
   * 生成调起 wx.requestVirtualPayment 所需的支付参数，支持指定支付模式（道具直购或代币充值）与支付中签约。
   *
   * @param sigParams 包含 AppKey 与 session_key 的签名参数
   * @param mode      支付类型，参见 {@link WxMaConstants.XPayPaymentMode}
   * @return 支付参数
   */
  public WxMaXPayRequestVirtualPaymentData createPayData(WxMaXPaySigParams sigParams, String mode) {
    if (sigParams == null) {
      throw new IllegalArgumentException("签名参数 sigParams 不能为空");
    }
    if (StringUtils.isBlank(mode)) {
      throw new IllegalArgumentException("支付模式 mode 不能为空");
    }
    if (signContractInfo != null) {
      if (env != null && env != 0) {
        throw new IllegalArgumentException("会员订阅支付中签约不支持沙箱环境，env 必须为 0");
      }
      signContractInfo.validate();
    }
    final String signData = this.toJson();
    return WxMaXPayRequestVirtualPaymentData.builder()
      .mode(mode)
      .signData(signData)
      .paySig(sigParams.calcPaySig(WxMaConstants.XPayWxApiSigUri.WXAPI, signData))
      .signature(sigParams.calcSig(signData))
      .build();
  }

  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }

  /**
   * 支付中签约附带的签约信息（{@code signContractInfo}）。
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class SignContractInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订阅道具的 ID。
     */
    @SerializedName("sign_contract_product_id")
    private String signContractProductId;

    /**
     * 签约协议号，只能是数字、大小写字母，长度不超过 32。
     */
    @SerializedName("out_contract_code")
    private String outContractCode;

    /**
     * 签约用户的名称，用于页面展示，不允许包含 ()'"<>。
     */
    @SerializedName("contract_account_name")
    private String contractAccountName;

    /**
     * 校验签约协议号与展示名称格式。
     */
    public void validate() {
      if (StringUtils.isBlank(outContractCode) || !outContractCode.matches("[A-Za-z0-9]{1,32}")) {
        throw new IllegalArgumentException("签约协议号 out_contract_code 不能为空且仅支持 1 到 32 位字母或数字");
      }
      if (StringUtils.containsAny(contractAccountName, "()'\"<>")) {
        throw new IllegalArgumentException("签约用户名称 contract_account_name 不能包含特殊字符 ()'\"<>");
      }
    }
  }
}
