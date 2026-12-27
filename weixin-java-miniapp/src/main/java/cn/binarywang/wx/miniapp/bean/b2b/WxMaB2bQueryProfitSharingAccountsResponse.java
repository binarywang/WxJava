package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 查询分账方响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bQueryProfitSharingAccountsResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("account_list")
  private List<Account> accountList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("sharing_account_type")
    private String sharingAccountType;

    @SerializedName("sharing_account")
    private String sharingAccount;

    @SerializedName("add_time")
    private Long addTime;

    @SerializedName("update_time")
    private Long updateTime;

    @SerializedName("name")
    private String name;
  }
}
