package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;

/** 核销或撤销核销结果。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class VoucherOperationResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("voucher_list")
  private List<Voucher> voucherList;

  @JsonProperty("fail_voucher_list")
  private List<Failure> failVoucherList;

  @Data
  public static class Failure implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("code")
    private String code;

    @JsonProperty("sku_id")
    private String skuId;

    @JsonProperty("encrypted_code")
    private String encryptedCode;

    @JsonProperty("ret_code")
    private String retCode;

    @JsonProperty("ret_msg")
    private String retMsg;
  }
}
