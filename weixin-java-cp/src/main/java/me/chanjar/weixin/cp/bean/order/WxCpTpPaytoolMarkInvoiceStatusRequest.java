package me.chanjar.weixin.cp.bean.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;

/**
 * 标记开票状态请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99437">标记开票状态</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@Accessors(chain = true)
public class WxCpTpPaytoolMarkInvoiceStatusRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("order_id")
  private String orderId;

  @SerializedName("oper_userid")
  private String operUserId;

  @SerializedName("invoice_status")
  private Integer invoiceStatus;

  @SerializedName("invoice_note")
  private String invoiceNote;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
