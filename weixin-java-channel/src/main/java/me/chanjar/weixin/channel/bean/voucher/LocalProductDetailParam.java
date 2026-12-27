package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 团购优惠详情查询参数。 */
@Data
public class LocalProductDetailParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 平台生成的商品 ID。 */
  @JsonProperty("product_id")
  private String productId;
  /** 1 线上数据（默认），2 草稿数据，3 同时获取。 */
  @JsonProperty("data_type")
  private Integer dataType;
}
