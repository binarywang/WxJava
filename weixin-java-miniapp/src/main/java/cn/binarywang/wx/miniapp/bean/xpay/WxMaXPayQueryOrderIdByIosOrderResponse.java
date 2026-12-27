package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 通过 Apple 支付凭证号查询虚拟支付订单的返回结果。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaXPayQueryOrderIdByIosOrderResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 对应订单列表，可能为空。 */
  @SerializedName("order_info_list")
  private List<OrderInfo> orderInfoList;

  @Data
  public static class OrderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("out_trade_no")
    private String outTradeNo;

    @SerializedName("transaction_id")
    private String transactionId;

    /** Apple 订阅支付单号，可能省略。 */
    @SerializedName("web_order_line_item_id")
    private String webOrderLineItemId;

    @SerializedName("original_transaction_id")
    private String originalTransactionId;

    /** 支付时间，Unix 秒级时间戳字符串。 */
    @SerializedName("paid_time")
    private String paidTime;

    /** 实际支付金额，单位为分，接口以字符串表示。 */
    @SerializedName("paid_fee")
    private String paidFee;

    @SerializedName("paid_currency")
    private String paidCurrency;
  }
}
