package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 预上传券Code请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class UploadCouponCodesRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，业务请求单号。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /** 必填。 */
  @SerializedName("code_list")
  private List<String> codeList;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;
}
