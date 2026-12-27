package com.github.binarywang.wxpay.bean.smartguide;

import com.github.binarywang.wxpay.v3.SpecEncrypt;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 按门店查询服务人员。 */
@Getter
@Setter
@Accessors(chain = true)
public class SmartGuideQueryRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 服务商代调用时填写特约商户号。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** 必填，门店ID。 */
  @SerializedName("store_id")
  private Long storeId;

  @SerializedName("userid")
  private String userId;

  /** 手机号码明文。 */
  @SpecEncrypt
  @SerializedName("mobile")
  private String mobile;

  @SerializedName("work_id")
  private String workId;

  @SerializedName("limit")
  private Integer limit;

  @SerializedName("offset")
  private Integer offset;
}
