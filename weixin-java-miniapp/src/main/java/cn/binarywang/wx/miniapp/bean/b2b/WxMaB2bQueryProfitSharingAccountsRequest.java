package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询分账方请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bQueryProfitSharingAccountsRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("offset")
  private Integer offset;

  @SerializedName("limit")
  private Integer limit;
}
