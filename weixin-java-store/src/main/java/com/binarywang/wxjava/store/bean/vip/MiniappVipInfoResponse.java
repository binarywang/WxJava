package com.binarywang.wxjava.store.bean.vip;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 小程序会员信息及其关联小店。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class MiniappVipInfoResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  private Member info;

  /** 小程序会员和已关联的小店。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  @ToString(onlyExplicitlyIncluded = true)
  public static class Member extends MiniappVipInfo {
    private static final long serialVersionUID = 1L;

    @JsonProperty("related_shop_appid")
    private List<String> relatedShopAppIds;
  }
}
