package com.github.binarywang.wxpay.bean.smartguide;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 服务人员注册结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class SmartGuideRegisterResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 服务人员ID。 */
  @SerializedName("guide_id")
  private String guideId;
}
