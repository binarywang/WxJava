package com.binarywang.wxjava.store.bean.subsidy;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 获取国补订单开票信息响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/subsidy/invoicing/api_query_invoicing_info.html">获取国补订单开票信息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class SubsidyInvoicingInfoResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 开票信息回包数据
   */
  @JsonProperty("data")
  private InvoicingData data;

  /**
   * 国补订单开票信息明细
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class InvoicingData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 发票抬头，订单归属人姓名
     */
    @JsonProperty("name")
    private String name;

    /**
     * 发票税号，订单归属人身份证号
     */
    @JsonProperty("tax_no")
    private String taxNo;

    /**
     * 用户实付金额
     */
    @JsonProperty("payment_amount")
    private Long paymentAmount;

    /**
     * 国家补贴金额
     */
    @JsonProperty("subsidy_amount")
    private Long subsidyAmount;

    /**
     * 开票总金额（同时兼容官方返回示例中的 invoice_tatal_amount）
     */
    @JsonProperty("invoice_total_amount")
    @JsonAlias("invoice_tatal_amount")
    private Long invoiceTotalAmount;

    /**
     * 69 码
     */
    @JsonProperty("bar_code")
    private String barCode;

    /**
     * 设备 SN 码
     */
    @JsonProperty("sn_code")
    private String snCode;

    /**
     * 设备 IMEI1 码
     */
    @JsonProperty("imei1")
    private String imei1;

    /**
     * 设备 IMEI2 码
     */
    @JsonProperty("imei2")
    private String imei2;

    /**
     * 微信支付单号
     */
    @JsonProperty("transaction_id")
    private String transactionId;

    /**
     * 是否已上传发票信息
     */
    @JsonProperty("is_invoice_uploaded")
    private Boolean isInvoiceUploaded;

    /**
     * 能效/水效等级
     */
    @JsonProperty("efficiency")
    private String efficiency;

    /**
     * 商品型号
     */
    @JsonProperty("goods_model")
    private String goodsModel;

    /**
     * 商品名称
     */
    @JsonProperty("goods_name")
    private String goodsName;

    /**
     * 商品品牌
     */
    @JsonProperty("brand_name")
    private String brandName;

    /**
     * 购买人电话
     */
    @JsonProperty("buyer_phone")
    private String buyerPhone;

    /**
     * 商家让利金额
     */
    @JsonProperty("give_profit_amount")
    private Long giveProfitAmount;
  }
}
