package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 接口下载交易账单与资金账单请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bDownloadBillRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("mchid")
  private String mchid;

  /** 必填，账单日期，格式为 yyyyMMdd。 */
  @SerializedName("bill_date")
  private String billDate;
}
