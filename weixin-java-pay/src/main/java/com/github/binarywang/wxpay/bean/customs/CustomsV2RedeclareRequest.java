package com.github.binarywang.wxpay.bean.customs;

import com.github.binarywang.wxpay.exception.WxPayException;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/** 微信支付 V2 报关重推请求。 */
@Getter
@Setter
@Accessors(chain = true)
@WxXmlAlias("xml")
public class CustomsV2RedeclareRequest extends CustomsV2Request {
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

  /** 微信子订单号。 */
  @WxXmlAlias("sub_order_id")
  private String subOrderId;

  /** 海关编码。 */
  @WxXmlAlias("customs")
  private String customs;

  /** 商户海关备案号。 */
  @WxXmlAlias("mch_customs_no")
  private String mchCustomsNo;

  @Override
  protected void checkConstraints() throws WxPayException {
    if (StringUtils.isAllBlank(outTradeNo, transactionId) || StringUtils.isBlank(customs)
      || (!"NO".equals(customs) && StringUtils.isBlank(mchCustomsNo))) {
      throw new WxPayException("报关重推须提供原订单号、海关编码及相应备案号");
    }
  }

  @Override
  protected void storeMap(Map<String, String> map) {
    map.put("out_trade_no", outTradeNo);
    map.put("transaction_id", transactionId);
    map.put("sub_order_no", subOrderNo);
    map.put("sub_order_id", subOrderId);
    map.put("customs", customs);
    map.put("mch_customs_no", mchCustomsNo);
  }
}
