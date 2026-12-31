package com.binarywang.wxjava.store.bean.fund;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * 提现提交响应
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/funds/funds/api_submitwithdraw.html">商户提现</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"withdrawId", "qrcodeTicket"})
public class WithdrawSubmitResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = -8269579250564427758L;

  /** 提现单号 */
  @JsonProperty("withdraw_id")
  private String withdrawId;

  /** 二维码ticket,可用于获取二维码和查询二维码状态 */
  @JsonProperty("qrcode_ticket")
  private String qrcodeTicket;
}
