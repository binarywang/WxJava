package com.binarywang.wxjava.store.bean.compass.shop.v2;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.ToString;

/** 罗盘数据关联的帐号信息。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class CompassShopAccountInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("account_id")
  private String accountId;

  private String nickname;

  @JsonProperty("head_img_url")
  private String headImgUrl;

  @JsonProperty("account_type")
  private Integer accountType;

  private String industry;
}
