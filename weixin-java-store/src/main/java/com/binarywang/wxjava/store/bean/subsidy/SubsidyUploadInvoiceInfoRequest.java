package com.binarywang.wxjava.store.bean.subsidy;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 上传国补订单发票信息请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/subsidy/invoicing/api_upload_invoice_info.html">上传国补订单发票信息</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class SubsidyUploadInvoiceInfoRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 订单 id（必填）
   */
  @JsonProperty("order_id")
  private String orderId;

  /**
   * 发票代码（发票类型为 90 时可选填）
   */
  @JsonProperty("invoice_code")
  private String invoiceCode;

  /**
   * 发票号码（必填）
   */
  @JsonProperty("invoice_no")
  private String invoiceNo;

  /**
   * 开票时间，秒级时间戳，要求小于当前时间（必填）
   */
  @JsonProperty("invoice_date")
  private Long invoiceDate;

  /**
   * 发票文件 media_id（必填，通过上传国补订单发票文件接口获得）
   */
  @JsonProperty("invoice_media_id")
  private String invoiceMediaId;

  /**
   * 发票类型（必填：01-增值税专用发票，04-纸质普通发票，09-数电专票，10-电子普通发票，90-数电普票）
   */
  @JsonProperty("invoice_type")
  private String invoiceType;

  /**
   * 发票校验码（发票类型为 10 或 04 时必填；01、09、90 时选填）
   */
  @JsonProperty("invoice_check_code")
  private String invoiceCheckCode;

  /**
   * 税价合计，单位(分)（必填）
   */
  @JsonProperty("invoice_total_amount")
  private Long invoiceTotalAmount;

  /**
   * 发票税额，单位(分)（必填）
   */
  @JsonProperty("invoice_tax_amount")
  private Long invoiceTaxAmount;

  /**
   * 销售企业名称（必填）
   */
  @JsonProperty("sales_enterprise_name")
  private String salesEnterpriseName;

  /**
   * 销售方纳税人识别号（必填）
   */
  @JsonProperty("tax_payer")
  private String taxPayer;

  /**
   * 数量（必填）
   */
  @JsonProperty("num")
  private Integer num;

  /**
   * 货物或应税劳务服务名（必填）
   */
  @JsonProperty("service_name")
  private String serviceName;

  /**
   * 发票备注事项（部分场景必填，请参考国家补贴发票要求说明-备注事项）
   */
  @JsonProperty("remark")
  private String remark;

  /**
   * 发票规格型号（必填）
   */
  @JsonProperty("invoice_goods_model")
  private String invoiceGoodsModel;
}
