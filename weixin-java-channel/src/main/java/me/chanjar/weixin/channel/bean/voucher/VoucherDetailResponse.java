package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;

/** 用户团购优惠详情。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VoucherDetailResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("voucher")
  private Voucher voucher;
}
