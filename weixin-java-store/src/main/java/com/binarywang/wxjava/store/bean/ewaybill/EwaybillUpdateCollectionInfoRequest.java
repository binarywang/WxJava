package com.binarywang.wxjava.store.bean.ewaybill;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 修改当面激活服务核验码请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-delivery/ewaybill/api_ewaybill_update_collection_info.html">修改当面激活服务核验码</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class EwaybillUpdateCollectionInfoRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 快递单号（必填）
   */
  @JsonProperty("waybill_id")
  private String waybillId;

  /**
   * 快递公司 ID（选填）
   */
  @JsonProperty("delivery_id")
  private String deliveryId;

  /**
   * 电子面单取号时关联的商品订单号（37单号，必填）
   */
  @JsonProperty("order_id")
  private Long orderId;

  /**
   * 商品 spu_id（选填）
   */
  @JsonProperty("product_id")
  private Long productId;

  /**
   * 商品 sku_id（选填）
   */
  @JsonProperty("sku_id")
  private Long skuId;

  /**
   * 设备 SN 码（必填）
   */
  @JsonProperty("sn_code")
  private String snCode;

  /**
   * 设备 IMEI1 码（选填）
   */
  @JsonProperty("imei1_code")
  private String imei1Code;

  /**
   * 设备 IMEI2 码（选填）
   */
  @JsonProperty("imei2_code")
  private String imei2Code;
}
