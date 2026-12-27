package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 发起虚拟支付订单下载任务请求。 */
@Getter
@Setter
@Accessors(chain = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPayStartDownloadOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 起始日期，yyyyMMdd。 */
  @SerializedName("begin_ds")
  private Integer beginDs;

  /** 结束日期，yyyyMMdd。 */
  @SerializedName("end_ds")
  private Integer endDs;

  /** 1代币、2道具、3订阅、4退款。 */
  @SerializedName("order_type")
  private Integer orderType;

  /** 可选，订单号或用户ID关键字。 */
  @SerializedName("order_info")
  private String orderInfo;

  /** 道具和订阅订单的发货状态。 */
  @SerializedName("is_provided")
  private Boolean isProvided;

  /** 仅退款订单有效，0全部、2已退款、4退款中、5退款失败。 */
  @SerializedName("refund_status")
  private Integer refundStatus;

  /** 0现网、1沙箱。 */
  @SerializedName("env")
  private Integer env;

  /** 1普通虚拟支付、2苹果IAP。 */
  @SerializedName("pay_channel")
  private Integer payChannel;

  /**
   * @return 用于支付签名和发送的同一份 JSON 请求体
   */
  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
