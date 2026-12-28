package com.github.binarywang.wxpay.bean.brandcard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 名片配置发布申请结果，实际生效状态须另行查询。 */
@Getter
@Setter
@Accessors(chain = true)
public class BrandCardPublication implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("business_code")
  private String businessCode;

  @SerializedName("applyment_id")
  private String applymentId;

  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("publish_type")
  private String publishType;

  @SerializedName("scheduled_publish_time")
  private String scheduledPublishTime;
}
