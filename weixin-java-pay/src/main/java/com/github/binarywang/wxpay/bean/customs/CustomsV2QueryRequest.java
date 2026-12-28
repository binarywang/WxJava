package com.github.binarywang.wxpay.bean.customs;

import com.github.binarywang.wxpay.exception.WxPayException;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/** 微信支付 V2 报关查询请求。 */
@Getter
@Setter
@Accessors(chain = true)
@WxXmlAlias("xml")
public class CustomsV2QueryRequest extends CustomsV2Request {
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

  /** 海关代码，必填。 */
  @WxXmlAlias("customs")
  private String customs;

  @Override
  protected void checkConstraints() throws WxPayException {
    if (StringUtils.isBlank(customs) || StringUtils.isAllBlank(outTradeNo, transactionId, subOrderNo, subOrderId)) {
      throw new WxPayException("报关查询须提供海关编码和至少一个订单号");
    }
  }

  @Override
  protected void storeMap(Map<String, String> map) {
    map.put("out_trade_no", outTradeNo);
    map.put("transaction_id", transactionId);
    map.put("sub_order_no", subOrderNo);
    map.put("sub_order_id", subOrderId);
    map.put("customs", customs);
  }
}
