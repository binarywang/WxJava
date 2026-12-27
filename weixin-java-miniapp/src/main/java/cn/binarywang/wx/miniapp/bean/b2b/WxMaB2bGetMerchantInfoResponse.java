package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 获取小程序下所有商户的信息响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bGetMerchantInfoResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("mch_list")
  private List<Merchant> mchList;

  @SerializedName("total")
  private Integer total;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Merchant implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("sub_mchid")
    private String subMchid;

    @SerializedName("company_name")
    private String companyName;

    @SerializedName("bank_name")
    private String bankName;

    @SerializedName("bank_account")
    private String bankAccount;

    @SerializedName("wxpay_status")
    private String wxpayStatus;

    @SerializedName("bank_transfer_status")
    private String bankTransferStatus;
  }
}
