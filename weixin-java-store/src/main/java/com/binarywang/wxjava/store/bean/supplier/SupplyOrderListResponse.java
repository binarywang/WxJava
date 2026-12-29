package com.binarywang.wxjava.store.bean.supplier;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 供货单列表/搜索响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/supply/api_supplyorder_list.html">获取供货单列表</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class SupplyOrderListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 供货单号列表
   */
  @JsonProperty("supply_order_id_list")
  private List<String> supplyOrderIdList;

  /**
   * 下一页分页参数
   */
  @JsonProperty("next_page")
  private SupplyOrderListRequest.PageInfo nextPage;

  /**
   * 总数
   */
  @JsonProperty("total")
  private Long total;

  /**
   * 是否还有下一页
   */
  @JsonProperty("has_more")
  private Boolean hasMore;
}
