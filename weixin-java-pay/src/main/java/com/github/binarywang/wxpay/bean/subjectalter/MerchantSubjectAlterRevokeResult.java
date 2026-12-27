package com.github.binarywang.wxpay.bean.subjectalter;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 主体资料变更申请撤销结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class MerchantSubjectAlterRevokeResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /** SUCCESS表示撤销成功，FAIL表示失败。 */
  @SerializedName("result")
  private String result;
}
