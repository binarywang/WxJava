package cn.binarywang.wx.miniapp.bean.delivery;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 微信小程序即时配送 模拟更新配送单状态（转发运力测试环境）请求参数.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_realmockupdateorder.html">模拟更新配送单状态</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class RealMockUpdateOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商家 ID（必填）。 */
  @SerializedName("shopid")
  private String shopId;

  /** 唯一标识订单的 ID，由商户生成（必填）。 */
  @SerializedName("shop_order_id")
  private String shopOrderId;

  /** 配送状态枚举值（必填）。 */
  @SerializedName("order_status")
  private Integer orderStatus;

  /** 状态变更时间点，Unix 秒级时间戳（必填）。 */
  @SerializedName("action_time")
  private Long actionTime;

  /** 附加信息（可选）。 */
  @SerializedName("action_msg")
  private String actionMsg;

  /** 用配送公司提供的 appSecret 加密的校验串（必填）。 */
  @SerializedName("delivery_sign")
  private String deliverySign;
}
