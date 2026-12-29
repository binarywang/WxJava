package com.binarywang.wxjava.store.bean.ewaybill;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 查询电子面单使用的物流服务请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-delivery/ewaybill/api_getserviceresult.html">查询电子面单使用的物流服务</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class EwaybillServiceResultParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 运单号（必填）
   */
  @JsonProperty("waybill_id")
  private String waybillId;

  /**
   * 快递公司 ID，配合运单号精确定位面单（选填）
   */
  @JsonProperty("delivery_id")
  private String deliveryId;
}
