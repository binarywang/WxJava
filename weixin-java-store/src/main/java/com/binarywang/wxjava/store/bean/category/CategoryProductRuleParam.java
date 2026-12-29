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
 * 获取类目下商品发布规则请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/category-rule/api_getcategoryproductrule.html">获取类目下商品发布规则</a>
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
public class CategoryProductRuleParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 类目 ID（必填）
   */
  @JsonProperty("cat_id")
  private Long catId;

  /**
   * 发布模式（必填）：0 普通模式，1 极简模式
   */
  @JsonProperty("release_mode")
  private Integer releaseMode;

  /**
   * 品牌 ID（选填）
   */
  @JsonProperty("brand_id")
  private Long brandId;
}
