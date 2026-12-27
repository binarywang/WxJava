package com.binarywang.wxjava.store.bean.vip;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.ToString;

/** 小程序定义的会员信息。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class MiniappVipInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 小程序定义的会员身份。 */
  private String identity;
  /** 小程序定义的可选会员 ID。 */
  @JsonProperty("outer_userid")
  @JsonAlias("out_userid")
  private String outerUserId;
}
