package com.github.binarywang.wxpay.bean.customs;

import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import org.w3c.dom.Document;

/** 微信支付 V2 报关提交或修改结果。 */
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
@WxXmlAlias("xml")
public class CustomsV2DeclarationResult extends BaseWxPayResult {
  private static final long serialVersionUID = 1L;

  @WxXmlAlias("sign_type")
  private String signType;

  /** 申报状态，业务受理后仍需确认海关处理结果。 */
  @WxXmlAlias("state")
  private String state;

  /** 商户订单号。 */
  @WxXmlAlias("out_trade_no")
  private String outTradeNo;

  /** 微信支付订单号。 */
  @WxXmlAlias("transaction_id")
  private String transactionId;

  /** 商户子订单号。 */
  @WxXmlAlias("sub_order_no")
  private String subOrderNo;

  /** 微信子订单号。 */
  @WxXmlAlias("sub_order_id")
  private String subOrderId;

  /** 北京时间，格式yyyyMMddHHmmss。 */
  @WxXmlAlias("modify_time")
  private String modifyTime;

  /** UNCHECKED未核验、SAME一致、DIFFERENT不一致。 */
  @WxXmlAlias("cert_check_result")
  private String certCheckResult;

  /** 验核机构。 */
  @WxXmlAlias("verify_department")
  private String verifyDepartment;

  /** 验核机构交易流水号。 */
  @WxXmlAlias("verify_department_trade_id")
  private String verifyDepartmentTradeId;

  @Override
  protected void loadXml(Document document) {
    signType = readXmlString(document, "sign_type");
    state = readXmlString(document, "state");
    outTradeNo = readXmlString(document, "out_trade_no");
    transactionId = readXmlString(document, "transaction_id");
    subOrderNo = readXmlString(document, "sub_order_no");
    subOrderId = readXmlString(document, "sub_order_id");
    modifyTime = readXmlString(document, "modify_time");
    certCheckResult = readXmlString(document, "cert_check_result");
    verifyDepartment = readXmlString(document, "verify_department");
    verifyDepartmentTradeId = readXmlString(document, "verify_department_trade_id");
  }
}
