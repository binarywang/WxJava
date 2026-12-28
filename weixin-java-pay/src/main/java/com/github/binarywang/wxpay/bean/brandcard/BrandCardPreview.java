package com.github.binarywang.wxpay.bean.brandcard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 名片申请单及预览链接。 */
@Getter
@Setter
@Accessors(chain = true)
public class BrandCardPreview implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("business_code")
  private String businessCode;

  @SerializedName("applyment_id")
  private String applymentId;

  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("card_preview_url")
  private String cardPreviewUrl;

  /** RFC3339格式。 */
  @SerializedName("url_expired_time")
  private String urlExpiredTime;
}
