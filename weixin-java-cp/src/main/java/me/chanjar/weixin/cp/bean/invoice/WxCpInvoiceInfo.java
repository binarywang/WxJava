package me.chanjar.weixin.cp.bean.invoice;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/** 企业微信电子发票详情，金额以分为单位。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpInvoiceInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("card_id")
  private String cardId;

  @SerializedName("begin_time")
  private Long beginTime;

  @SerializedName("end_time")
  private Long endTime;

  @SerializedName("openid")
  private String openId;

  @SerializedName("type")
  private String type;

  @SerializedName("payee")
  private String payee;

  @SerializedName("detail")
  private String detail;

  @SerializedName("user_info")
  private UserInfo userInfo;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class UserInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 含税总额（分）。 */
    @SerializedName("fee")
    private Long fee;

    @SerializedName("title")
    private String title;

    /** 开票时间，秒级时间戳。 */
    @SerializedName("billing_time")
    private Long billingTime;

    /** 发票代码，全电发票的号码也在此字段。 */
    @SerializedName("billing_no")
    private String billingNo;

    /** 发票号码。 */
    @SerializedName("billing_code")
    private String billingCode;

    @SerializedName("info")
    private List<LineItem> info;

    /** 不含税金额（分）。 */
    @SerializedName("fee_without_tax")
    private Long feeWithoutTax;

    /** 税额（分）。 */
    @SerializedName("tax")
    private Long tax;

    @SerializedName("detail")
    private String detail;

    @SerializedName("pdf_url")
    private String pdfUrl;

    /** 行程单等附件地址。 */
    @SerializedName("trip_pdf_url")
    private String tripPdfUrl;

    @SerializedName("reimburse_status")
    private String reimburseStatus;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("check_code")
    private String checkCode;

    @SerializedName("buyer_number")
    private String buyerNumber;

    @SerializedName("buyer_address_and_phone")
    private String buyerAddressAndPhone;

    @SerializedName("buyer_bank_account")
    private String buyerBankAccount;

    @SerializedName("seller_number")
    private String sellerNumber;

    @SerializedName("seller_address_and_phone")
    private String sellerAddressAndPhone;

    @SerializedName("seller_bank_account")
    private String sellerBankAccount;

    @SerializedName("remarks")
    private String remarks;

    @SerializedName("cashier")
    private String cashier;

    @SerializedName("maker")
    private String maker;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class LineItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;

    /** 数量。 */
    @SerializedName("num")
    private BigDecimal num;

    @SerializedName("unit")
    private String unit;

    /** 项目金额（分）。 */
    @SerializedName("fee")
    private Long fee;

    /** 单价（分）。 */
    @SerializedName("price")
    private BigDecimal price;
  }
}
