package com.binarywang.wxjava.store.bean.vip;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 小程序会员列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class MiniappVipListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  private List<Member> list;

  /** 含小程序 OpenID 的会员信息。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  @ToString(onlyExplicitlyIncluded = true)
  public static class Member extends MiniappVipInfoResponse.Member {
    private static final long serialVersionUID = 1L;

    @JsonProperty("wxa_openid")
    private String openId;
  }
}
