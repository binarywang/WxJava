package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 团购优惠的售卖单元。 */
@Data
public class LocalProductSku implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 平台生成的 SKU ID，更新时必填。 */
  @JsonProperty("sku_id")
  private String skuId;
  /** 实际售价，单位为分。 */
  @JsonProperty("sale_price")
  private Long salePrice;
}
