package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 查询虚拟支付 iOS 月结账单结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaXPayDownloadIosSettlementBillResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("bill_list")
  private List<Bill> billList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Bill implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 结算月份，yyyyMM。 */
    @SerializedName("month")
    private String month;

    /** 账单下载链接。 */
    @SerializedName("bill_url")
    private String billUrl;
  }
}
