package me.chanjar.weixin.mp.bean.invoice.platform;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 电子发票开票平台-将电子发票卡券插入用户卡包请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/platform/api_insertinvoice.html">将电子发票卡券插入用户卡包</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class InvoicePlatformInsertRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 发票 order_id，即商户给用户授权开票的订单号（必填）
   */
  @SerializedName("order_id")
  private String orderId;

  /**
   * 发票 card_id（必填）
   */
  @SerializedName("card_id")
  private String cardId;

  /**
   * 该订单号授权时使用的 appid，一般为商户 appid（必填）
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 发票具体内容（必填）
   */
  @SerializedName("card_ext")
  private CardExt cardExt;

  @Override
  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }

  /**
   * 发票具体内容包装对象.
   */
  @Data
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class CardExt implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 随机字符串，防止重复（必填）
     */
    @SerializedName("nonce_str")
    private String nonceStr;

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
     * 发票用户信息（必填）
     */
    @SerializedName("invoice_user_data")
    private InvoiceUserData invoiceUserData;
  }

  /**
   * 发票用户信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class InvoiceUserData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 发票金额，以分为单位（必填）
     */
    @SerializedName("fee")
    private Long fee;

    /**
     * 发票抬头（必填）
     */
    @SerializedName("title")
    private String title;

    /**
     * 开票时间，为 10 位时间戳（utc+8）（必填）
     */
    @SerializedName("billing_time")
    private Long billingTime;

    /**
     * 发票号码；数电发票传 20 位发票号码（必填）
     */
    @SerializedName("billing_no")
    private String billingNo;

    /**
     * 发票代码；数电发票发票代码为空字符串（必填，不可为 null）
     */
    @SerializedName("billing_code")
    private String billingCode;

    /**
     * 商品详情结构（选填）
     */
    @SerializedName("info")
    private List<InfoItem> info;

    /**
     * 不含税金额，以分为单位（必填）
     */
    @SerializedName("fee_without_tax")
    private Long feeWithoutTax;

    /**
     * 税额，以分为单位（必填）
     */
    @SerializedName("tax")
    private Long tax;

    /**
     * 发票 PDF 文件上传后生成的 s_media_id（必填）
     */
    @SerializedName("s_pdf_media_id")
    private String sPdfMediaId;

    /**
     * 其它消费附件的 PDF，如行程单、水单等（选填）
     */
    @SerializedName("s_trip_pdf_media_id")
    private String sTripPdfMediaId;

    /**
     * 校验码；数电发票校验码为空字符串（必填，不可为 null）
     */
    @SerializedName("check_code")
    private String checkCode;

    /**
     * 购买方纳税人识别号（选填）
     */
    @SerializedName("buyer_number")
    private String buyerNumber;

    /**
     * 购买方地址、电话（选填）
     */
    @SerializedName("buyer_address_and_phone")
    private String buyerAddressAndPhone;

    /**
     * 购买方开户行及账号（选填）
     */
    @SerializedName("buyer_bank_account")
    private String buyerBankAccount;

    /**
     * 销售方纳税人识别号（选填）
     */
    @SerializedName("seller_number")
    private String sellerNumber;

    /**
     * 销售方地址、电话（选填）
     */
    @SerializedName("seller_address_and_phone")
    private String sellerAddressAndPhone;

    /**
     * 销售方开户行及账号（选填）
     */
    @SerializedName("seller_bank_account")
    private String sellerBankAccount;

    /**
     * 备注，发票右下角处（选填）
     */
    @SerializedName("remarks")
    private String remarks;

    /**
     * 收款人，发票左下角处（选填）
     */
    @SerializedName("cashier")
    private String cashier;

    /**
     * 开票人，发票下方处（选填）
     */
    @SerializedName("maker")
    private String maker;
  }

  /**
   * 商品详情项.
   */
  @Data
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class InfoItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 项目名称（必填）
     */
    @SerializedName("name")
    private String name;

    /**
     * 项目数量（选填）
     */
    @SerializedName("num")
    private BigDecimal num;

    /**
     * 项目单位，如个（选填）
     */
    @SerializedName("unit")
    private String unit;

    /**
     * 项目单价，以分为单位（必填）
     */
    @SerializedName("price")
    private BigDecimal price;
  }
}
