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
import java.util.List;

/**
 * 微信电子发票 - 发票状态变更通知结果.
 * <p>
 * 覆盖事件类型：FAPIAO.ISSUED（发票已开具）、FAPIAO.CARD_INSERTED（发票插入用户卡包）、
 * FAPIAO.REVERSED（发票已冲红）、FAPIAO.CARD_DISCARDED（发票卡券已作废）。
 * 注意：官网部分文档示例曾将 {@code fapiao_information} 误排版为对象括号套数组，
 * 按字段定义表及线上真实报文标准类型均为 JSON 数组。
 * </p>
 * <p>
 * 官方文档：
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015792570">发票开具结果通知</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015792578">发票插入用户卡包成功通知</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015792571">发票冲红结果通知</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015792560">发票卡券作废通知</a>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"rawData"})
@NoArgsConstructor
public class InvoiceStatusNotifyResult
  implements Serializable, WxPayBaseNotifyV3Result<InvoiceStatusNotifyResult.DecryptNotifyResult> {
  private static final long serialVersionUID = 1L;

  /**
   * 回调通知原始数据（包含密文等，不在 toString() 输出）
   */
  private OriginNotifyResponse rawData;

  /**
   * 解密后的电子发票状态变更业务数据
   */
  private DecryptNotifyResult result;

  /**
   * 解密后的电子发票状态变更详情.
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
     * 发票申请单号
     */
    @SerializedName("fapiao_apply_id")
    private String fapiaoApplyId;

    /**
     * 发票申请单下关联的所有发票信息列表
     */
    @SerializedName("fapiao_information")
    private List<FapiaoInformation> fapiaoInformation;
  }

  /**
   * 单张电子发票状态信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class FapiaoInformation implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商户发票单号，唯一标识一张发票
     */
    @SerializedName("fapiao_id")
    private String fapiaoId;

    /**
     * 发票状态（ISSUE_ACCEPTED / ISSUED / ISSUE_FAILED / REVERSE_ACCEPTED / REVERSED / REVERSE_FAILED）
     */
    @SerializedName("fapiao_status")
    private String fapiaoStatus;

    /**
     * 发票插卡状态（INSERT_ACCEPTED / INSERTED / DISCARD_ACCEPTED / DISCARDED）
     */
    @SerializedName("card_status")
    private String cardStatus;
  }
}
