package com.github.binarywang.wxpay.bean.subjectalter;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 主体资料变更申请提交结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class MerchantSubjectAlterResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 微信支付申请单号。 */
  @SerializedName("apply_id")
  private String applyId;
}
