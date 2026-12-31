package com.binarywang.wxjava.store.bean.complaint;

import com.binarywang.wxjava.store.bean.after.AfterSaleVirtualNumberInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * 纠纷单响应
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"orderId", "history", "virtualTelNumInfo"})
@NoArgsConstructor
public class ComplaintOrderResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = 1968530826349555367L;
  /** 售后单号 */
  @JsonProperty("after_sale_order_id")
  private String afterSaleOrderId;

  /** 订单号 */
  @JsonProperty("order_id")
  private String orderId;

  /** 纠纷历史 */
  @JsonProperty("history")
  private List<ComplaintHistory> history;

  /** 纠纷单状态, 见 {@link com.binarywang.wxjava.store.enums.ComplaintStatus} */
  @JsonProperty("status")
  private Integer status;

  /** 虚拟号码 */
  @JsonProperty("virtual_tel_num_info")
  private AfterSaleVirtualNumberInfo virtualTelNumInfo;

}
