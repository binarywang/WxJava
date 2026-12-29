package cn.binarywang.wx.miniapp.bean.xpay;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;

import java.io.Serializable;

/**
 * 虚拟支付 iOS 会员订阅事件推送中的苹果订阅关系信息。
 * 适用于 {@code xpay_apple_subscribe_signing_result_notify}、
 * {@code xpay_goods_deliver_notify} 及
 * {@code xpay_apple_subscribe_unsigning_result_notify}。
 */
@Data
public class WxMaXPayAppleSubscriptionInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 苹果原始交易 ID。以 App Store 账号为维度标识用户，同一订阅道具下保持不变。
   */
  @SerializedName("OriginalTransactionId")
  @WxXmlAlias("OriginalTransactionId")
  @WxXmlCData
  private String originalTransactionId;

  /**
   * 订阅道具 ID（签约成功与解约通知返回）。
   */
  @SerializedName("ProductId")
  @WxXmlAlias("ProductId")
  @WxXmlCData
  private String productId;

  /**
   * 自动续费状态：1 开启 / 0 关闭。
   */
  @SerializedName("AutoRenewStatus")
  @WxXmlAlias("AutoRenewStatus")
  private Integer autoRenewStatus;

  /**
   * 下次续费时间或当前订阅周期结束时间（毫秒级 Unix 时间戳）。
   */
  @SerializedName("RenewalDate")
  @WxXmlAlias("RenewalDate")
  private Long renewalDate;

  /**
   * 签约成功时间（毫秒级 Unix 时间戳，签约成功通知携带）。
   */
  @SerializedName("SignedTime")
  @WxXmlAlias("SignedTime")
  private Long signedTime;

  /**
   * 解约时间（毫秒级 Unix 时间戳，解约通知携带）。
   */
  @SerializedName("UnsignedTime")
  @WxXmlAlias("UnsignedTime")
  private Long unsignedTime;
}
