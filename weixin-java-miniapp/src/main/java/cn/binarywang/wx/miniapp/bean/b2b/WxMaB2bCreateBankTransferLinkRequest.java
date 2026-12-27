package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 跳转银行转账页面请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bCreateBankTransferLinkRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("request_no")
  private String requestNo;
}
