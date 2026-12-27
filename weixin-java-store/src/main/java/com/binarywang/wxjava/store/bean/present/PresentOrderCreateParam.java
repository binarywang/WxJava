package com.binarywang.wxjava.store.bean.present;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.ToString;

/** 创建并发送授权礼物的请求参数。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class PresentOrderCreateParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 活动 ID。 */
  @JsonProperty("activity_id")
  private String activityId;
  /** 收礼者 OpenID。 */
  @JsonProperty("openid")
  private String openId;
  /** 合作小店 AppID。 */
  @JsonProperty("shop_appid")
  private String shopAppId;
  /** 祝福语，最多 100 字符。 */
  @JsonProperty("wishmessage")
  private String wishMessage;
  /** 活动商品 ID。 */
  @JsonProperty("product_id")
  private String productId;
  /** 活动 SKU ID。 */
  @JsonProperty("sku_id")
  private String skuId;
  /** 可选幂等 ID。 */
  @JsonProperty("idempotent_id")
  private String idempotentId;
}
