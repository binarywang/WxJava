package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 接口下载交易账单与资金账单响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bDownloadBillResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("success_bill_url")
  private String successBillUrl;

  @SerializedName("refund_bill_url")
  private String refundBillUrl;

  @SerializedName("all_bill_url")
  private String allBillUrl;

  @SerializedName("fund_bill_url")
  private String fundBillUrl;

  @SerializedName("ended_day_avail_amt")
  private Long endedDayAvailAmt;

  @SerializedName("ended_day_frozen_amt")
  private Long endedDayFrozenAmt;

  @SerializedName("ended_day_total_amt")
  private Long endedDayTotalAmt;

  @SerializedName("profit_sharing_bill_url")
  private String profitSharingBillUrl;

  @SerializedName("profit_refund_bill_url")
  private String profitRefundBillUrl;

  @SerializedName("bankpay_fund_bill_url")
  private String bankpayFundBillUrl;
}
