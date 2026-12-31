package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 申请查看订单真实号码请求参数.
 *
 * @author WxJava
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-order/api_applyrealnumber.html">申请查看订单真实号码</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"applyReason", "picMediaIds"})
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(Include.NON_NULL)
public class RealNumberApplyParam implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 订单号 */
  @JsonProperty("order_id")
  private String orderId;

  /** 申请原因枚举值（1无法发货 2无法售后 3无法处理客诉 4无法处理物流包裹 5其他） */
  @JsonProperty("apply_type")
  private Integer applyType;

  /** 申请原因 */
  @JsonProperty("apply_reason")
  private String applyReason;

  /** 申请原因图片证明，1-5 张 */
  @JsonProperty("pic_media_ids")
  private List<String> picMediaIds;
}
