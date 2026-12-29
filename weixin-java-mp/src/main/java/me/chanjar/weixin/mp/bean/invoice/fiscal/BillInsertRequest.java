package me.chanjar.weixin.mp.bean.invoice.fiscal;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 财政电子票据-票据插入用户卡包请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/FiscalReceipt/api_notaxinvoiceinsert.html">票据插入用户卡包</a>
 * 注：官方文档字段表省略了 {@code user_card} 下的 {@code invoice_user_data} 层级且示例中 {@code billing_time} 为字符串，
 * 此处按官方请求示例及同源电子发票插卡结构发送 {@code card_ext.user_card.invoice_user_data}，{@code billing_time} 按字段表使用整型秒级时间戳。
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class BillInsertRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 财政电子票据 order_id（必填）
   */
  @SerializedName("order_id")
  private String orderId;

  /**
   * 财政电子票据 card_id（必填）
   */
  @SerializedName("card_id")
  private String cardId;

  /**
   * 该订单号授权时使用的 appid，一般为执收单位 appid（必填）
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 财政电子票据具体内容（必填）
   */
  @SerializedName("card_ext")
  private CardExt cardExt;

  /**
   * 快速构造财政电子票据插卡请求.
   *
   * @param orderId         订单 ID
   * @param cardId          模板 card_id
   * @param appid           执收单位 appid
   * @param invoiceUserData 票据详情数据
   * @return 请求对象
   */
  public static BillInsertRequest of(String orderId, String cardId, String appid, InvoiceUserData invoiceUserData) {
    return BillInsertRequest.builder()
      .orderId(orderId)
      .cardId(cardId)
      .appid(appid)
      .cardExt(CardExt.builder()
        .userCard(UserCard.builder()
          .invoiceUserData(invoiceUserData)
          .build())
        .build())
      .build();
  }

  @Override
  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }

  /**
   * 财政电子票据具体内容包装对象.
   */
  @Data
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class CardExt implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户信息结构体（必填）
     */
    @SerializedName("user_card")
    private UserCard userCard;
  }

  /**
   * 用户信息结构体.
   */
  @Data
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class UserCard implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 财政电子票据核心数据（必填）
     */
    @SerializedName("invoice_user_data")
    private InvoiceUserData invoiceUserData;
  }

  /**
   * 财政电子票据核心数据.
   */
  @Data
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class InvoiceUserData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 财政电子票据的金额，以分为单位（必填）
     */
    @SerializedName("fee")
    private Long fee;

    /**
     * 财政电子票据的缴费单位（必填）
     */
    @SerializedName("title")
    private String title;

    /**
     * 财政电子票据的开票时间，为 10 位时间戳（utc+8）（必填）
     */
    @SerializedName("billing_time")
    private Long billingTime;

    /**
     * 财政电子票据代码（必填）
     */
    @SerializedName("billing_no")
    private String billingNo;

    /**
     * 财政电子票据号码（必填）
     */
    @SerializedName("billing_code")
    private String billingCode;

    /**
     * 财政电子票据 PDF 文件上传后生成的 s_media_id（必填）
     */
    @SerializedName("s_pdf_media_id")
    private String sPdfMediaId;
  }
}
