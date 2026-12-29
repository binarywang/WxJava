package com.binarywang.wxjava.store.bean.category;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 获取店铺的类目权限详情响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-category/api_getcategoryrelationdetail.html">获取店铺的类目权限详情</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class CategoryRelationDetailResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 类目 ID
   */
  @JsonProperty("category_id")
  private Long categoryId;

  /**
   * 类目状态：1=生效中，2=已失效
   */
  @JsonProperty("status")
  private Integer status;

  /**
   * 失效原因
   */
  @JsonProperty("uneffective_reason")
  private String uneffectiveReason;

  /**
   * 审核材料
   */
  @JsonProperty("audit_info")
  private BizCatFlowAuditInfo auditInfo;

  /**
   * 生效时间
   */
  @JsonProperty("effective_time")
  private Long effectiveTime;

  /**
   * 失效时间
   */
  @JsonProperty("uneffective_time")
  private Long uneffectiveTime;

  /**
   * 类目资质 ID
   */
  @JsonProperty("qua_id")
  private Long quaId;
}
