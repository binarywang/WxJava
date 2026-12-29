package me.chanjar.weixin.cp.bean.externalpay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 对外收款资金流水，金额单位为分。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpExternalPayFundFlows extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("fund_flow_list")
  private List<Flow> fundFlowList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Flow implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("timestamp")
    private Long timestamp;

    /** 微信支付资金流水单号。 */
    @SerializedName("request_no")
    private String requestNo;

    /** 1退款，2手续费，3收款，4提现，5其他。 */
    @SerializedName("transaction_type")
    private Integer transactionType;

    /** 1收入，2支出。 */
    @SerializedName("fund_flow_type")
    private Integer fundFlowType;

    /** 动账金额，单位分。 */
    @SerializedName("transaction_amount")
    private Long transactionAmount;

    /** 账户余额，单位分。 */
    @SerializedName("account_balance")
    private Long accountBalance;

    @SerializedName("out_trade_no")
    private String outTradeNo;

    @SerializedName("mch_id")
    private String mchId;

    @SerializedName("operator_userid")
    private String operatorUserId;

    @SerializedName("group_list")
    private List<Group> groupList;

    @SerializedName("remark")
    private String remark;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Group implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("group_name")
    private String groupName;
  }
}
