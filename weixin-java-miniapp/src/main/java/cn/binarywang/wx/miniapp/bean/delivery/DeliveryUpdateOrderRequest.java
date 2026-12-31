package cn.binarywang.wx.miniapp.bean.delivery;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 微信小程序即时配送 配送公司更新配送单状态请求参数.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-provider/api_updateorder.html">更新配送单状态</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"wxToken", "agent"})
@Accessors(chain = true)
public class DeliveryUpdateOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 下单事件中推送的 token 字段（必填）。 */
  @SerializedName("wx_token")
  private String wxToken;

  /** 订单状态（必填）。 */
  @SerializedName("order_status")
  private Integer orderStatus;

  /** 配送单 ID（必填）。 */
  @SerializedName("waybill_id")
  private String waybillId;

  /** 附加信息（可选）。 */
  @SerializedName("action_msg")
  private String actionMsg;

  /** 状态变更时间点，Unix 秒级时间戳（必填）。 */
  @SerializedName("action_time")
  private Long actionTime;

  /** 骑手信息，骑手接单时需返回（可选）。 */
  @SerializedName("agent")
  private Agent agent;

  /** 商家 ID，由配送公司分配，可以是 dev_id 或者 appkey（必填）。 */
  @SerializedName("shopid")
  private String shopId;

  /** 唯一标识订单的 ID，由商户生成（必填）。 */
  @SerializedName("shop_order_id")
  private String shopOrderId;

  /** 商家门店编号，在配送公司侧登记（可选）。 */
  @SerializedName("shop_no")
  private String shopNo;

  /** 配送公司小程序跳转路径（必填）。 */
  @SerializedName("wxa_path")
  private String wxaPath;

  /** 预计送达时间戳，骑手接单时需返回（可选）。 */
  @SerializedName("expected_delivery_time")
  private Long expectedDeliveryTime;

  /** 骑手信息。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"name", "phone"})
  @Accessors(chain = true)
  public static class Agent implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 骑手姓名（必填）。 */
    @SerializedName("name")
    private String name;

    /** 骑手电话（必填）。 */
    @SerializedName("phone")
    private String phone;

    /** 电话是否加密，默认 0 不加密，1 表示加密（可选）。 */
    @SerializedName("is_phone_encrypted")
    private Integer isPhoneEncrypted;
  }
}
