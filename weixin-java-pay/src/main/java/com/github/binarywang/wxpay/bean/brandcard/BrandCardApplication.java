package com.github.binarywang.wxpay.bean.brandcard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 名片配置申请标识，品牌ID必填，另两个编号二选一。 */
@Getter
@Setter
@Accessors(chain = true)
public class BrandCardApplication implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("business_code")
  private String businessCode;

  @SerializedName("applyment_id")
  private String applymentId;

  @SerializedName("brand_id")
  private String brandId;
}
