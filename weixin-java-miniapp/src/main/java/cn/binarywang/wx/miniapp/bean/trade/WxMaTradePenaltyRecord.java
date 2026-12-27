package cn.binarywang.wx.miniapp.bean.trade;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 小程序交易体验分的扣分记录。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaTradePenaltyRecord implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 扣分记录 ID。 */
  private String illegalOrderId;

  /** 投诉单 ID。 */
  private String complaintOrderId;

  /** 违规行为说明。 */
  private String illegalWording;

  /** 扣分状态。2 为扣分审批通过，4 为申诉中，5 为申诉驳回，6 为申诉成功。 */
  private Integer status;

  /** 扣除的体验分。 */
  private BigDecimal minusScore;

  /** 支付订单号。 */
  private String orderId;

  /** 创建时间戳。 */
  private Long illegalTime;

  /** 更新时间戳。 */
  private Long updateTime;
}
