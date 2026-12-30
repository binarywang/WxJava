package com.binarywang.wxjava.store.bean.league.product;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 获取联盟商品列表响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_getitemlist.html">获取联盟商品列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class LeagueItemListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 商品信息列表
   */
  @JsonProperty("items")
  private List<ItemInfo> items;

  /**
   * 是否还有剩余商品
   */
  @JsonProperty("has_more")
  private Boolean hasMore;

  /**
   * 商品总数
   */
  @JsonProperty("total_num")
  private Long totalNum;

  /**
   * 联盟商品摘要信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ItemInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品 ID
     */
    @JsonProperty("product_id")
    private Long productId;

    /**
     * 商品推广状态（1-已上架推广，2-已下架推广，4-已删除，5-未达到准入标准，7-商品下架终止推广，8-计划过期终止推广，9-商品被封禁下架终止推广，10-待生效）
     */
    @JsonProperty("status")
    private Integer status;
  }
}
