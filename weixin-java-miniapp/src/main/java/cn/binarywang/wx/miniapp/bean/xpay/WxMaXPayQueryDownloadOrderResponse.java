package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 查询虚拟支付订单或资金账单下载任务结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaXPayQueryDownloadOrderResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("task_id")
  private String taskId;

  /** 0初始化、1运行中、2成功、3失败。 */
  @SerializedName("status")
  private Integer status;

  /** 仅成功时返回的临时下载链接。 */
  @SerializedName("download_url")
  private String downloadUrl;

  /** 下载链接过期时间（Unix秒）。 */
  @SerializedName("expire_at")
  private Long expireAt;
}
