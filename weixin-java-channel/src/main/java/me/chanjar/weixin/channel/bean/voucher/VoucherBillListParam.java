package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 券账单查询。 */
@Data
public class VoucherBillListParam implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("product_id")
  private String productId;

  /** 按核销日期查询，格式yyyy-MM-dd */
  @JsonProperty("bill_date")
  private String billDate;

  /** 每页1至100条 */
  @JsonProperty("page_size")
  private Integer pageSize;

  /** 首页传空字符串，后续传上次返回值 */
  @JsonProperty("page_ctx")
  private String pageCtx = "";
}
