package com.binarywang.wxjava.store.bean.league.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取带货者商品数据列表请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_gettalentproductdata.html">获取带货者商品数据列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class TalentProductDataListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 获取的商品数据类型（必填：1-近30天日成交商品数据，2-当前橱窗商品数据）
   */
  @JsonProperty("get_data_type")
  private Integer getDataType;

  /**
   * 页面下标，下标从 1 开始（必填）
   */
  @JsonProperty("page_index")
  private Integer pageIndex;

  /**
   * 单页条数，不超过 20（必填）
   */
  @JsonProperty("page_size")
  private Integer pageSize;

  /**
   * 带货者 appid（必填）
   */
  @JsonProperty("talent_appid")
  private String talentAppid;
}
