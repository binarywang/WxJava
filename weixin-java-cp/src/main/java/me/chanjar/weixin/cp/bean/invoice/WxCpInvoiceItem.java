package me.chanjar.weixin.cp.bean.invoice;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 电子发票凭证，发票 ID 和加密 code 共同标识一张发票。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpInvoiceItem implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 发票卡券ID，必填。 */
  @SerializedName("card_id")
  private String cardId;

  /** 加密code，必填。 */
  @SerializedName("encrypt_code")
  private String encryptCode;
}
