package com.github.binarywang.wxpay.bean.brandcard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 交易连接名片申请。 */
@Getter
@Setter
@Accessors(chain = true)
public class BrandCardLinkApplication extends BrandCardLink {
  private static final long serialVersionUID = 1L;

  @SerializedName("business_code")
  private String businessCode;
}
