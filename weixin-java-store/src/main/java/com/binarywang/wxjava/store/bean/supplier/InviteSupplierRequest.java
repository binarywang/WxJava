package com.binarywang.wxjava.store.bean.supplier;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 申请关联供货商请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/supplier/relation/api_invite_supplier.html">申请关联供货商</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class InviteSupplierRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 申请关联的供货商的 appid（必填）
   */
  @JsonProperty("supplier_appid")
  private String supplierAppid;

  /**
   * 第三方服务商 ServiceID（第三方平台代商家调用时必填）
   */
  @JsonProperty("service_id")
  private Long serviceId;

  /**
   * 第三方服务商备注信息（选填）
   */
  @JsonProperty("remark")
  private String remark;
}
