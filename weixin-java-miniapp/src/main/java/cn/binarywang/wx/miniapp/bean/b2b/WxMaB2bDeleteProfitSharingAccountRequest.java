package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 删除分账方请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bDeleteProfitSharingAccountRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("payee_type")
  private String payeeType;

  /** 必填。 */
  @SerializedName("payee_id")
  private String payeeId;
}
