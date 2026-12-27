package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;

/** 添加团购优惠的结果。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LocalProductCreateResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  private ProductIds data;

  /** 平台生成的商品与售卖单元标识。 */
  @Data
  public static class ProductIds implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("product_id")
    private String productId;
    /** SKU ID 与请求中的 SKU 顺序相同。 */
    @JsonProperty("sku_ids")
    private List<String> skuIds;
  }
}
