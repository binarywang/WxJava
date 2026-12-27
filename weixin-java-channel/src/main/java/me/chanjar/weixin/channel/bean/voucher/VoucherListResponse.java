package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;

/** 用户团购优惠列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VoucherListResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("openid")
  private String openId;

  @JsonProperty("voucher_list")
  private List<Voucher> voucherList;

  @JsonProperty("page_ctx")
  private String pageCtx;
}
