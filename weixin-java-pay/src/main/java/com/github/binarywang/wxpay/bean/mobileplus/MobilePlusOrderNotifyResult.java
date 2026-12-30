package com.github.binarywang.wxpay.bean.mobileplus;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayBaseNotifyV3Result;
import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 高速手机+免密支付 - 支付结果回调通知结果（TRANSACTION.INDUSTRY_SUCCESS / TRANSACTION.INDUSTRY_FAILED）.
 * <p>
 * 官方文档：
 * <a href="https://pay.weixin.qq.com/doc/v3/merchant/4070042569">直连商户支付结果通知</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4070042615">服务商支付结果通知</a>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"rawData"})
@NoArgsConstructor
public class MobilePlusOrderNotifyResult
  implements Serializable, WxPayBaseNotifyV3Result<MobilePlusOrderNotifyResult.DecryptNotifyResult> {
  private static final long serialVersionUID = 1L;

  /**
   * 回调通知原始数据（包含密文等，不在 toString() 输出）
   */
  private OriginNotifyResponse rawData;

  /**
   * 解密后的支付结果业务数据
   */
  private DecryptNotifyResult result;

  /**
   * 解密后的支付结果通知详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"bankType", "payer", "deviceInfo"})
  @NoArgsConstructor
  public static class DecryptNotifyResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商户号
     */
    @SerializedName("mchid")
    private String mchid;

    /**
     * 子商户号（服务商模式返回）
     */
    @SerializedName("sub_mchid")
    private String subMchid;

    /**
     * 商户公众账号 ID
     */
    @SerializedName("appid")
    private String appid;

    /**
     * 子商户公众账号 ID（服务商模式创建订单时传入才返回）
     */
    @SerializedName("sub_appid")
    private String subAppid;

    /**
     * 商户订单号
     */
    @SerializedName("out_trade_no")
    private String outTradeNo;

    /**
     * 微信支付订单号（支付成功时返回）
     */
    @SerializedName("transaction_id")
    private String transactionId;

    /**
     * 附加数据
     */
    @SerializedName("attach")
    private String attach;

    /**
     * 交易类型，固定为 AUTH
     */
    @SerializedName("trade_type")
    private String tradeType;

    /**
     * 交易状态（SUCCESS / ACCEPTED / PAY_FAIL / REFUND）
     */
    @SerializedName("trade_state")
    private String tradeState;

    /**
     * 交易状态描述
     */
    @SerializedName("trade_state_desc")
    private String tradeStateDesc;

    /**
     * 付款银行标识（不在 toString() 输出）
     */
    @SerializedName("bank_type")
    private String bankType;

    /**
     * 支付完成时间（RFC 3339 格式）
     */
    @SerializedName("success_time")
    private String successTime;

    /**
     * 支付者信息（不在 toString() 输出）
     */
    @SerializedName("payer")
    private Payer payer;

    /**
     * 订单金额信息
     */
    @SerializedName("amount")
    private Amount amount;

    /**
     * 设备信息（不在 toString() 输出）
     */
    @SerializedName("device_info")
    private DeviceInfo deviceInfo;

    /**
     * 优惠详情
     */
    @SerializedName("promotion_detail")
    private List<PromotionDetail> promotionDetail;
  }

  /**
   * 支付者信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"openid", "subOpenid"})
  @NoArgsConstructor
  public static class Payer implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户在商户 AppID 下的唯一标识（不在 toString() 输出）
     */
    @SerializedName("openid")
    private String openid;

    /**
     * 用户在子商户 AppID 下的唯一标识（服务商模式传入 sub_appid 时返回，不在 toString() 输出）
     */
    @SerializedName("sub_openid")
    private String subOpenid;
  }

  /**
   * 订单金额信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单总金额，单位：分
     */
    @SerializedName("total")
    private Integer total;

    /**
     * 用户实际支付金额，单位：分
     */
    @SerializedName("payer_total")
    private Integer payerTotal;

    /**
     * 货币类型（目前仅支持 CNY）
     */
    @SerializedName("currency")
    private String currency;

    /**
     * 订单折扣金额，单位：分
     */
    @SerializedName("discount_total")
    private Integer discountTotal;
  }

  /**
   * 设备信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"deviceIp"})
  @NoArgsConstructor
  public static class DeviceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商户侧设备 ID
     */
    @SerializedName("device_id")
    private String deviceId;

    /**
     * 商户端设备 IP（不在 toString() 输出）
     */
    @SerializedName("device_ip")
    private String deviceIp;
  }

  /**
   * 优惠详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class PromotionDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 券或者立减优惠 ID
     */
    @SerializedName("promotion_id")
    private String promotionId;

    /**
     * 优惠名称
     */
    @SerializedName("name")
    private String name;

    /**
     * 优惠范围
     */
    @SerializedName("scope")
    private String scope;

    /**
     * 优惠类型
     */
    @SerializedName("type")
    private String type;

    /**
     * 优惠券面额，单位：分
     */
    @SerializedName("amount")
    private Integer amount;

    /**
     * 活动批次 ID
     */
    @SerializedName("activity_id")
    private String activityId;

    /**
     * 微信支付出资金额，单位：分
     */
    @SerializedName("wxpay_contribute")
    private Integer wxpayContribute;

    /**
     * 商户出资金额，单位：分
     */
    @SerializedName("merchant_contribute")
    private Integer merchantContribute;

    /**
     * 其他出资方出资金额，单位：分
     */
    @SerializedName("other_contribute")
    private Integer otherContribute;
  }
}
