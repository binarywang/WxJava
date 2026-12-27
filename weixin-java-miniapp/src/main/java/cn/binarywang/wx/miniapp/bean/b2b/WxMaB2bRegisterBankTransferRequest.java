package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 申请开通银行转账请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bRegisterBankTransferRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("out_registration_id")
  private String outRegistrationId;
}
