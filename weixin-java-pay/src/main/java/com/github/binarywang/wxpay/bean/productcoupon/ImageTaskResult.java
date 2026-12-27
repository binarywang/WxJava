package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询图片生成任务执行结果响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class ImageTaskResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("task_id")
  private String taskId;

  @SerializedName("image_generation_type")
  private String imageGenerationType;

  @SerializedName("task_state")
  private String taskState;

  @SerializedName("combine_image_result")
  private CombineImageResult combineImageResult;

  @SerializedName("cut_out_result")
  private CutOutResult cutOutResult;
}
