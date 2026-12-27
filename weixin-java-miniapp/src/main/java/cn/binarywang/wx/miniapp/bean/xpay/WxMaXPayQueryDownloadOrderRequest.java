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

/** 查询虚拟支付订单或资金账单下载任务请求。 */
@Getter
@Setter
@Accessors(chain = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPayQueryDownloadOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("task_id")
  private String taskId;

  /** 0现网、1沙箱。 */
  @SerializedName("env")
  private Integer env;

  /**
   * @return 用于支付签名和发送的同一份 JSON 请求体
   */
  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
