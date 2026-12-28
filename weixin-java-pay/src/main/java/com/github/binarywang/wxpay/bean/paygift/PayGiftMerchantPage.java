package com.github.binarywang.wxpay.bean.paygift;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 支付有礼活动发券商户列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class PayGiftMerchantPage implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("activity_id")
  private String activityId;

  @SerializedName("data")
  private List<Merchant> data;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("offset")
  private Integer offset;

  @SerializedName("limit")
  private Integer limit;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Merchant implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("mchid")
    private String mchid;

    @SerializedName("merchant_name")
    private String merchantName;

    @SerializedName("create_time")
    private String createTime;

    @SerializedName("update_time")
    private String updateTime;
  }
}
