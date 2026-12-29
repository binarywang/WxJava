package me.chanjar.weixin.cp.bean.externalpay;

import com.google.gson.annotations.SerializedName;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 收款项目的商户单号。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpExternalPayPaymentInfo extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("out_trade_no_list")
  private List<String> outTradeNoList;

  /** 官方示例中的每笔收款。 */
  @SerializedName("bill_list")
  private List<Bill> billList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Bill implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("out_trade_no")
    private String outTradeNo;
  }

  /**
   * 优先读取字段表中的单号列表，兼容示例中的 bill_list 对象数组。
   *
   * @return 按原顺序排列的商户单号，两个字段均缺失时返回null
   */
  public List<String> getOutTradeNoList() {
    if (outTradeNoList != null || billList == null) {
      return outTradeNoList;
    }
    return billList.stream().map(Bill::getOutTradeNo).collect(Collectors.toList());
  }
}
