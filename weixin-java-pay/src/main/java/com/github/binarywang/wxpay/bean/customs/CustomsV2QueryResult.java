package com.github.binarywang.wxpay.bean.customs;

import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import org.w3c.dom.Document;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 微信支付 V2 报关查询结果。 */
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
@WxXmlAlias("xml")
public class CustomsV2QueryResult extends BaseWxPayResult {
  private static final long serialVersionUID = 1L;

  @WxXmlAlias("transaction_id")
  private String transactionId;

  /** 申报明细笔数。 */
  @WxXmlAlias("count")
  private Integer count;

  /** 验核机构。 */
  @WxXmlAlias("verify_department")
  private String verifyDepartment;

  /** 验核机构交易流水号。 */
  @WxXmlAlias("verify_department_trade_id")
  private String verifyDepartmentTradeId;

  @Override
  protected void loadXml(Document document) {
    transactionId = readXmlString(document, "transaction_id");
    count = readXmlInteger(document, "count");
    verifyDepartment = readXmlString(document, "verify_department");
    verifyDepartmentTradeId = readXmlString(document, "verify_department_trade_id");
  }

  /**
   * 按微信返回的编号读取申报记录。
   *
   * @return 本次查询的申报明细，金额单位为分，未提供的金额为 null
   * @throws IllegalArgumentException 笔数超出 XML 可承载的范围
   */
  public List<Detail> getDetails() {
    if (count == null || count == 0) {
      return Collections.emptyList();
    }
    IndexedFields fields = indexedFields();
    fields.reserve(count);
    int start = fields.text("state_0").isEmpty() && !fields.text("state_1").isEmpty() ? 1 : 0;
    List<Detail> details = new ArrayList<>(count);
    for (int index = start; index < start + count; index++) {
      Detail detail = new Detail();
      detail.subOrderNo = fields.text("sub_order_no_" + index);
      detail.subOrderId = fields.text("sub_order_id_" + index);
      detail.mchCustomsNo = fields.text("mch_customs_no_" + index);
      detail.customs = fields.text("customs_" + index);
      detail.feeType = fields.text("fee_type_" + index);
      detail.orderFee = fields.number("order_fee_" + index);
      detail.duty = fields.number("duty_" + index);
      detail.transportFee = fields.number("transport_fee_" + index);
      detail.productFee = fields.number("product_fee_" + index);
      detail.state = fields.text("state_" + index);
      detail.explanation = fields.text("explanation_" + index);
      detail.modifyTime = fields.text("modify_time_" + index);
      detail.certCheckResult = fields.text("cert_check_result_" + index);
      details.add(detail);
    }
    return details;
  }

  /** 单笔申报明细，编号字段保留前导零。 */
  @Getter
  public static class Detail implements Serializable {
    private static final long serialVersionUID = 1L;

    @WxXmlAlias("sub_order_no")
    private String subOrderNo;

    @WxXmlAlias("sub_order_id")
    private String subOrderId;

    @WxXmlAlias("mch_customs_no")
    private String mchCustomsNo;

    @WxXmlAlias("customs")
    private String customs;

    @WxXmlAlias("fee_type")
    private String feeType;

    @WxXmlAlias("order_fee")
    private Integer orderFee;

    @WxXmlAlias("duty")
    private Integer duty;

    @WxXmlAlias("transport_fee")
    private Integer transportFee;

    @WxXmlAlias("product_fee")
    private Integer productFee;

    @WxXmlAlias("state")
    private String state;

    @WxXmlAlias("explanation")
    private String explanation;

    @WxXmlAlias("modify_time")
    private String modifyTime;

    @WxXmlAlias("cert_check_result")
    private String certCheckResult;
  }
}
