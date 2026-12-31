package com.binarywang.wxjava.store.bean.fund;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * 账户信息响应
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"accountInfo"})
@NoArgsConstructor
public class AccountInfoResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = -8316068503468969533L;
  /** 账户信息 */
  @JsonProperty("account_info")
  private AccountInfo accountInfo;


}
