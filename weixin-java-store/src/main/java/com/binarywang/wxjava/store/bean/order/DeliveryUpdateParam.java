package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.delivery.FreightProductInfo;

/**
 * 修改物流参数
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_changedeliveryinfo.html">修改物流信息</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"deliveryList", "changeInfos"})
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryUpdateParam implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 订单ID */
  @JsonProperty("order_id")
  private String orderId;

  /** 整单物流信息，不支持拆单 */
  @JsonProperty("delivery_list")
  private List<DeliveryInfo> deliveryList;

  /** 更新包裹物流信息，支持拆单 */
  @JsonProperty("change_infos")
  private List<ChangeInfo> changeInfos;

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"waybillId"})
  @NoArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class DeliveryInfo implements Serializable {

    private static final long serialVersionUID = 1348000697768633889L;
    /** 快递单号 */
    @JsonProperty("waybill_id")
    private String waybillId;

    /** 快递公司编码 */
    @JsonProperty("delivery_id")
    private String deliveryId;

    /** 配送方式，枚举值见DeliveryType {@link com.binarywang.wxjava.store.enums.DeliveryType} */
    @JsonProperty("deliver_type")
    private Integer deliverType;

    /** 包裹中商品信息 */
    @JsonProperty("product_infos")
    private List<FreightProductInfo> productInfos;
  }

  /**
   * 拆单修改包裹物流信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"oldInfo", "newInfo"})
  @NoArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class ChangeInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 包裹原物流信息 */
    @JsonProperty("old")
    private PackageDeliveryInfo oldInfo;

    /** 包裹新物流信息 */
    @JsonProperty("new")
    private PackageDeliveryInfo newInfo;
  }

  /**
   * 拆单包裹物流明细.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"waybillId"})
  @NoArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class PackageDeliveryInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 快递公司id */
    @JsonProperty("delivery_id")
    private String deliveryId;

    /** 快递单号 */
    @JsonProperty("waybill_id")
    private String waybillId;

    /** 包裹中的商品信息 */
    @JsonProperty("product_infos")
    private List<FreightProductInfo> productInfos;
  }
}
