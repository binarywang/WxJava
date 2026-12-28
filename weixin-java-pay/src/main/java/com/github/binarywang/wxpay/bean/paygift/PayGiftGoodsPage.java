package com.github.binarywang.wxpay.bean.paygift;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 支付有礼活动指定商品列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class PayGiftGoodsPage implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("activity_id")
  private String activityId;

  @SerializedName("data")
  private List<Goods> data;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("offset")
  private Integer offset;

  @SerializedName("limit")
  private Integer limit;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Goods implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("goods_id")
    private String goodsId;

    @SerializedName("create_time")
    private String createTime;

    @SerializedName("update_time")
    private String updateTime;
  }
}
