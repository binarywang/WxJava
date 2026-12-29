package com.binarywang.wxjava.store.bean.category;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 获取保证金类目规则响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/category-rule/api_get_category_rule.html">获取保证金类目规则</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class CategoryRuleResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 保证金，单位：分（未设置时可能为空）
   */
  @JsonProperty("deposit")
  private Long deposit;
}
