package com.github.binarywang.wxpay.bean.parking;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信支付分停车服务 - 查询车牌服务开通信息请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012534043">查询车牌服务开通信息</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class PlateServiceQueryRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众账号ID（必填，未传时默认取配置中的 appId）
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 车牌号（必填）
   * <p>
   * 仅包括省份+车牌，不包括特殊字符。
   * </p>
   */
  @SerializedName("plate_number")
  private String plateNumber;

  /**
   * 用户标识（必填）
   */
  @SerializedName("openid")
  private String openid;

  /**
   * 车牌颜色（必填）
   * <p>
   * 可选取值：BLUE、GREEN、YELLOW、BLACK、WHITE、LIMEGREEN。
   * </p>
   */
  @SerializedName("plate_color")
  private String plateColor;
}
