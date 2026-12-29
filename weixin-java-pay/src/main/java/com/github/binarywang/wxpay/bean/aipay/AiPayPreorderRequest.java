package com.github.binarywang.wxpay.bean.aipay;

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
 * AI 支付（x402 预下单）- 预下单请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4035576740">AI支付预下单</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class AiPayPreorderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * x402 预下单业务信息主体，必填
   */
  @SerializedName("payment_required")
  private PaymentRequired paymentRequired;

  /**
   * 预下单业务信息主体.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class PaymentRequired implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Skill 信息，必填
     */
    @SerializedName("skill_info")
    private SkillInfo skillInfo;

    /**
     * 支付类型，必填（当前支持 GOODS_PAY）
     */
    @SerializedName("pay_type")
    private String payType;

    /**
     * 付费方式，必填（当前支持 AUTH_AND_PAY）
     */
    @SerializedName("pay_mode")
    private String payMode;

    /**
     * 授权超时时间（Unix 秒级时间戳字符串，最长15分钟），必填
     */
    @SerializedName("expires_at")
    private String expiresAt;

    /**
     * 支付信息列表，必填，至少传入1条
     */
    @SerializedName("pay_items")
    private List<PayItem> payItems;
  }

  /**
   * Skill 信息.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class SkillInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Skill 标识，必填，长度不超过64
     */
    @SerializedName("skill_id")
    private String skillId;

    /**
     * Skill 版本号，必填，长度不超过64
     */
    @SerializedName("skill_version")
    private String skillVersion;
  }

  /**
   * 支付信息项.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class PayItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 产品标识，必填，长度不超过64
     */
    @SerializedName("product_id")
    private String productId;

    /**
     * 支付信息，必填
     */
    @SerializedName("pay_data")
    private PayData payData;
  }

  /**
   * 支付信息内容.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  @ToString(exclude = {"value"})
  public static class PayData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 支付信息类型，必填（code_url / prepay_id / h5_url）
     */
    @SerializedName("type")
    private String type;

    /**
     * 支付信息内容，必填，长度不超过64
     */
    @SerializedName("value")
    private String value;
  }
}
