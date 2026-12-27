package com.github.binarywang.wxpay.bean.notify;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import me.chanjar.weixin.common.util.xml.WxXmlOmitField;
import me.chanjar.weixin.common.util.xml.WxXmlMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 微信支付订单和退款的异步通知共用的响应类.
 *
 * @author someone
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@WxXmlAlias("xml")
public class WxPayNotifyResponse {
  @WxXmlOmitField
  private static final transient String FAIL = "FAIL";
  @WxXmlOmitField
  private static final transient String SUCCESS = "SUCCESS";

  @WxXmlAlias("return_code")
  @WxXmlCData
  private String returnCode;
  @WxXmlCData
  @WxXmlAlias("return_msg")
  private String returnMsg;

  /**
   * Fail string.
   *
   * @param msg the msg
   * @return the string
   */
  public static String fail(String msg) {
    WxPayNotifyResponse response = new WxPayNotifyResponse(FAIL, msg);
    return WxXmlMapper.toXml(response);
  }

  /**
   * Success string.
   *
   * @param msg the msg
   * @return the string
   */
  public static String success(String msg) {
    WxPayNotifyResponse response = new WxPayNotifyResponse(SUCCESS, msg);
    return WxXmlMapper.toXml(response);
  }

  /**
   * Fail string.
   *
   * @param msg the msg
   * @return the string
   */
  public static String failResp(String msg) {
    return fail(msg);
  }

  /**
   * Success string.
   *
   * @param msg the msg
   * @return the string
   */
  public static String successResp(String msg) {
    return success(msg);
  }
}
