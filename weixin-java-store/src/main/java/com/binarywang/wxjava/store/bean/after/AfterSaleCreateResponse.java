package com.binarywang.wxjava.store.bean.after;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AfterSaleCreateResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 2680676438284658410L;

  @JsonProperty("after_sale_order_id")
  @JsonAlias("aftersale_id")
  private String afterSaleOrderId;
}
