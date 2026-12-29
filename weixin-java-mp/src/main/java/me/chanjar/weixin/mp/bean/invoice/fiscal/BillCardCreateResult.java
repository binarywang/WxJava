package me.chanjar.weixin.mp.bean.invoice.fiscal;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 财政电子票据-创建模板返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/FiscalReceipt/api_notaxinvoicecreatecard.html">创建财政电子票据模板</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class BillCardCreateResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 财政电子票据模板 card_id
   */
  @SerializedName("card_id")
  private String cardId;

  public static BillCardCreateResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, BillCardCreateResult.class);
  }
}
