package com.github.binarywang.wxpay.bean.mobileplus;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 高速手机+免密支付 - 通过商户订单号查询订单应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4070042584">通过商户订单号查询订单</a>
 * </p>
 */
@Data
@NoArgsConstructor
@ToString(exclude = {"payer", "sceneInfo"})
public class MobilePlusOrderQueryResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众账号ID
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 商户号
   */
  @SerializedName("mchid")
  private String mchid;

  /**
   * 商户订单号
   */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /**
   * 微信支付订单号
   */
  @SerializedName("transaction_id")
  private String transactionId;

  /**
   * 签约协议号
   */
  @SerializedName("contract_no")
  private String contractNo;

  /**
   * 商品描述
   */
  @SerializedName("body")
  private String body;

  /**
   * 商品详情
   */
  @SerializedName("detail")
  private String detail;

  /**
   * 附加数据
   */
  @SerializedName("attach")
  private String attach;

  /**
   * 交易类型（PAP）
   */
  @SerializedName("trade_type")
  private String tradeType;

  /**
   * 交易状态（SUCCESS / ACCEPTED / PAY_FAIL / REFUND / CLOSED）
   */
  @SerializedName("trade_state")
  private String tradeState;

  /**
   * 交易状态描述
   */
  @SerializedName("trade_state_desc")
  private String tradeStateDesc;

  /**
   * 付款银行
   */
  @SerializedName("bank_type")
  private String bankType;

  /**
   * 支付完成时间（RFC 3339）
   */
  @SerializedName("success_time")
  private String successTime;

  /**
   * 支付者信息
   */
  @SerializedName("payer")
  private OrderPayer payer;

  /**
   * 订单金额信息
   */
  @SerializedName("amount")
  private OrderAmount amount;

  /**
   * 商户侧设备ID
   */
  @SerializedName("device_id")
  private String deviceId;

  /**
   * 商户侧用户标识
   */
  @SerializedName("outer_id")
  private String outerId;

  /**
   * 高速手机+场景信息
   */
  @SerializedName("scene_info")
  private MobilePlusSceneInfo.Wrapper sceneInfo;

  /**
   * 支付者信息.
   */
  @Data
  @NoArgsConstructor
  @ToString(exclude = {"openid"})
  public static class OrderPayer implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户标识
     */
    @SerializedName("openid")
    private String openid;
  }

  /**
   * 订单金额信息.
   */
  @Data
  @NoArgsConstructor
  public static class OrderAmount implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单总金额（单位：分）
     */
    @SerializedName("total")
    private Long total;

    /**
     * 货币类型（默认 CNY）
     */
    @SerializedName("currency")
    private String currency;
  }
}
