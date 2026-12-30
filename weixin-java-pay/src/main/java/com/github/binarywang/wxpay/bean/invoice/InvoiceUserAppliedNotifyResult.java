package com.github.binarywang.wxpay.bean.invoice;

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
 * 微信电子发票 - 用户发票抬头填写完成通知结果（FAPIAO.USER_APPLIED）.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4015792559">用户发票抬头填写完成通知</a>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"rawData"})
@NoArgsConstructor
public class InvoiceUserAppliedNotifyResult
  implements Serializable, WxPayBaseNotifyV3Result<InvoiceUserAppliedNotifyResult.DecryptNotifyResult> {
  private static final long serialVersionUID = 1L;

  /**
   * 回调通知原始数据（包含密文等，不在 toString() 输出）
   */
  private OriginNotifyResponse rawData;

  /**
   * 解密后的用户抬头填写完成业务数据
   */
  private DecryptNotifyResult result;

  /**
   * 解密后的用户发票抬头填写完成详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class DecryptNotifyResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 微信支付分配的商户号
     */
    @SerializedName("mchid")
    private String mchid;

    /**
     * 微信支付分配的子商户号（选填，服务商模式下存在）
     */
    @SerializedName("sub_mchid")
    private String subMchid;

    /**
     * 发票申请单号（微信支付账单开票场景下为微信支付订单号）
     */
    @SerializedName("fapiao_apply_id")
    private String fapiaoApplyId;

    /**
     * 用户完成发票抬头填写的时间（RFC 3339 格式）
     */
    @SerializedName("apply_time")
    private String applyTime;
  }
}
