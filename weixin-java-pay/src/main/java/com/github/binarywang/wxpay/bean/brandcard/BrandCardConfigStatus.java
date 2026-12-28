package com.github.binarywang.wxpay.bean.brandcard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 商家名片配置审核及发布状态。 */
@Getter
@Setter
@Accessors(chain = true)
public class BrandCardConfigStatus implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("business_code")
  private String businessCode;

  @SerializedName("applyment_id")
  private String applymentId;

  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("applyment_state")
  private String applymentState;
}
