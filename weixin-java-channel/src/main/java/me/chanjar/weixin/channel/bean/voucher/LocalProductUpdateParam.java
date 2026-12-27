package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 完整更新团购优惠。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LocalProductUpdateParam extends LocalProductWriteParam<String> {
  private static final long serialVersionUID = 1L;

  /** 平台生成的商品 ID。 */
  @JsonProperty("product_id")
  private String productId;
}
