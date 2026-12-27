package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 查询账户余额响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bGetBalanceResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("balance_list")
  private List<Balance> balanceList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Balance implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("balance_type")
    private String balanceType;

    @SerializedName("amount")
    private String amount;

    @SerializedName("currency")
    private String currency;
  }
}
