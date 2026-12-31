package com.github.binarywang.wxpay.bean.result;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.w3c.dom.Document;

import java.io.Serializable;

/**
 * 发送小程序红包的返回结果
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"reOpenid"})
@NoArgsConstructor
@WxXmlAlias("xml")
public class WxPaySendMiniProgramRedpackResult extends BaseWxPayResult implements Serializable {
  private static final long serialVersionUID = 5847928569755121611L;

  /**
   * 商户订单号.
   */
  @WxXmlAlias("mch_billno")
  private String mchBillNo;

  /**
   * 公众账号appid.
   */
  @WxXmlAlias("wxappid")
  private String wxAppid;

  /**
   * 用户openid.
   */
  @WxXmlAlias("re_openid")
  private String reOpenid;

  /**
   * 付款金额.
   */
  @WxXmlAlias("total_amount")
  private int totalAmount;

  /**
   * 返回jaspi的入参package的值.
   */
  @WxXmlAlias("package")
  private String packageName;

  /**
   * 微信单号.
   */
  @WxXmlAlias("send_listid")
  private String sendListId;

  @Override
  protected void loadXml(Document d) {
    mchBillNo = readXmlString(d, "mch_billno");
    wxAppid = readXmlString(d, "wxappid");
    reOpenid = readXmlString(d, "re_openid");
    totalAmount = readXmlInteger(d, "total_amount");
    packageName = readXmlString(d, "package");
    sendListId = readXmlString(d, "send_listid");
  }
}
