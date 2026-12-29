package me.chanjar.weixin.cp.bean.externalpay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 对外收款和退款记录，金额单位为分。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpExternalPayBills extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("bill_list")
  private List<Bill> billList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Bill implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("transaction_id")
    private String transactionId;

    /** 0收款，1退款。 */
    @SerializedName("bill_type")
    private Integer billType;

    /** 1已完成，3已完成有退款，退款记录不返回。 */
    @SerializedName("trade_state")
    private Integer tradeState;

    @SerializedName("pay_time")
    private Long payTime;

    @SerializedName("out_trade_no")
    private String outTradeNo;

    @SerializedName("out_refund_no")
    private String outRefundNo;

    @SerializedName("external_userid")
    private String externalUserId;

    /** 收款总金额，单位分。 */
    @SerializedName("total_fee")
    private Long totalFee;

    /** 收款或退款成员ID。 */
    @SerializedName("payee_userid")
    private String payeeUserId;

    /** 0聊天，1收款码，2直播，3产品图册，14转账，15小程序。 */
    @SerializedName("payment_type")
    private Integer paymentType;

    @SerializedName("mch_id")
    private String mchId;

    @SerializedName("remark")
    private String remark;

    @SerializedName("commodity_list")
    private List<Commodity> commodityList;

    @SerializedName("total_refund_fee")
    private Long totalRefundFee;

    @SerializedName("refund_list")
    private List<Refund> refundList;

    /** 第三方应用不可获取。 */
    @SerializedName("contact_info")
    private Contact contactInfo;

    @SerializedName("miniprogram_info")
    private MiniProgram miniProgramInfo;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Commodity implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("description")
    private String description;

    /** 商品数量。 */
    @SerializedName("amount")
    private Long amount;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Refund implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("out_refund_no")
    private String outRefundNo;

    @SerializedName("refund_userid")
    private String refundUserId;

    @SerializedName("refund_comment")
    private String refundComment;

    @SerializedName("refund_reqtime")
    private Long refundReqTime;

    /** 0已申请，1处理中，2成功，3关闭，4异常，5审批中，6审批失败，7审批取消。 */
    @SerializedName("refund_status")
    private Integer refundStatus;

    @SerializedName("refund_fee")
    private Long refundFee;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Contact implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;

    @SerializedName("phone")
    private String phone;

    @SerializedName("address")
    private String address;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class MiniProgram implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("appid")
    private String appId;

    @SerializedName("name")
    private String name;
  }
}
