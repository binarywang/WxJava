package com.github.binarywang.wxpay.bean.invoice;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 电子发票查询结果。
 *
 * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4015792567">查询电子发票</a>
 */
@Data
public class InvoiceResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("total_count")
  private Integer totalCount;
  @SerializedName("fapiao_information")
  private List<InvoiceInformation> fapiaoInformation;

  @Data
  public static class InvoiceInformation implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("fapiao_id")
    private String fapiaoId;
    private String status;
    @SerializedName("blue_fapiao")
    private Fapiao blueFapiao;
    @SerializedName("red_fapiao")
    private Fapiao redFapiao;
    @SerializedName("card_information")
    private CardInformation cardInformation;
    @SerializedName("total_amount")
    private Integer totalAmount;
    @SerializedName("tax_amount")
    private Integer taxAmount;
    private Integer amount;
    @SerializedName("seller_information")
    private SellerInformation sellerInformation;
    @SerializedName("buyer_information")
    private BuyerInformation buyerInformation;
    @SerializedName("extra_information")
    private ExtraInformation extraInformation;
    private List<InvoiceItem> items;
    private String remark;
    @SerializedName("fapiao_error_code")
    private String fapiaoErrorCode;
    @SerializedName("fapiao_error_message")
    private String fapiaoErrorMessage;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"password"})
  public static class Fapiao implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("fapiao_code")
    private String fapiaoCode;
    @SerializedName("fapiao_number")
    private String fapiaoNumber;
    @SerializedName("check_code")
    private String checkCode;
    private String password;
    @SerializedName("fapiao_time")
    private String fapiaoTime;
  }

  /**
   * 电子发票卡券信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"cardOpenid"})
  public static class CardInformation implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 插卡公众号 AppID.
     */
    @SerializedName("card_appid")
    private String cardAppid;

    /**
     * 用户在插卡公众号下的 OpenID.
     */
    @SerializedName("card_openid")
    private String cardOpenid;

    /**
     * 电子发票卡券模板 ID.
     */
    @SerializedName("card_id")
    private String cardId;

    /**
     * 电子发票在卡包中的编码.
     */
    @SerializedName("card_code")
    private String cardCode;

    /**
     * 发票卡券状态：INSERT_ACCEPTED、INSERTED、DISCARD_ACCEPTED、DISCARDED.
     */
    @SerializedName("card_status")
    private String cardStatus;
  }

  /**
   * 销售方信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"telephone", "bankAccount"})
  public static class SellerInformation implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 销售方名称.
     */
    private String name;

    /**
     * 销售方纳税人识别号.
     */
    @SerializedName("taxpayer_id")
    private String taxpayerId;

    /**
     * 销售方地址.
     */
    private String address;

    /**
     * 销售方电话.
     */
    private String telephone;

    /**
     * 销售方开户银行.
     */
    @SerializedName("bank_name")
    private String bankName;

    /**
     * 销售方银行账号.
     */
    @SerializedName("bank_account")
    private String bankAccount;
  }

  /**
   * 附加信息.
   */
  @Data
  public static class ExtraInformation implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 开票人（数电模式下为脱敏名称）.
     */
    private String drawer;
  }

  /**
   * 发票行信息.
   */
  @Data
  public static class InvoiceItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 税局侧规定的税收分类编码.
     */
    @SerializedName("tax_code")
    private String taxCode;

    /**
     * 货物或应税劳务、服务名称.
     */
    @SerializedName("goods_name")
    private String goodsName;

    /**
     * 规格型号.
     */
    private String specification;

    /**
     * 单位.
     */
    private String unit;

    /**
     * 数量（单位为 10^-8）.
     */
    private Long quantity;

    /**
     * 单价（单位为 10^-6 分）.
     */
    @SerializedName("unit_price")
    private Long unitPrice;

    /**
     * 单行金额（单位：分）.
     */
    private Long amount;

    /**
     * 单行税额（单位：分）.
     */
    @SerializedName("tax_amount")
    private Long taxAmount;

    /**
     * 单行金额合计（单位：分）.
     */
    @SerializedName("total_amount")
    private Long totalAmount;

    /**
     * 税率（单位为万分之一）.
     */
    @SerializedName("tax_rate")
    private Long taxRate;

    /**
     * 税收优惠政策标识.
     */
    @SerializedName("tax_prefer_mark")
    private String taxPreferMark;

    /**
     * 是否折扣行.
     */
    private Boolean discount;
  }
}
