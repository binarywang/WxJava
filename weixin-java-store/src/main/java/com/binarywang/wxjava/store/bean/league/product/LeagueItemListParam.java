package com.binarywang.wxjava.store.bean.league.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取联盟商品列表请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_getitemlist.html">获取联盟商品列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class LeagueItemListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商品推广类别（选填）
   */
  @JsonProperty("type")
  private Integer type;

  /**
   * 单页商品数（必填，不超过 100）
   */
  @JsonProperty("page_size")
  private Integer pageSize;

  /**
   * 页面下标，下标从 1 开始，默认为 1
   */
  @JsonProperty("page_index")
  private Integer pageIndex;

  /**
   * 商品 ID，获取特殊推广商品时有效
   */
  @JsonProperty("product_id")
  private Long productId;

  /**
   * 是否需要返回满足筛选条件的商品总数（填 last_buffer 后该值无效）
   */
  @JsonProperty("need_total_num")
  private Boolean needTotalNum;

  /**
   * 分页游标（命中 page_size * page_index 限制时建议改用 last_buffer 顺序翻页）
   */
  @JsonProperty("last_buffer")
  private String lastBuffer;
}
