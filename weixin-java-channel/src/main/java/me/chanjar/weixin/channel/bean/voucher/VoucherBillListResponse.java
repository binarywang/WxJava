package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;

/** 券账单列表，金额单位为分，时间均为秒级时间戳。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VoucherBillListResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("bill_list")
  private List<Bill> billList;

  @JsonProperty("page_ctx")
  private String pageCtx;

  @Data
  public static class Bill implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("voucher_name")
    private String voucherName;

    @JsonProperty("product_id")
    private String productId;

    @JsonProperty("code")
    private String code;

    @JsonProperty("order_id")
    private String orderId;

    @JsonProperty("openid")
    private String openId;

    @JsonProperty("voucher_buy_time")
    private Long voucherBuyTime;

    @JsonProperty("voucher_buy_amount")
    private Long voucherBuyAmount;

    @JsonProperty("voucher_pay_amount")
    private Long voucherPayAmount;

    @JsonProperty("mch_favor_amount")
    private Long mchFavorAmount;

    @JsonProperty("platform_favor_amount")
    private Long platformFavorAmount;

    @JsonProperty("consume_time")
    private Long consumeTime;

    @JsonProperty("consume_store_name")
    private String consumeStoreName;

    @JsonProperty("mch_settle_amount")
    private Long mchSettleAmount;

    @JsonProperty("finder_settle_amount")
    private Long finderSettleAmount;

    @JsonProperty("out_store_id")
    private String outStoreId;

    @JsonProperty("time_index")
    private Integer timeIndex;

    @JsonProperty("refund_time")
    private Long refundTime;

    @JsonProperty("mch_settle_time")
    private Long mchSettleTime;

    @JsonProperty("refund_amount")
    private Long refundAmount;

    @JsonProperty("refund_account")
    private Integer refundAccount;

    @JsonProperty("after_sale_id")
    private String afterSaleId;

    @JsonProperty("commission_fee_settle_time")
    private Long commissionFeeSettleTime;

    @JsonProperty("commission_fee")
    private Long commissionFee;
  }
}
