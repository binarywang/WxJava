package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import java.math.BigInteger;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 用户积分兑券事件。处理时须按兑券记录ID幂等扣减积分。 */
@Getter
@Setter
@Accessors(chain = true)
public class PointsExchangeEvent extends MemberCardIdentity {
  private static final long serialVersionUID = 1L;

  @SerializedName("record_id")
  private String recordId;

  @SerializedName("exchange_coupon_template_id")
  private String exchangeCouponTemplateId;

  @SerializedName("appid")
  private String appid;

  /** 消耗积分数，保留uint64范围。 */
  @SerializedName("deduct_points")
  private BigInteger deductPoints;

  @SerializedName("product_coupon_id")
  private String productCouponId;

  @SerializedName("product_coupon_stock_type")
  private String productCouponStockType;

  @SerializedName("stock_id")
  private String stockId;
}
