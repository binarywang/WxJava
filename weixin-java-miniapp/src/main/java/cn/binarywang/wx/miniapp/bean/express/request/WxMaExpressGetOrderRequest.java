package cn.binarywang.wx.miniapp.bean.express.request;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * <pre>
 * 获取运单请求对象.
 * 文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/express/express-by-business/api_getorder.html">获取运单数据</a>
 * </pre>
 * @author <a href="https://github.com/mr-xiaoyu">xiaoyu</a>
 * @since 2019-11-26
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"openid", "orderId", "waybillId"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressGetOrderRequest implements Serializable {
  private static final long serialVersionUID = 8239315305577639778L;

  /**
   * 订单ID
   * <pre>
   * 是否必填： 是
   * </pre>
   */
  @SerializedName("order_id")
  private String orderId;

  /**
   * 用户openid
   * <pre>
   * 是否必填： 否
   * 描述： 当add_source=2时无需填写（不发送物流服务通知）
   * </pre>
   */
  private String openid;

  /**
   * 快递公司ID
   * <pre>
   * 是否必填： 是
   * </pre>
   */
  @SerializedName("delivery_id")
  private String deliveryId;

  /**
   * 运单ID
   * <pre>
   * 是否必填： 否（获取/取消运单时按接口要求填写）
   * </pre>
   */
  @SerializedName("waybill_id")
  private String waybillId;

  /**
   * 获取打印面单类型（仅 getOrder 生效，batchGetOrder 不生效）：1-一联单，0-二联单（默认）.
   */
  @SerializedName("print_type")
  private Integer printType;

  /**
   * 保留4参数构造器以确保向后兼容.
   */
  public WxMaExpressGetOrderRequest(String orderId, String openid, String deliveryId, String waybillId) {
    this(orderId, openid, deliveryId, waybillId, null);
  }

  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
