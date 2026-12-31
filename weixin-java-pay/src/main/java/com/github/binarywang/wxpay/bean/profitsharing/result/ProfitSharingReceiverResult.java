package com.github.binarywang.wxpay.bean.profitsharing.result;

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
 * @author Wang GuangXin 2019/10/22 14:54
 * @version 1.0
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"receiver"})
@NoArgsConstructor
@WxXmlAlias("xml")
public class ProfitSharingReceiverResult extends BaseWxPayResult implements Serializable {
  private static final long serialVersionUID = 876204163877798066L;
  /**
   * 分账接收方.
   */
  @WxXmlAlias("receiver")
  private String receiver;

  @Override
  protected void loadXml(Document d) {
    receiver = readXmlString(d, "receiver");
  }
}
