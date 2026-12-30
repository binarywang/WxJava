package com.github.binarywang.wxpay.bean.productcoupon;

import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayBaseNotifyV3Result;
import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 品牌经营商品券 - 领券回调通知结果（PRODUCT_COUPON_SP.SEND）.
 * <p>
 * 官方文档：
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015780862">商品券（单券）领券回调通知</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016435717">商品券（多次优惠）领券回调通知</a>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"rawData"})
@NoArgsConstructor
public class ProductCouponSendNotifyResult
  implements Serializable, WxPayBaseNotifyV3Result<ProductCouponSendNotifyResult.DecryptNotifyResult> {
  private static final long serialVersionUID = 1L;

  /**
   * 回调通知原始数据（包含密文等，不在 toString() 输出）
   */
  private OriginNotifyResponse rawData;

  /**
   * 解密后的领券通知业务数据
   */
  private DecryptNotifyResult result;

  /**
   * 解密后的商品券领券通知详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"couponCode", "openid", "unionid", "phoneNumber", "channelCustomInfo"})
  @NoArgsConstructor
  public static class DecryptNotifyResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户券 Code（不在 toString() 输出）
     */
    @SerializedName("coupon_code")
    private String couponCode;

    /**
     * 品牌 ID
     */
    @SerializedName("brand_id")
    private String brandId;

    /**
     * 商品券 ID
     */
    @SerializedName("product_coupon_id")
    private String productCouponId;

    /**
     * 商品券批次 ID
     */
    @SerializedName("stock_id")
    private String stockId;

    /**
     * 商品券批次组 ID（仅 PROGRESSIVE_BUNDLE 多次优惠模式存在）
     */
    @SerializedName("stock_bundle_id")
    private String stockBundleId;

    /**
     * 用户券组 ID（仅 PROGRESSIVE_BUNDLE 多次优惠模式存在）
     */
    @SerializedName("user_coupon_bundle_id")
    private String userCouponBundleId;

    /**
     * 事件通知 AppID（notify_config.notify_appid）
     */
    @SerializedName("appid")
    private String appid;

    /**
     * 领券用户在 AppID 下的唯一标识（不在 toString() 输出）
     */
    @SerializedName("openid")
    private String openid;

    /**
     * 领券用户在开放平台账号下的唯一标识（不在 toString() 输出）
     */
    @SerializedName("unionid")
    private String unionid;

    /**
     * 领券时间（RFC 3339 格式）
     */
    @SerializedName("receive_time")
    private String receiveTime;

    /**
     * 发券请求流水号
     */
    @SerializedName("send_request_no")
    private String sendRequestNo;

    /**
     * 发券渠道（BRAND_MANAGE / API / RECEIVE_COMPONENT / MEMBER / STICKER_GIFT）
     */
    @SerializedName("send_channel")
    private String sendChannel;

    /**
     * 有效期开始时间（RFC 3339 格式）
     */
    @SerializedName("valid_begin_time")
    private String validBeginTime;

    /**
     * 有效期结束时间（RFC 3339 格式）
     */
    @SerializedName("valid_end_time")
    private String validEndTime;

    /**
     * 用户授权的领券手机号（不在 toString() 输出）
     */
    @SerializedName("phone_number")
    private String phoneNumber;

    /**
     * 国际电话区号（如 86）
     */
    @SerializedName("country_code")
    private String countryCode;

    /**
     * 发券接口传入的自定义附加信息
     */
    @SerializedName("attach")
    private String attach;

    /**
     * 渠道自定义信息（不在 toString() 输出）
     */
    @SerializedName("channel_custom_info")
    private String channelCustomInfo;
  }
}
