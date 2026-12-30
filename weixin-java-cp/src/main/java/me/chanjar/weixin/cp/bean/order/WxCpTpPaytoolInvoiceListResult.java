package me.chanjar.weixin.cp.bean.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获取发票列表响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99436">获取发票列表</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "invoiceList")
public class WxCpTpPaytoolInvoiceListResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Integer hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("invoice_list")
  private List<InvoiceInfo> invoiceList;

  public static WxCpTpPaytoolInvoiceListResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpPaytoolInvoiceListResult.class);
  }

  /**
   * 发票明细信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"taxNumber", "contactName", "contactTel", "contactAddr", "contactPostcode",
    "receiveEmail", "companyAddr", "companyTel", "bankAccountNumber"})
  public static class InvoiceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_id")
    private String orderId;

    @SerializedName("custom_corpid")
    private String customCorpId;

    @SerializedName("apply_time")
    private Long applyTime;

    @SerializedName("invoice_type")
    private Integer invoiceType;

    @SerializedName("paid_price")
    private Long paidPrice;

    @SerializedName("invoice_status")
    private Integer invoiceStatus;

    @SerializedName("invoice_title")
    private String invoiceTitle;

    @SerializedName("tax_number")
    private String taxNumber;

    @SerializedName("send_way")
    private Integer sendWay;

    @SerializedName("contact_name")
    private String contactName;

    @SerializedName("contact_tel")
    private String contactTel;

    @SerializedName("contact_addr")
    private String contactAddr;

    @SerializedName("contact_postcode")
    private String contactPostcode;

    @SerializedName("receive_email")
    private String receiveEmail;

    @SerializedName("company_addr")
    private String companyAddr;

    @SerializedName("company_tel")
    private String companyTel;

    @SerializedName("bank_name")
    private String bankName;

    @SerializedName("bank_account_number")
    private String bankAccountNumber;

    @SerializedName("invoice_note")
    private String invoiceNote;
  }
}
