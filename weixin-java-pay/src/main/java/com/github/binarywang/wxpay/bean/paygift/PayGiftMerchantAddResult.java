package com.github.binarywang.wxpay.bean.paygift;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 新增发券商户结果，请检查无效商户号及原因。 */
@Getter
@Setter
@Accessors(chain = true)
public class PayGiftMerchantAddResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("activity_id")
  private String activityId;

  @SerializedName("invalid_merchant_id_list")
  private List<InvalidMerchant> invalidMerchantIdList;

  @SerializedName("add_time")
  private String addTime;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class InvalidMerchant implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("mchid")
    private String mchid;

    @SerializedName("invalid_reason")
    private String invalidReason;
  }
}
