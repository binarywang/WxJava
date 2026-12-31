package com.github.binarywang.wxpay.bean.result;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.w3c.dom.Document;

import java.io.Serializable;

/**
 * 向微信用户个人发现金红包返回结果
 * https://pay.weixin.qq.com/wiki/doc/api/tools/cash_coupon.php?chapter=13_4&index=3
 *
 * @author kane
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"reOpenid"})
@NoArgsConstructor
@WxXmlAlias("xml")
public class WxPaySendRedpackResult extends BaseWxPayResult implements Serializable {
  private static final long serialVersionUID = -4837415036337132073L;

  private static final String PROCESSING = "PROCESSING";

  @WxXmlAlias("mch_billno")
  private String mchBillNo;

  @WxXmlAlias("wxappid")
  private String wxAppId;

  @WxXmlAlias("re_openid")
  private String reOpenid;

  @WxXmlAlias("total_amount")
  private Integer totalAmount;

  @WxXmlAlias("send_time")
  private String sendTime;

  @WxXmlAlias("send_listid")
  private String sendListId;

  /**
   * 从XML结构中加载额外的熟悉
   *
   * @param d Document
   */
  @Override
  protected void loadXml(Document d) {
    mchBillNo = readXmlString(d, "mch_billno");
    wxAppId = readXmlString(d, "wxappid");
    reOpenid = readXmlString(d, "re_openid");
    totalAmount = readXmlInteger(d, "total_amount");
    sendTime = readXmlString(d, "send_time");
    sendListId = readXmlString(d, "send_listid");
  }

  @Override
  public void checkResult(WxPayService wxPayService, String signType, boolean checkSuccess) throws WxPayException {
    try {
      super.checkResult(wxPayService, signType, checkSuccess);
    } catch (WxPayException e) {
      if (!PROCESSING.equals(e.getErrCode())) {
        throw e;
      }
    }
  }
}
