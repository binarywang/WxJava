package cn.binarywang.wx.miniapp.bean.freightinsurance;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 拉取保单信息请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceGetOrderListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("openid")
  private String openid;

  /** 微信支付单号。 */
  @SerializedName("order_no")
  private String orderNo;

  @SerializedName("policy_no")
  private String policyNo;

  @SerializedName("report_no")
  private String reportNo;

  @SerializedName("delivery_no")
  private String deliveryNo;

  /** 退货运单号。 */
  @SerializedName("refund_delivery_no")
  private String refundDeliveryNo;

  /** 秒级时间戳。 */
  @SerializedName("begin_time")
  private Long beginTime;

  /** 秒级时间戳。 */
  @SerializedName("end_time")
  private Long endTime;

  @SerializedName("status_list")
  private List<Integer> statusList;

  @SerializedName("offset")
  private Integer offset;

  @SerializedName("limit")
  private Integer limit;

  @SerializedName("sort_direct")
  private Integer sortDirect;
}
