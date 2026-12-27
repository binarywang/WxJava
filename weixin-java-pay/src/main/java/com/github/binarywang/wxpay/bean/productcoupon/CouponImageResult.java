package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 图片上传响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class CouponImageResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("image_url")
  private String imageUrl;
}
