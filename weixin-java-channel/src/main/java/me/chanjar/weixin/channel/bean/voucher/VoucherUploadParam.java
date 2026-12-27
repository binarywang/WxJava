package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/** 商家预存券码。 */
@Data
public class VoucherUploadParam implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("product_id")
  private String productId;

  @JsonProperty("sku_id")
  private String skuId;

  /** 每次最多200个，每个限48位以内的数字和字母 */
  @JsonProperty("codes")
  private List<String> codes;
}
