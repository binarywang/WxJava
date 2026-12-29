package com.binarywang.wxjava.store.bean.category;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取店铺的类目审核单列表请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-category/api_getbizcatflowlist.html">获取店铺的类目审核单列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BizCatFlowListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 是否过滤状态（必填）
   */
  @JsonProperty("is_filter_status")
  private Boolean isFilterStatus;

  /**
   * 当 is_filter_status = true 时过滤的状态（选填）
   */
  @JsonProperty("status")
  private Integer status;

  /**
   * 偏移量（必填）
   */
  @JsonProperty("offset")
  private Integer offset;

  /**
   * 每页数量（必填）
   */
  @JsonProperty("limit")
  private Integer limit;
}
