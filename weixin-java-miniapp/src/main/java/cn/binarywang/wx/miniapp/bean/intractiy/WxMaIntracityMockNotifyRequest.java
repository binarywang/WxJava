package cn.binarywang.wx.miniapp.bean.intractiy;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 同城配送模拟回调接口请求（仅用于沙箱环境）。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/same_city_distribution/api_intracity_mocknotify.html">模拟回调接口</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaIntracityMockNotifyRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 微信订单号，可单独使用 wxOrderId。 */
  @SerializedName("wx_order_id")
  private String wxOrderId;

  /** 门店 ID，与 storeOrderId 成对出现。 */
  @SerializedName("wx_store_id")
  private String wxStoreId;

  /** 门店订单号，与 wxStoreId 成对出现。 */
  @SerializedName("store_order_id")
  private String storeOrderId;

  /**
   * 订单状态（必填）：10000-订单创建成功，20000-商家取消订单，20001-配送方取消订单，
   * 30000-配送员接单，40000-配送员到店，50000-配送中，60000-配送员撤单，
   * 70000-配送完成，90000-配送异常。
   */
  @SerializedName("order_status")
  private Integer orderStatus;
}
