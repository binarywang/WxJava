package com.github.binarywang.wxpay.bean.partnership;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 营销合作关系列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class PartnershipPage implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private List<MarketingPartnership> data;

  @SerializedName("offset")
  private Integer offset;

  @SerializedName("limit")
  private Integer limit;

  /** 首批或当前查询为空时返回。 */
  @SerializedName("total_count")
  private Long totalCount;
}
