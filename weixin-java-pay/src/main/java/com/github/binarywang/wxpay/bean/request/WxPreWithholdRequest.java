package com.github.binarywang.wxpay.bean.request;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 微信委托代扣预扣费通知请求参数.
 * <p>
 * 官方文档：https://pay.weixin.qq.com/doc/v2/merchant/4011987402
 *
 * @author chenliang
 * created on  2021-08-02 5:20 下午
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
public class WxPreWithholdRequest implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 委托代扣协议ID（路径参数，不参与 JSON 请求体序列化）
   */
  @SerializedName(value = "contract_id")
  private transient String contractId;

  /**
   * 直连商户号
   */
  @SerializedName(value = "mchid")
  private String mchId;

  /**
   * 公众号ID
   */
  @SerializedName(value = "appid")
  private String appId;

  /**
   * 预计扣款的金额信息
   */
  @SerializedName(value = "estimated_amount")
  private EstimateAmount estimateAmount;

  /**
   * 扣费持续时间（选填，在扣费等待期后能够进行扣款的时间）
   */
  @SerializedName(value = "deduct_duration")
  private DeductDuration deductDuration;

  /**
   * 保留原有四参构造器重载以保持向后兼容.
   *
   * @deprecated 请使用五参构造器或 {@link #newBuilder()} 传入 {@code deductDuration}
   */
  @Deprecated
  public WxPreWithholdRequest(String contractId, String mchId, String appId, EstimateAmount estimateAmount) {
    this(contractId, mchId, appId, estimateAmount, null);
  }

  /**
   * 预计扣费金额信息.
   */
  @Data
  public static class EstimateAmount implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 预计扣费金额（单位为分）
     */
    private Integer amount;

    /**
     * 人民币：CNY
     * 非必填
     */
    private String currency;
  }

  /**
   * 扣费持续时间.
   */
  @Data
  public static class DeductDuration implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 扣费持续时间数（目前只支持按天计算，范围 1~3 天）
     */
    private Integer count;

    /**
     * 扣费持续时间单位，默认为 "DAY"（天）
     */
    private String unit;
  }
}
