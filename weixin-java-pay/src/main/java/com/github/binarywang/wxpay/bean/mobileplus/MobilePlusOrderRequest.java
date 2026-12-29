package com.github.binarywang.wxpay.bean.mobileplus;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 高速手机+免密支付 - 申请扣款请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039068">手机+申请扣款</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"openid", "sceneInfo"})
public class MobilePlusOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众账号ID，必填，长度不超过32
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 用户标识，必填，长度不超过128
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 商品描述，必填，长度不超过127
   */
  @SerializedName("body")
  private String body;

  /**
   * 商品详情，选填，长度不超过8192
   */
  @SerializedName("detail")
  private String detail;

  /**
   * 附加数据，选填，长度不超过128
   */
  @SerializedName("attach")
  private String attach;

  /**
   * 商户订单号，必填，长度不超过32
   */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /**
   * 订单金额（单位：分），必填，须为正整数
   */
  @SerializedName("total_fee")
  private Long totalFee;

  /**
   * 货币类型，选填，默认 CNY
   */
  @SerializedName("currency")
  private String currency;

  /**
   * 订单优惠标记，选填，长度不超过32
   */
  @SerializedName("goods_tag")
  private String goodsTag;

  /**
   * 回调通知地址（HTTPS），必填，长度不超过256
   */
  @SerializedName("notify_url")
  private String notifyUrl;

  /**
   * 委托代扣签约协议号，必填，长度不超过64
   */
  @SerializedName("contract_no")
  private String contractNo;

  /**
   * 高速手机+交易场景信息，必填
   */
  @SerializedName("scene_info")
  private MobilePlusSceneInfo.Wrapper sceneInfo;

  /**
   * 终端IP，选填，长度不超过45
   */
  @SerializedName("client_ip")
  private String clientIp;

  /**
   * 商户侧设备ID，选填，长度不超过32
   */
  @SerializedName("device_id")
  private String deviceId;

  /**
   * 商户侧用户标识，选填，长度不超过32
   */
  @SerializedName("outer_id")
  private String outerId;

  /**
   * 接口版本号，选填，默认 1.0
   */
  @SerializedName("version")
  private String version;
}
