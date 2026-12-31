package me.chanjar.weixin.channel.bean.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.channel.bean.base.AddressInfo;

/**
 * 解码地址数据
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 * @deprecated 请迁移至 {@link com.binarywang.wxjava.store.bean.order.DecodeAddressInfo}。
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"virtualOrderTelNumber"})
@Deprecated
public class DecodeAddressInfo extends AddressInfo {

  /** 虚拟发货订单联系方式，在发货方式为无需快递(deliver_method=1)时返回 */
  @JsonProperty("virtual_order_tel_number")
  private String virtualOrderTelNumber;
}
