package cn.binarywang.wx.miniapp.bean.freightinsurance;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 拉取充值订单信息响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceGetPayOrderListResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("total")
  private Integer total;

  @SerializedName("list")
  private List<Item> list;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("order_id")
    private Long orderId;

    @SerializedName("order_status")
    private Integer orderStatus;

    @SerializedName("total_price")
    private Long totalPrice;

    @SerializedName("create_time")
    private Long createTime;

    @SerializedName("pay_time")
    private Long payTime;

    @SerializedName("can_refund")
    private Integer canRefund;

    @SerializedName("refund_time")
    private Long refundTime;

    @SerializedName("refund_status")
    private Integer refundStatus;

    @SerializedName("refund_amt")
    private Long refundAmt;
  }
}
