package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 品牌下用户会员卡的分页结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class UserMembershipCardPage implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private List<UserMembershipCard> data;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("offset")
  private Integer offset;

  @SerializedName("limit")
  private Integer limit;
}
