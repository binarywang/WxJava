package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * 获取小店手机号认证状态 响应
 *
 * @author GitHub Copilot
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_privatenumbergetshopphone.html">获取小店手机号认证状态</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"phoneList", "failReason"})
public class PrivateNumberGetPhoneResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = 1L;

  /** 认证状态：1-认证成功，2-认证失败，3-运营商审核中 */
  @JsonProperty("status")
  private Integer status;

  /** 审核失败原因 */
  @JsonProperty("fail_reason")
  private String failReason;

  /** 手机号认证信息列表（历史保留字段） */
  @JsonProperty("phone_list")
  private List<PrivateNumberPhoneInfo> phoneList;

}
