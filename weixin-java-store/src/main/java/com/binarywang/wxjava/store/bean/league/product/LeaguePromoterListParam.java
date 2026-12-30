package com.binarywang.wxjava.store.bean.league.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取带货者列表请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_getpromoterlist.html">获取带货者列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class LeaguePromoterListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 页面下标，下标从 1 开始，默认为 1（选填）
   */
  @JsonProperty("page_index")
  private Integer pageIndex;

  /**
   * 单页带货者数，不超过 20（必填）
   */
  @JsonProperty("page_size")
  private Integer pageSize;
}
