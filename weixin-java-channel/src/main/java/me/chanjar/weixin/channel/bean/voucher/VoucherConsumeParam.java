package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/** 核销用户的团购优惠，明文券码加 SKU ID 与加密券码二选一。 */
@Data
public class VoucherConsumeParam implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 小店内唯一的核销幂等串，最长128字节 */
  @JsonProperty("consume_request_no")
  private String consumeRequestNo;

  @JsonProperty("encrypted_codes")
  private List<String> encryptedCodes;

  @JsonProperty("codes")
  private List<String> codes;

  @JsonProperty("sku_id")
  private String skuId;

  @JsonProperty("consume_store_name")
  private String consumeStoreName;

  /** 1小程序，2到店 */
  @JsonProperty("consume_channel")
  private Integer consumeChannel;

  @JsonProperty("out_store_id")
  private String outStoreId;

  /** 启用预约时传入预约单号 */
  @JsonProperty("reserve_no")
  private String reserveNo;
}
