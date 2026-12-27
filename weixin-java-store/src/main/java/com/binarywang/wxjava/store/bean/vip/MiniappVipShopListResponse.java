package com.binarywang.wxjava.store.bean.vip;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 小程序已关联的小店列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class MiniappVipShopListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  private List<Shop> list;

  /** 已关联的小店。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class Shop implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("shop_appid")
    private String shopAppId;
  }
}
