package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 跳转银行转账页面响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bCreateBankTransferLinkResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("url")
  private String url;

  @SerializedName("expire_time")
  private String expireTime;
}
