package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/** 撤销核销，同订单最多10张券。 */
@Data
public class VoucherRevokeParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 小店内唯一的撤销幂等串 */
  @JsonProperty("revoke_request_no")
  private String revokeRequestNo;

  /** 微信协议字段拼写为reovke_vouchers */
  @JsonProperty("reovke_vouchers")
  private List<VoucherCode> revokeVouchers;

  /** 次卡必须传入原核销单号 */
  @JsonProperty("consume_request_no")
  private String consumeRequestNo;
}
