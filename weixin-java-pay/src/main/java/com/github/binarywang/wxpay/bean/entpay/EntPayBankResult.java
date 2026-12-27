package com.github.binarywang.wxpay.bean.entpay;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.w3c.dom.Document;

import java.io.Serializable;

/**
 * <pre>
 * 企业付款到银行卡的响应结果.
 * Created by Binary Wang on 2017/12/21.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@WxXmlAlias("xml")
public class EntPayBankResult extends BaseWxPayResult implements Serializable {
  private static final long serialVersionUID = 3449707749935227689L;

  /**
   * 代付金额.
   */
  @WxXmlAlias("amount")
  private Integer amount;

  /**
   * 商户企业付款单号.
   */
  @WxXmlAlias("partner_trade_no")
  private String partnerTradeNo;

  //############以下字段在return_code 和result_code都为SUCCESS的时候有返回##############
  /**
   * 微信企业付款单号.
   * 代付成功后，返回的内部业务单号
   */
  @WxXmlAlias("payment_no")
  private String paymentNo;

  /**
   * 手续费金额.
   * RMB：分
   */
  @WxXmlAlias("cmms_amt")
  private Integer cmmsAmount;

  @Override
  protected void loadXml(Document d) {
    amount = readXmlInteger(d, "amount");
    partnerTradeNo = readXmlString(d, "partner_trade_no");
    paymentNo = readXmlString(d, "payment_no");
    cmmsAmount = readXmlInteger(d, "cmms_amt");
  }
}
