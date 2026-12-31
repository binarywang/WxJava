package com.binarywang.wxjava.store.bean.fund;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * 提现列表响应
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"withdrawIds"})
@NoArgsConstructor
public class WithdrawListResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = -7950467108750325235L;
  /** 提现单号列表 */
  @JsonProperty("withdraw_ids")
  private List<String> withdrawIds;

}
