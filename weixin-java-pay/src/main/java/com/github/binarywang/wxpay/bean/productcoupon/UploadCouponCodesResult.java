package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 预上传券Code响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class UploadCouponCodesResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("success_code_list")
  private List<String> successCodeList;

  @SerializedName("failed_code_list")
  private List<FailedCode> failedCodeList;

  @SerializedName("already_exist_code_list")
  private List<String> alreadyExistCodeList;

  @SerializedName("duplicate_code_list")
  private List<String> duplicateCodeList;
}
