package com.binarywang.wxjava.store.bean.category;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 获取店铺的类目审核单列表响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-category/api_getbizcatflowlist.html">获取店铺的类目审核单列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class BizCatFlowListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 类目审核单列表
   */
  @JsonProperty("list")
  private List<BizCatFlowItem> list;
}
