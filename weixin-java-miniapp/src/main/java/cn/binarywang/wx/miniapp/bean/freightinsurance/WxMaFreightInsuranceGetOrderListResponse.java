package cn.binarywang.wx.miniapp.bean.freightinsurance;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 拉取保单信息响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceGetOrderListResponse extends WxMaBaseResponse {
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

    /** 微信支付单号。 */
    @SerializedName("order_no")
    private String orderNo;

    @SerializedName("policy_no")
    private String policyNo;

    /** 保单到期时间。 */
    @SerializedName("insurance_end_date")
    private String insuranceEndDate;

    @SerializedName("report_no")
    private String reportNo;

    @SerializedName("delivery_no")
    private String deliveryNo;

    /** 退货运单号。 */
    @SerializedName("refund_delivery_no")
    private String refundDeliveryNo;

    @SerializedName("premium")
    private Long premium;

    @SerializedName("estimate_amount")
    private Long estimateAmount;

    @SerializedName("status")
    private Integer status;

    @SerializedName("pay_fail_reason")
    private String payFailReason;

    @SerializedName("pay_finish_time")
    private Long payFinishTime;

    @SerializedName("is_home_pick_up")
    private Integer isHomePickUp;
  }
}
