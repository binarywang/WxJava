package com.github.binarywang.wxpay.bean.customs;

import com.github.binarywang.wxpay.exception.WxPayException;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/** 微信支付 V2 报关提交或修改请求。 */
@Getter
@Setter
@Accessors(chain = true)
@WxXmlAlias("xml")
public class CustomsV2DeclarationRequest extends CustomsV2Request {
  private static final long serialVersionUID = 1L;

  /** 商户订单号。 */
  @WxXmlAlias("out_trade_no")
  private String outTradeNo;

  /** 微信支付订单号。 */
  @WxXmlAlias("transaction_id")
  private String transactionId;

  /** 商户子订单号。 */
  @WxXmlAlias("sub_order_no")
  private String subOrderNo;

  /** 海关编码。 */
  @WxXmlAlias("customs")
  private String customs;

  /** 商户海关备案号。 */
  @WxXmlAlias("mch_customs_no")
  private String mchCustomsNo;

  /** ADD新增或MODIFY修改，不传默认新增。 */
  @WxXmlAlias("action_type")
  private String actionType;

  /** 关税，单位为分。 */
  @WxXmlAlias("duty")
  private Integer duty;

  /** 拆单时填CNY。 */
  @WxXmlAlias("fee_type")
  private String feeType;

  /** 子单应付金额，单位为分。 */
  @WxXmlAlias("order_fee")
  private Integer orderFee;

  /** 物流费，单位为分。 */
  @WxXmlAlias("transport_fee")
  private Integer transportFee;

  /** 商品价格，单位为分。 */
  @WxXmlAlias("product_fee")
  private Integer productFee;

  /** 可选，实名核对时使用IDCARD。 */
  @WxXmlAlias("cert_type")
  private String certType;

  /** 订购人证件号，请勿记录。 */
  @WxXmlAlias("cert_id")
  private String certId;

  /** 订购人姓名，请勿记录。 */
  @WxXmlAlias("name")
  private String name;

  @Override
  protected void checkConstraints() throws WxPayException {
    if (StringUtils.isAnyBlank(outTradeNo, transactionId, customs)
      || (!"NO".equals(customs) && StringUtils.isBlank(mchCustomsNo))) {
      throw new WxPayException("提交报关须提供支付订单号、商户订单号、海关编码及相应备案号");
    }
    if (actionType != null && !"ADD".equals(actionType) && !"MODIFY".equals(actionType)) {
      throw new WxPayException("报关操作类型应为 ADD 或 MODIFY");
    }
    if (StringUtils.isNotBlank(subOrderNo)) {
      if (!"CNY".equals(feeType) || orderFee == null || productFee == null || transportFee == null
        || productFee < 0 || transportFee < 0 || orderFee.longValue() != (long) productFee + transportFee) {
        throw new WxPayException("拆单须使用 CNY，子单金额应等于商品价格与物流费之和");
      }
    } else if (orderFee != null || productFee != null || transportFee != null || feeType != null) {
      throw new WxPayException("未拆单时不能提交子单费用信息");
    }
  }

  @Override
  protected void storeMap(Map<String, String> map) {
    map.put("out_trade_no", outTradeNo);
    map.put("transaction_id", transactionId);
    map.put("sub_order_no", subOrderNo);
    map.put("customs", customs);
    map.put("mch_customs_no", mchCustomsNo);
    map.put("action_type", actionType);
    map.put("duty", duty == null ? null : duty.toString());
    map.put("fee_type", feeType);
    map.put("order_fee", orderFee == null ? null : orderFee.toString());
    map.put("transport_fee", transportFee == null ? null : transportFee.toString());
    map.put("product_fee", productFee == null ? null : productFee.toString());
    map.put("cert_type", certType);
    map.put("cert_id", certId);
    map.put("name", name);
  }
}
