package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;

/** 团购优惠列表和分页上下文。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LocalProductListResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("product_ids")
  private List<String> productIds;
  @ToString.Exclude
  @JsonProperty("next_key")
  private String nextKey;
  @JsonProperty("total_num")
  private Long totalNum;
}
