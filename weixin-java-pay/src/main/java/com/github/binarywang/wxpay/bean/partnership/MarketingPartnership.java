package com.github.binarywang.wxpay.bean.partnership;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 委托营销合作关系，时间为RFC3339格式。 */
@Getter
@Setter
@Accessors(chain = true)
public class MarketingPartnership implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("partner")
  private MarketingPartner partner;

  @SerializedName("authorized_data")
  private AuthorizedStock authorizedData;

  /** ESTABLISHED或TERMINATED。 */
  @SerializedName("state")
  private String state;

  @SerializedName("build_time")
  private String buildTime;

  @SerializedName("terminate_time")
  private String terminateTime;

  @SerializedName("create_time")
  private String createTime;

  @SerializedName("update_time")
  private String updateTime;
}
