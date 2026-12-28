package com.github.binarywang.wxpay.bean.partnership;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 授权的营销批次。 */
@Getter
@Setter
@Accessors(chain = true)
public class AuthorizedStock implements Serializable {
  private static final long serialVersionUID = 1L;

  /** FAVOR_STOCK为代金券，BUSIFAVOR_STOCK为商家券。 */
  @SerializedName("business_type")
  private String businessType;

  /** 券批次ID。 */
  @SerializedName("stock_id")
  private String stockId;
}
