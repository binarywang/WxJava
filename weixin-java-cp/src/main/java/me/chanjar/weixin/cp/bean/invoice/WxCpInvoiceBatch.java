package me.chanjar.weixin.cp.bean.invoice;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 批量查询电子发票结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpInvoiceBatch extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("item_list")
  private List<WxCpInvoiceInfo> itemList;
}
