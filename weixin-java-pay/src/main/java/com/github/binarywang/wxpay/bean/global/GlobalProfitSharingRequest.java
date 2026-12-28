package com.github.binarywang.wxpay.bean.global;

import com.github.binarywang.wxpay.v3.SpecEncrypt;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外分账请求，同一笔指令重试请沿用原分账单号。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalProfitSharingRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 二级商户号，机构或服务商必填。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** 接收方包含PERSONAL_OPENID时必填。 */
  @SerializedName("appid")
  private String appId;

  /** 接收方包含PERSONAL_SUB_OPENID时必填。 */
  @SerializedName("sub_appid")
  private String subAppId;

  /** 微信支付订单号，必填。 */
  @SerializedName("transaction_id")
  private String transactionId;

  /** 商户分账单号，不同分账和解冻指令不能混用。 */
  @SerializedName("out_order_no")
  private String outOrderNo;

  /** 提供时最多50个接收方。 */
  @SerializedName("receivers")
  private List<Receiver> receivers;

  /** 必填，设为true将剩余资金解冻给出资方，设为false可继续分账。 */
  @SerializedName("unfreeze_unsplit")
  private Boolean unfreezeUnsplit;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Receiver implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 分账币种，当前仅支持CNY。 */
    @SerializedName("currency")
    private String currency;

    /** 接收方类型。 */
    @SerializedName("type")
    private String type;

    /** 商户号或对应应用的用户标识。 */
    @SerializedName("account")
    private String account;

    /** 选填的个人姓名，传入明文，SDK在副本上加密。 */
    @SpecEncrypt
    @SerializedName("name")
    private String name;

    /** 传个人姓名时须确认已获得授权。 */
    @SerializedName("authorized")
    private Boolean authorized;

    /** 分账金额，单位为分。 */
    @SerializedName("amount")
    private Long amount;

    /** 必填，分账原因。 */
    @SerializedName("description")
    private String description;
  }
}
