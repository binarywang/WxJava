package com.github.binarywang.wxpay.bean.entpay;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.w3c.dom.Document;

import java.io.Serializable;

/**
 * <pre>
 * 企业付款到银行卡查询返回结果.
 * Created by Binary Wang on 2017/12/21.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"bankNoMd5", "trueNameMd5"})
@NoArgsConstructor
@WxXmlAlias("xml")
public class EntPayBankQueryResult extends BaseWxPayResult implements Serializable {
  private static final long serialVersionUID = -8336631015989500746L;

  /**
   * 商户企业付款单号
   */
  @WxXmlAlias("partner_trade_no")
  private String partnerTradeNo;

  /**
   * 微信企业付款单号.
   * 即为微信内部业务单号
   */
  @WxXmlAlias("payment_no")
  private String paymentNo;

  /**
   * 银行卡号.
   * 收款用户银行卡号(MD5加密)
   */
  @WxXmlAlias("bank_no_md5")
  private String bankNoMd5;

  /**
   * 用户真实姓名.
   * 收款人真实姓名（MD5加密）
   */
  @WxXmlAlias("true_name_md5")
  private String trueNameMd5;

  /**
   * 付款金额.
   */
  @WxXmlAlias("amount")
  private Integer amount;

  /**
   * 代付单状态.
   * <pre>
   * PROCESSING（处理中，如有明确失败，则返回额外失败原因；否则没有错误原因）
   * SUCCESS（付款成功）
   * FAILED（付款失败）
   * BANK_FAIL（银行退票，订单状态由付款成功流转至退票,退票时付款金额和手续费会自动退还）
   * </pre>
   */
  @WxXmlAlias("status")
  private String status;

  /**
   * 手续费金额
   */
  @WxXmlAlias("cmms_amt")
  private Integer cmmsAmount;

  /**
   * 商户下单时间.
   * 微信侧订单创建时间
   */
  @WxXmlAlias("create_time")
  private String createTime;

  /**
   * 成功付款时间.
   * 微信侧付款成功时间（但无法保证银行不会退票）
   */
  @WxXmlAlias("pay_succ_time")
  private String paySuccessTime;

  /**
   * 失败原因.
   * 订单失败原因（如：余额不足）
   */
  @WxXmlAlias("reason")
  private String failReason;

  @Override
  protected void loadXml(Document d) {
    partnerTradeNo = readXmlString(d, "partner_trade_no");
    paymentNo = readXmlString(d, "payment_no");
    bankNoMd5 = readXmlString(d, "bank_no_md5");
    trueNameMd5 = readXmlString(d, "true_name_md5");
    amount = readXmlInteger(d, "amount");
    status = readXmlString(d, "status");
    cmmsAmount = readXmlInteger(d, "cmms_amt");
    createTime = readXmlString(d, "create_time");
    paySuccessTime = readXmlString(d, "pay_succ_time");
    failReason = readXmlString(d, "reason");
  }
}
