package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 发起虚拟支付微信支付资金账单下载任务结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaXPayStartDownloadBillOrderResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 下载任务ID。 */
  @SerializedName("task_id")
  private String taskId;
}
