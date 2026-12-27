package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.ToString;

/** 团购优惠列表的查询参数。 */
@Data
public class LocalProductListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商品状态；省略时查询回收站之外的全部商品。 */
  private Integer status;
  /** 每页数量，默认 10 条，最多 30 条。 */
  @JsonProperty("page_size")
  private Integer pageSize;
  /** 上一页返回的分页上下文；省略时获取首页。 */
  @ToString.Exclude
  @JsonProperty("next_key")
  private String nextKey;
}
