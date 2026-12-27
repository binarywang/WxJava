package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 提交图片生成任务响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class SubmitImageTaskResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("task_id")
  private String taskId;

  /** 品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;
}
