package com.github.binarywang.wxpay.bean.mobileplus;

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
 * 高速手机+免密支付 - 签解约回调通知结果（ENTRUST.SIGN / ENTRUST.TERMINATE）.
 * <p>
 * 官方文档：
 * <a href="https://pay.weixin.qq.com/doc/v3/merchant/4070042543">直连商户签解约通知</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4070042606">服务商签解约通知</a>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"rawData"})
@NoArgsConstructor
public class MobilePlusContractNotifyResult
  implements Serializable, WxPayBaseNotifyV3Result<MobilePlusContractNotifyResult.DecryptNotifyResult> {
  private static final long serialVersionUID = 1L;

  /**
   * 回调通知原始数据（包含密文等，不在 toString() 输出）
   */
  private OriginNotifyResponse rawData;

  /**
   * 解密后的签解约业务数据
   */
  private DecryptNotifyResult result;

  /**
   * 解密后的签解约回调详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"openid", "subOpenid", "plateNumber"})
  @NoArgsConstructor
  public static class DecryptNotifyResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 微信支付分配的商户号（兼容官网文档正文 mchid 与示例 mch_id 两种字段名）
     */
    @SerializedName(value = "mchid", alternate = {"mch_id"})
    private String mchid;

    /**
     * 子商户号（服务商模式返回）
     */
    @SerializedName("sub_mchid")
    private String subMchid;

    /**
     * 商户 AppID
     */
    @SerializedName("appid")
    private String appid;

    /**
     * 子商户 AppID（服务商模式返回）
     */
    @SerializedName("sub_appid")
    private String subAppid;

    /**
     * 商户 AppID 下的用户标识（不在 toString() 输出）
     */
    @SerializedName("openid")
    private String openid;

    /**
     * 子商户 AppID 下的用户标识（服务商模式返回，不在 toString() 输出）
     */
    @SerializedName("sub_openid")
    private String subOpenid;

    /**
     * 签约方案 ID
     */
    @SerializedName("plan_id")
    private String planId;

    /**
     * 微信支付生成的手机+签约协议号
     */
    @SerializedName("contract_id")
    private String contractId;

    /**
     * 商户侧签约号（对应预签约请求中的 out_contract_code）
     */
    @SerializedName("contract_code")
    private String contractCode;

    /**
     * 变更事件（ADD：已签约；DELETE：已解约）
     */
    @SerializedName("change_type")
    private String changeType;

    /**
     * 操作时间（RFC 3339 格式）
     */
    @SerializedName("operate_time")
    private String operateTime;

    /**
     * 车牌号（不在 toString() 输出）
     */
    @SerializedName("plate_number")
    private String plateNumber;

    /**
     * 车牌颜色，与车牌号共同构成判重键
     */
    @SerializedName("plate_color")
    private String plateColor;
  }
}
