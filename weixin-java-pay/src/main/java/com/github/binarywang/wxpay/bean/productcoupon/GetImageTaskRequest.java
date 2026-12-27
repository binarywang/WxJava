package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询图片生成任务执行结果请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class GetImageTaskRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;

  /** 必填。 */
  @SerializedName("image_generation_type")
  private String imageGenerationType;
}
