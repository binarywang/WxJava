package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/** 免审更新团购优惠 SKU 的售价。 */
@Data
public class LocalProductAuditFreeParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 平台生成的商品 ID。 */
  @JsonProperty("product_id")
  private String productId;
  /** 带有 SKU ID 和新售价的售卖单元列表。 */
  private List<LocalProductSku> skus;
}
