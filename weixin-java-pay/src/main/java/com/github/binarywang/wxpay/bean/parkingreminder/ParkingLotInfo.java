package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 停车缴费提醒服务 - 停车场信息.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557780">提交停车场进件申请</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"phoneNumber"})
public class ParkingLotInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 停车场名称，必填，长度1~128字符
   */
  @SerializedName("parking_lot_name")
  private String parkingLotName;

  /**
   * 商户停车场ID，必填，长度1~64字符
   */
  @SerializedName("out_parking_lot_id")
  private String outParkingLotId;

  /**
   * 停车场详细地址，必填，长度1~256字符
   */
  @SerializedName("parking_lot_address")
  private String parkingLotAddress;

  /**
   * 停车场经度，必填，小数点后不超过8位
   */
  @SerializedName("longitude")
  private String longitude;

  /**
   * 停车场纬度，必填，小数点后不超过8位
   */
  @SerializedName("latitude")
  private String latitude;

  /**
   * 停车场类型，必填（PARKING_LOT_TYPE_BUSINESS_DISTRICT 等）
   */
  @SerializedName("parking_lot_type")
  private String parkingLotType;

  /**
   * 客服联系电话，必填，长度1~20字符
   */
  @SerializedName("phone_number")
  private String phoneNumber;

  /**
   * 收费告示牌图片URL，选填，长度1~512字符
   */
  @SerializedName("parking_sign_url")
  private String parkingSignUrl;

  /**
   * 停车场优惠文案列表，选填，最多6条，每条长度1~128字符
   */
  @SerializedName("notification_text_list")
  private List<String> notificationTextList;

  /**
   * 商家支付小程序appid，选填，长度1~32字符
   */
  @SerializedName("payment_mini_prog_appid")
  private String paymentMiniProgAppid;

  /**
   * 商家支付小程序path，必填，长度1~256字符
   */
  @SerializedName("payment_path")
  private String paymentPath;

  /**
   * 商家停车订单小程序appid，选填，长度1~32字符
   */
  @SerializedName("parking_order_mini_prog_appid")
  private String parkingOrderMiniProgAppid;

  /**
   * 商家停车订单小程序path，选填，长度1~256字符
   */
  @SerializedName("parking_order_path")
  private String parkingOrderPath;

  /**
   * 计费规则，选填
   */
  @SerializedName("charging_rule")
  private ParkingChargingRule chargingRule;
}
