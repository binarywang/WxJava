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

/** 发起虚拟支付微信支付资金账单下载任务请求。 */
@Getter
@Setter
@Accessors(chain = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPayStartDownloadBillOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 账期，yyyyMMdd。 */
  @SerializedName("bill_date")
  private Integer billDate;

  /** 可选，不传则使用默认子商户。 */
  @SerializedName("sub_offer_id")
  private String subOfferId;

  /** 可选，0现网（默认）、1沙箱。 */
  @SerializedName("env")
  private Integer env;

  /**
   * @return 用于支付签名和发送的同一份 JSON 请求体
   */
  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
