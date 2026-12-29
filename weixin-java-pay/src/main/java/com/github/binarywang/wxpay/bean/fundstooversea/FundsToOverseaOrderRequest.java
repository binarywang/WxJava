package com.github.binarywang.wxpay.bean.fundstooversea;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 平台收付通跨境付款 - 申请资金出境请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4012476113">申请资金出境</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"sellerInfo", "expressInfo", "payeeInfo"})
public class FundsToOverseaOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商户出境单号（必填，字母数字及_-组成，长度不超过64）
   */
  @SerializedName("out_order_id")
  private String outOrderId;

  /**
   * 二级商户号（必填）
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 微信支付订单号（必填）
   */
  @SerializedName("transaction_id")
  private String transactionId;

  /**
   * 出境人民币金额，单位：分（必填）
   */
  @SerializedName("amount")
  private Long amount;

  /**
   * 境外收款币种（必填，如 USD、HKD 等）
   */
  @SerializedName("foreign_currency")
  private String foreignCurrency;

  /**
   * 商品信息（最多10条）
   */
  @SerializedName("goods_info")
  private List<GoodsInfo> goodsInfo;

  /**
   * 卖家信息（必填）
   */
  @SerializedName("seller_info")
  private SellerInfo sellerInfo;

  /**
   * 物流信息（预售定金单独出境时选填，其他场景必填）
   */
  @SerializedName("express_info")
  private ExpressInfo expressInfo;

  /**
   * 收款人信息（必填）
   */
  @SerializedName("payee_info")
  private PayeeInfo payeeInfo;

  /**
   * 预售信息（选填）
   */
  @SerializedName("presale_info")
  private PresaleInfo presaleInfo;

  /**
   * 商品信息
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class GoodsInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("goods_name")
    private String goodsName;

    @SerializedName("goods_category")
    private String goodsCategory;

    @SerializedName("goods_unit_price")
    private Long goodsUnitPrice;

    @SerializedName("goods_quantity")
    private Long goodsQuantity;
  }

  /**
   * 卖家信息
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  @ToString(exclude = {"overseaBusinessName", "overseaShopName", "sellerId"})
  public static class SellerInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("oversea_business_name")
    private String overseaBusinessName;

    @SerializedName("oversea_shop_name")
    private String overseaShopName;

    @SerializedName("seller_id")
    private String sellerId;
  }

  /**
   * 物流信息
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  @ToString(exclude = {"courierNumber"})
  public static class ExpressInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("courier_number")
    private String courierNumber;

    @SerializedName("express_company_name")
    private String expressCompanyName;
  }

  /**
   * 收款人信息
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  @ToString(exclude = {"payeeId"})
  public static class PayeeInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("payee_id")
    private String payeeId;
  }

  /**
   * 预售信息
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class PresaleInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("type")
    private String type;

    @SerializedName("total_amount")
    private Long totalAmount;

    @SerializedName("deposit_transaction_id")
    private String depositTransactionId;

    @SerializedName("balance_transaction_id")
    private String balanceTransactionId;
  }
}
