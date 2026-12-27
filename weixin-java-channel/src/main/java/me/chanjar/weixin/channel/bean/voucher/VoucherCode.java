package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 用户券标识，使用解码后的加密券码，或明文券码和 SKU ID。 */
@Data
public class VoucherCode implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("encrypted_code")
  private String encryptedCode;

  @JsonProperty("code")
  private String code;

  @JsonProperty("sku_id")
  private String skuId;
}
